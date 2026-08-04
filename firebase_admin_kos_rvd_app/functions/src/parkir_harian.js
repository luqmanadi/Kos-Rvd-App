const {
  onDocumentUpdated,
  onDocumentDeleted,
  onDocumentCreated,
} = require("firebase-functions/v2/firestore");
const {info, error} = require("firebase-functions/logger");
const admin = require("firebase-admin");
const utils = require("./utils");
const {
  getFirestore,
  FieldValue,
  Timestamp,
} = require("firebase-admin/firestore");

exports.onParkirHarianMobilUpdate =
    onDocumentUpdated("parkirHarianMobil/{parkirHarianMobilId}",
        async (event) => {
          try {
            const parkirHarianMobilId = event.params["parkirHarianMobilId"];
            const dataBefore = event.data.before.data();
            const dataAfter = event.data.after.data();

            if (!dataAfter) return null;

            // Deteksi perubahan cancelledStatus (false -> true)
            const cancelledStatusChanged =
                dataBefore.cancelledStatus === false &&
                    dataAfter.cancelledStatus === true;
            const proofOfPayment = dataAfter.proofOfPayment;

            if (!cancelledStatusChanged) {
              return null; // Silent skip
            }

            if (!proofOfPayment) { // Cek null atau string kosong
              info(`Parkir Harian ${parkirHarianMobilId}: `+
                  `Tidak ada file. Skip.`);
              return null;
            }

            // 1. Hapus bukti pembayaran dari storage (Langsung di-await)
            const getPathUrl = utils.getFilePathFromUrl(proofOfPayment);
            await admin.storage().bucket().file(getPathUrl).delete()
                .catch((err) => {
                  if (err.code !== 404) {
                    error("Gagal hapus bukti pembayaran di storage", err);
                  }
                });

            // 2. UPDATE FIRESTORE: Kosongkan field agar
            // tidak jadi link mati di UI Android
            await event.data.after.ref.update({
              proofOfPayment: null,
            });

            info(`Parkir Harian ${parkirHarianMobilId}: `+
                `Bukti pembayaran dihapus dari Storage & DB.`);
            return null;
          } catch (e) {
            error(`GAGAL onParkirHarianMobilUpdate ID: `+
                `${event.params["parkirHarianMobilId"]}`, e);
            return null;
          }
        });


exports.onDocumentDeletedParkirHarianMobil = onDocumentDeleted(
    "parkirHarianMobil/{parkirHarianMobilId}", async (event) => {
      try {
        const parkirHarianMobilId = event.params["parkirHarianMobilId"];
        const data = event.data.data();
        const proofOfPayment = data.proofOfPayment;

        if (!proofOfPayment) {
          info(`Parkir Harian ${parkirHarianMobilId} tidak memiliki `+
            `bukti pembayaran. Skip.`);
          return null;
        }

        // Langsung hapus dari storage tanpa perlu array promise
        const getProofOfPaymentPathUrl =
            utils.getFilePathFromUrl(proofOfPayment);
        await admin.storage().bucket().file(getProofOfPaymentPathUrl).delete()
            .catch((err) => {
              if (err.code !== 404) {
                error("Gagal hapus bukti pembayaran", err);
              }
            });

        info(`Dokumen dihapus. Storage Parkir Harian `+
            `${parkirHarianMobilId} ikut dibersihkan.`);
        return null;
      } catch (e) {
        error(`GAGAL onDucumentDeletedParkirHarianMobil ID:`+
            `${event.params["parkirHarianMobilId"]}`, e);
        return null;
      }
    });


exports.onCheckinParkirHarian =
    onDocumentCreated("parkirHarianMobil/{parkirHarianMobilId}",
        async (event) => {
          try {
            // Cek apakah data ada (defense mechanism)
            if (!event.data) {
              return null;
            }

            const db = getFirestore();
            const dataParkirBaru = event.data.data();
            const parkirHarianMobilId = event.params["parkirHarianMobilId"];
            const allPromises = [];

            // 1 & 2. Check kuota & update penambahan slot via Transaction
            // Menggunakan ID dokumen tetap: ZONA_PARKIR_KOS
            const idZonaParkirKos = utils.ZONA_PARKIR_KOS;
            const zonaParkirRef =
                db.collection("zonaParkiran").doc(idZonaParkirKos);

            await db.runTransaction(async (transaction) => {
              const zonaDoc = await transaction.get(zonaParkirRef);

              if (!zonaDoc.exists) {
                throw new Error("Dokumen Zona Parkir " +
                    "(ZONA_PARKIR_KOS) tidak ditemukan.");
              }

              const zonaData = zonaDoc.data();
              const capacity = zonaData.capacity || 0;
              const slotBulanan = zonaData.slotDipakaiParkirBulanan || 0;
              const slotHarian = zonaData.slotDipakaiParkirHarian || 0;
              const slotHomestay = zonaData.slotDipakaiOlehTamuHomestay || 0;

              const totalDipakai = slotBulanan + slotHarian + slotHomestay;
              const sisaSlot = capacity - totalDipakai;

              // Jika kuota sudah penuh
              if (sisaSlot <= 0) {
                throw new Error("ZONA_PARKIR_PENUH");
              }

              // Jika masih ada sisa slot -> Tambah slot harian (+1)
              transaction.update(zonaParkirRef, {
                slotDipakaiParkirHarian: FieldValue.increment(1),
              });
            });
            // 3. Membuat data notif pemakai parkir harian ke admin
            const adminSnapshot = await db.collection("akun")
                .where("role", "==", "admin")
                .where("status", "==", "Aktif")
                .get();

            adminSnapshot.forEach((doc) => {
              allPromises.push(
                  db.collection("notifikasi").add({
                    idAkun: doc.id,
                    idDetailReferensi: parkirHarianMobilId,
                    title: "Pengajuan Parkir Harian Baru",
                    content:
                        `Penghuni ${dataParkirBaru.namaPemakai} ` +
                        `(Kamar ${dataParkirBaru.kamarPemakai}) melakukan ` +
                        `check-in parkir harian mobil `+
                        `${dataParkirBaru.carName} ` +
                        `(${dataParkirBaru.numberPlate}).`,
                    date: Timestamp.now(),
                    alreadyRead: false,
                    notificationType: utils.PARKIR_HARIAN,
                  }),
              );
            });

            await Promise.all(allPromises);
          } catch (e) {
            // Rollback jika kuota penuh
            if (e.message === "ZONA_PARKIR_PENUH") {
              info(`[REJECTED] Kuota Penuh! Menghapus dokumen ID: `+
                  `${event.params["parkirHarianMobilId"]}`);
              await event.data.ref.delete();
            } else {
              error(`GAGAL Update Kuota Slot dan Create Notif Parkir `+
                  `Harian id: ${event.params["parkirHarianMobilId"]}`, e);
            }
          }
          return null;
        });
