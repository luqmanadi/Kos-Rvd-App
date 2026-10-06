const {
  onDocumentUpdated,
  onDocumentCreated,
  onDocumentDeleted,
} = require("firebase-functions/v2/firestore");
const {info, error} = require("firebase-functions/logger");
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
                dataAfter.parkingStatus === "Selesai Parkir";

            // Mengakomodasi penamaan status lunas ("Lunas" atau "Sudah Bayar")
            const isSudahBayar =
                dataBefore.paymentStatus === "Belum Bayar" &&
                    dataAfter.paymentStatus === "Sudah Bayar";

            // Early Return: Jika tidak ada perubahan
            // status parkir maupun pembayaran
            if (!isParkirSelesai && !isSudahBayar) return null;

            const db = getFirestore();

            // =================================================================
            // KASUS 1: MOBIL DIKELUARKAN
            // (parkirStatus: "Sedang Parkir" -> "Selesai")
            // =================================================================
            if (isParkirSelesai) {
              const zonaParkirRef =
                  db.collection("zonaParkiran").doc(zonaParkirId);

              // Kurangi slot parkir harian (-1)
              await zonaParkirRef.update({
                slotDipakaiParkirHarian: FieldValue.increment(-1),
              });
            }

            // =================================================================
            // KASUS 2: SMART NOTIFICATION FILTER
            // =================================================================
            let titleNotif = "";
            let contentNotif = "";

            // Mengambil totalCost yang sudah dikalkulasi dari Client
            const totalCost = dataAfter.totalCost || 0;
            const formattedCost = totalCost.toLocaleString("id-ID");

            if (isParkirSelesai && isSudahBayar) {
              // Skenario A: Langsung Keluar & Lunas di Tempat
              titleNotif = "Parkir Selesai & Pembayaran Diterima";
              contentNotif =
                  `Mobil ${dataAfter.carName} (${dataAfter.numberPlate}) ` +
                  `telah selesai parkir. Pembayaran sebesar ` +
                  `Rp${formattedCost} telah dibayar. Terima kasih!`;
            } else if (isParkirSelesai) {
              // Skenario B: Keluar Dulu, Pembayaran Belakangan
              titleNotif = "Parkir Selesai - Menunggu Pembayaran";
              contentNotif =
                  `Mobil ${dataAfter.carName} (${dataAfter.numberPlate}) ` +
                  `telah selesai parkir. Total biaya: Rp${formattedCost}. ` +
                  `Silakan segera lakukan pembayaran.`;
            } else if (isSudahBayar) {
              // Skenario C: Konfirmasi Bayar Belakangan
              titleNotif = "Pembayaran Parkir Lunas";
              contentNotif =
                  `Pembayaran parkir harian untuk mobil ${dataAfter.carName} ` +
                  `(${dataAfter.numberPlate}) sebesar Rp${formattedCost} ` +
                  `telah dibayar. Terima kasih!`;
            }

            // Kirim 1 Notifikasi Tunggal ke Penghuni (jika idPemakai ada)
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

