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
            const zonaParkirId = utils.ZONA_PARKIR_KOS;

            if (!dataBefore || !dataAfter) return null;

            // 1. Cek Penanda Perubahan Status (Flags)
            const isParkirSelesai =
                dataBefore.parkingStatus === "Sedang Parkir" &&
                  dataAfter.parkingStatus === "Selesai";
            const isLunas = dataBefore.paymentStatus === "Belum Bayar" &&
                  dataAfter.paymentStatus === "Lunas";

            // Early Return: Jika tidak ada
            // perubahan status parkir maupun pembayaran
            if (!isParkirSelesai && !isLunas) return null;

            const db = getFirestore();
            let calculatedTotalCost = dataAfter.totalCost || 0;

            // =================================================================
            // KASUS 1: MOBIL DIKELUARKAN
            // (parkirStatus: "Sedang Parkir" -> "Selesai")
            // =================================================================
            if (isParkirSelesai) {
              const zonaParkirRef =
                  db.collection("zonaParkir").doc(zonaParkirId);
              const zonaDoc = await zonaParkirRef.get();
              let dailyCosts = 0;

              if (zonaDoc.exists) {
                dailyCosts = zonaDoc.data().dailyCosts || 0;
              }

              // A. Decrement slot parkir harian (-1)
              await zonaParkirRef.update({
                slotDipakaiParkirHarian: FieldValue.increment(-1),
              });

              // B. Hitung Durasi (Pembulatan ke atas per 24 Jam) & totalCost
              const completionDate = Timestamp.now();
              const startDate = dataAfter.startDate;

              if (startDate && dailyCosts > 0) {
                const startMs = startDate.toMillis();
                const endMs = completionDate.toMillis();
                const durationHours = (endMs - startMs) / (1000 * 60 * 60);

                // Minimal dihitung 1 hari
                const days = Math.max(1, Math.ceil(durationHours / 24));
                calculatedTotalCost = days * dailyCosts;
              }

              // C. Lock completionDate & totalCost di dokumen parkirHarianMobil
              await event.data.after.ref.update({
                completionDate: completionDate,
                totalCost: calculatedTotalCost,
              });
            }

            // =================================================================
            // KASUS 2: SMART NOTIFICATION FILTER
            // =================================================================
            let titleNotif = "";
            let contentNotif = "";
            const formattedCost = calculatedTotalCost.toLocaleString("id-ID");

            if (isParkirSelesai && isLunas) {
              // Skenario A: Langsung Keluar & Lunas di Tempat
              titleNotif = "Parkir Selesai & Pembayaran Diterima";
              contentNotif =
                  `Mobil ${dataAfter.carName} (${dataAfter.numberPlate}) ` +
                  `telah selesai parkir. Pembayaran sebesar `+
                  `Rp${formattedCost} telah dibayar. Terima kasih!`;
            } else if (isParkirSelesai) {
              // Skenario B: Keluar Dulu, Pembayaran Belakangan
              titleNotif = "Parkir Selesai - Menunggu Pembayaran";
              contentNotif =
                  `Mobil ${dataAfter.carName} (${dataAfter.numberPlate}) ` +
                  `telah selesai parkir. Total biaya: Rp${formattedCost}. ` +
                  `Silakan segera lakukan pembayaran.`;
            } else if (isLunas) {
              // Skenario C: Konfirmasi Bayar Belakangan
              titleNotif = "Pembayaran Parkir Lunas";
              contentNotif =
                  `Pembayaran parkir harian untuk mobil ${dataAfter.carName} ` +
                  `(${dataAfter.numberPlate}) sebesar Rp${formattedCost} ` +
                  `telah dibayar. Terima kasih!`;
            }

            // Kirim 1 Notifikasi Tunggal ke Penghuni
            if (titleNotif && dataAfter.idPemakai) {
              await db.collection("notifikasi").add({
                idAkun: dataAfter.idPemakai,
                idDetailReferensi: parkirHarianMobilId,
                title: titleNotif,
                content: contentNotif,
                date: Timestamp.now(),
                alreadyRead: false,
                notificationType: utils.PARKIR_HARIAN,
              });
            }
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