exports.onParkirHarianMobilCreate =
    onDocumentCreated("parkirHarianMobil/{parkirHarianMobilId}",
        async (event) => {
          try {
            if (!event.data) return null;

            const db = getFirestore();
            const dataParkirBaru = event.data.data();
            const parkirHarianMobilId = event.params["parkirHarianMobilId"];

            const createdByRole =
                dataParkirBaru.createdByRole; // "penghuni" | "admin"
            const parkingStatus =
                dataParkirBaru.parkingStatus; // "Sedang Parkir" | "Selesai"

            const idZonaParkirKos = utils.ZONA_PARKIR_KOS;
            const zonaParkirRef =
                db.collection("zonaParkiran").doc(idZonaParkirKos);

            // 1. UPDATE SLOT & CEK KUOTA (KONDISIONAL)
            const needsSlotIncrement = createdByRole === "penghuni" ||
                (createdByRole === "admin" &&
                    parkingStatus === "Sedang Parkir");

            if (needsSlotIncrement) {
              await db.runTransaction(async (transaction) => {
                const zonaDoc = await transaction.get(zonaParkirRef);

                if (!zonaDoc.exists) {
                  throw new Error(`Dokumen Zona Parkir `+
                      `(${idZonaParkirKos}) tidak ditemukan.`);
                }

                const zonaData = zonaDoc.data();
                const capacity = zonaData.capacity || 0;
                const slotBulanan = zonaData.slotDipakaiParkirBulanan || 0;
                const slotHarian = zonaData.slotDipakaiParkirHarian || 0;
                const slotHomestay = zonaData.slotDipakaiOlehTamuHomestay || 0;

                const totalDipakai = slotBulanan + slotHarian + slotHomestay;
                const sisaSlot = capacity - totalDipakai;

                if (sisaSlot <= 0) {
                  throw new Error("ZONA_PARKIR_PENUH");
                }

                transaction.update(zonaParkirRef, {
                  slotDipakaiParkirHarian: FieldValue.increment(1),
                });
              });
            }

            // 2. BUAT DATA NOTIFIKASI
            const allPromises = [];

            if (createdByRole === "penghuni") {
              const adminSnapshot = await db.collection("akun")
                  .where("role", "==", "admin")
                  .where("status", "==", "Aktif")
                  .get();

              if (!adminSnapshot.empty) {
                adminSnapshot.forEach((doc) => {
                  allPromises.push(
                      db.collection("notifikasi").add({
                        idAkun: doc.id,
                        idDetailReferensi: parkirHarianMobilId,
                        title: "Pengajuan Parkir Harian Baru",
                        content:
                            `Penghuni ${dataParkirBaru.namaPemakai} ` +
                            `(Kamar No ${dataParkirBaru.kamarPemakai}) `+
                            `melakukan check-in parkir harian mobil ` +
                            `${dataParkirBaru.carName} ` +
                            `(${dataParkirBaru.numberPlate}).`,
                        date: Timestamp.now(),
                        alreadyRead: false,
                        notificationType: utils.PARKIR_HARIAN,
                      }),
                  );
                });
              }
            } else if (createdByRole === "admin" && dataParkirBaru.idPemakai) {
              let titleNotif;
              let contentNotif;

              if (parkingStatus === "Sedang Parkir") {
                titleNotif = "Check-in Parkir Harian (Oleh Admin)";
                contentNotif = `Admin telah mencatatkan check-in parkir ` +
                    `harian untuk mobil ${dataParkirBaru.carName} ` +
                    `(${dataParkirBaru.numberPlate}).`;
              } else {
                const formattedCost =
                    (dataParkirBaru.totalCost || 0).toLocaleString("id-ID");
                titleNotif = "Riwayat Parkir Harian (Oleh Admin)";
                contentNotif =
                    `Admin telah mencatatkan riwayat parkir harian ` +
                    `untuk mobil ${dataParkirBaru.carName} ` +
                    `(${dataParkirBaru.numberPlate}) ` +
                    `sebesar Rp${formattedCost}.`;
              }

              allPromises.push(
                  db.collection("notifikasi").add({
                    idAkun: dataParkirBaru.idPemakai,
                    idDetailReferensi: parkirHarianMobilId,
                    title: titleNotif,
                    content: contentNotif,
                    date: Timestamp.now(),
                    alreadyRead: false,
                    notificationType: utils.PARKIR_HARIAN,
                  }),
              );
            }

            if (allPromises.length > 0) {
              await Promise.all(allPromises);
            }
          } catch (e) {
            if (e.message === "ZONA_PARKIR_PENUH") {
              const db = getFirestore();
              const dataParkirBaru = event.data.data();
              const parkirHarianMobilId = event.params["parkirHarianMobilId"];

              info(`[REJECTED] Kuota Penuh! Menandai status `+
                  `Ditolak untuk ID: ${event.params["parkirHarianMobilId"]}`);

              // 1. REVISI: Lengkapi field agar tidak null di Firestore
              await event.data.ref.update({
                parkingStatus: "Ditolak",
                totalCost: 0,
                paymentStatus: "Tidak Berlaku",
                completionDate: Timestamp.now(),
                notesRejected: "Pengajuan ditolak otomatis oleh sistem " +
                    "karena kuota zona parkir telah penuh.",
              });

              // 2. REVISI: Kirim Notifikasi Ditolak ke Pembuat/Penghuni
              if (dataParkirBaru.idPemakai) {
                await db.collection("notifikasi").add({
                  idAkun: dataParkirBaru.idPemakai,
                  idDetailReferensi: parkirHarianMobilId,
                  title: "Pengajuan Parkir Ditolak",
                  content: `Mohon maaf, pengajuan parkir harian `+
                      `untuk mobil ${dataParkirBaru.carName} ` +
                      `(${dataParkirBaru.numberPlate}) ditolak `+
                      `karena kuota zona parkir kos telah penuh.`,
                  date: Timestamp.now(),
                  alreadyRead: false,
                  notificationType: utils.PARKIR_HARIAN,
                });
              }
            } else {
              error(`GAGAL Update Kuota Slot dan Create Notif Parkir `+
                  `Harian id: ${event.params["parkirHarianMobilId"]}`, e);
            }
          }
          return null;
        });

exports.onParkirHarianMobilDelete = onDocumentDeleted(
    "parkirHarianMobil/{parkirHarianMobilId}",
    async (event) => {
      try {
        if (!event.data) return null;

        const parkirHarianMobilId = event.params["parkirHarianMobilId"];

        const db = getFirestore();
        const allPromises = [];

        // Hapus Notifikasi Terkait Parkir Harian
        const notifSnapshot = await db
            .collection("notifikasi")
            .where("idDetailReferensi", "==", parkirHarianMobilId)
            .get();

        if (!notifSnapshot.empty) {
          const batch = db.batch();
          notifSnapshot.docs.forEach((doc) => {
            batch.delete(doc.ref);
          });
          allPromises.push(batch.commit());
        }

        // Eksekusi semua secara paralel
        await Promise.all(allPromises);
        info(`Parkir Harian ${parkirHarianMobilId} deleted. Cleanup complete.`);
      } catch (e) {
        error(`GAGAL Proses Delete Parkir Harian: `+
          `${event.params["parkirHarianMobilId"]}`, e);
      }
      return null;
    },
);
