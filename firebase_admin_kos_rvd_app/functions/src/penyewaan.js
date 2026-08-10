const {
  onDocumentCreated,
  onDocumentUpdated,
} = require("firebase-functions/v2/firestore");
const {getFirestore,
  FieldValue,
  Timestamp} = require("firebase-admin/firestore");
const {info, error} = require("firebase-functions/logger");
const utils = require("./utils");


// 1. ON CREATE PENYEWAAN
exports.onPenyewaanCreate = onDocumentCreated("penyewaan/{penyewaanId}",
    async (event) => {
      try {
        if (!event.data) return null;

        const db = getFirestore();
        const data = event.data.data();
        const penyewaanId = event.params["penyewaanId"];

        // SKENARIO 1: CHECK KUOTA & UPDATE SLOT PARKIR BULANAN (+1)
        if (data.pemakaianParkirMobilBulanan?.zonaParkir?.idZonaParkir) {
          const idZona =
              data.pemakaianParkirMobilBulanan.zonaParkir.idZonaParkir;
          const zonaParkirRef = db.collection("zonaParkiran").doc(idZona);

          await db.runTransaction(async (transaction) => {
            const zonaDoc = await transaction.get(zonaParkirRef);

            if (!zonaDoc.exists) {
              throw new Error(`Dokumen Zona Parkir `+
                  `(${idZona}) tidak ditemukan.`);
            }

            const zonaData = zonaDoc.data();
            const capacity = zonaData.capacity || 0;
            const slotBulanan = zonaData.slotDipakaiParkirBulanan || 0;
            const slotHarian = zonaData.slotDipakaiParkirHarian || 0;
            const slotHomestay = zonaData.slotDipakaiOlehTamuHomestay || 0;

            const totalDipakai = slotBulanan + slotHarian + slotHomestay;
            const sisaSlot = capacity - totalDipakai;

            if (sisaSlot <= 0) {
              info(`[REJECTED] Kuota Bulanan `+
                  `Penuh saat Create ID: ${penyewaanId}`);

              // 1. Revert field ke null + sertakan FLAG penanda revert sistem
              await event.data.ref.update({
                pemakaianParkirMobilBulanan: null,
                _isParkirReverted: true,
              });

              // 2. Kirim Notifikasi Peringatan ke Admin
              const adminSnapshot = await db.collection("akun")
                  .where("role", "==", "admin")
                  .where("status", "==", "Aktif")
                  .get();

              if (!adminSnapshot.empty) {
                adminSnapshot.forEach((doc) => {
                  db.collection("notifikasi").add({
                    idAkun: doc.id,
                    idDetailReferensi: penyewaanId,
                    title: "Fasilitas Parkir Bulanan Ditolak",
                    content:
                        `Penyewaan Kamar No ` +
                        `${data.infoKamar?.numberRoom ?? "-"} ` +
                        `berhasil dibuat, namun `+
                        `fasilitas parkir mobil bulanan` +
                        ` ditolak otomatis karena kuota zona parkir penuh.`,
                    date: Timestamp.now(),
                    alreadyRead: false,
                    notificationType: utils.PARKIR_BULANAN,
                  });
                });
              }
            } else {
              // Jika sisa slot masih ada -> Tambah slot bulanan (+1)
              transaction.update(zonaParkirRef, {
                slotDipakaiParkirBulanan: FieldValue.increment(1),
              });
            }
          });
        }

        // SKENARIO 2 & 3: UPDATE STATUS KAMAR & DATA PENGHUNI (AKUN)
        const allPromises = [];

        if (data.infoKamar?.idKamar) {
          const kamarRef = db.collection("kamar").doc(data.infoKamar.idKamar);
          allPromises.push(kamarRef.update({status: "Dipakai"}));
        }

        if (Array.isArray(data.listResident) && data.listResident.length > 0) {
          const numberRoom = data.infoKamar?.numberRoom ?? null;

          for (const resident of data.listResident) {
            if (resident.idAkun) {
              const akunRef = db.collection("akun").doc(resident.idAkun);
              allPromises.push(
                  akunRef.update({
                    "dataPenghuni.numberRoom": numberRoom,
                    "dataPenghuni.idPenyewa": penyewaanId,
                  }),
              );
            }
          }
        }

        if (allPromises.length > 0) {
          await Promise.all(allPromises);
        }

        return null;
      } catch (e) {
        error(`Gagal memproses onPenyewaanCreate ID: `+
            `${event.params["penyewaanId"]}`, e);
        return null;
      }
    });

exports.onPenyewaanUpdate = onDocumentUpdated("penyewaan/{penyewaanId}",
    async (event) => {
      try {
        const dataBefore = event.data.before.data();
        const dataAfter = event.data.after.data();
        if (!dataAfter || !dataBefore) return null;

        const db = getFirestore();
        const allPromises = [];
        const idPenyewaan = event.params["penyewaanId"];
        const idZonaParkirKos = utils.ZONA_PARKIR_KOS;

        // =================================================================
        // PENGECEKAN FLAG REVERT SISTEM (Mencegah Cascading Decrement Bug)
        // =================================================================
        if (dataAfter._isParkirReverted) {
          info(`[SYSTEM REVERT DETECTED] Mengabaikan `+
              `pengurangan slot untuk ID: ${idPenyewaan}`);
          // Hapus flag penanda agar dokumen Firestore tetap bersih
          await event.data.after.ref.update({
            _isParkirReverted: FieldValue.delete(),
          });
          return null; // STOP EXECUTION! Jangan jalankan Kasus A/B
        }

        // =================================================================
        // SKENARIO 1: CHECKOUT (rentalStatus: "Aktif" -> "Tidak Aktif")
        // =================================================================
        const isCheckout = dataBefore.rentalStatus === "Aktif" &&
              dataAfter.rentalStatus === "Tidak Aktif";

        if (isCheckout) {
          // 1a. Kosongkan kamar yang SEBELUMNYA dipakai
          if (dataBefore.infoKamar?.idKamar) {
            allPromises.push(
                db.collection("kamar")
                    .doc(dataBefore.infoKamar.idKamar)
                    .update({status: "Kosong"}),
            );
          }

          // 1b. Kurangi slot dipakai parkir bulanan (-1)
          // jika SEBELUMNYA berlangganan
          if (dataBefore.pemakaianParkirMobilBulanan) {
            allPromises.push(
                db.collection("zonaParkiran")
                    .doc(idZonaParkirKos).update({
                      slotDipakaiParkirBulanan: FieldValue.increment(-1),
                    }),
            );
          }

          // 1c. Hapus data tagihan yang "Belum Lunas" berdasarkan idPenyewa
          if (idPenyewaan) {
            const tagihanBelumLunasSnapshot = await db.collection("tagihan")
                .where("idPenyewa", "==", idPenyewaan)
                .where("paymentStatus", "==", utils.BELUM_LUNAS)
                .get();

            if (!tagihanBelumLunasSnapshot.empty) {
              let countDeleted = 0;
              tagihanBelumLunasSnapshot.forEach((doc) => {
                allPromises.push(doc.ref.delete());
                countDeleted++;
              });

              info(`Menghapus ${countDeleted} tagihan Belum Lunas ` +
                  `untuk penyewa: ${idPenyewaan}`);
            }
          }

          // 1d.Reset dataPenghuni di akun setiap resident saat checkout
          const listResident = dataBefore.listResident;
          if (Array.isArray(listResident) && listResident.length > 0) {
            for (const resident of listResident) {
              if (resident.idAkun) {
                const akunRef = db.collection("akun").doc(resident.idAkun);
                allPromises.push(
                    akunRef.update({
                      "dataPenghuni.numberRoom": null,
                      "dataPenghuni.idPenyewa": "",
                    }),
                );
              }
            }
          }
        }

        // =================================================================
        // SKENARIO 2: PERUBAHAN PARKIR BULANAN (BUKAN CHECKOUT)
        // =================================================================
        if (!isCheckout) {
          const hasParkirBefore =
              Boolean(dataBefore.pemakaianParkirMobilBulanan);
          const hasParkirAfter =
              Boolean(dataAfter.pemakaianParkirMobilBulanan);

          // KASUS A: Berhenti Langganan Parkir Bulanan (Ada -> Null)
          if (hasParkirBefore && !hasParkirAfter) {
            allPromises.push(
                db.collection("zonaParkiran")
                    .doc(idZonaParkirKos).update({
                      slotDipakaiParkirBulanan: FieldValue.increment(-1),
                    }),
            );
          } else if (!hasParkirBefore && hasParkirAfter) {
            // KASUS B: Baru Mulai Langganan Parkir Bulanan (Null -> Ada)
            const zonaParkirRef =
                db.collection("zonaParkiran").doc(idZonaParkirKos);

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
                info(`[REJECTED] Kuota Parkir Bulanan `+
                    `Penuh saat Update Penyewaan ID: ${idPenyewaan}`);

                // 1. Revert field ke null + sertakan FLAG penanda revert sistem
                await event.data.after.ref.update({
                  pemakaianParkirMobilBulanan: null,
                  _isParkirReverted: true,
                });

                // Kirim notifikasi peringatan ke Admin
                const adminSnapshot = await db.collection("akun")
                    .where("role", "==", "admin")
                    .where("status", "==", "Aktif")
                    .get();

                if (!adminSnapshot.empty) {
                  adminSnapshot.forEach((doc) => {
                    db.collection("notifikasi").add({
                      idAkun: doc.id,
                      idDetailReferensi: idPenyewaan,
                      title: "Penambahan Parkir Bulanan Ditolak",
                      content:
                          `Pembaruan penyewaan Kamar No `+
                          `${dataAfter.infoKamar?.numberRoom ?? "-"} ` +
                          `gagal menambah fasilitas parkir mobil `+
                          `karena kuota zona parkir penuh.`,
                      date: Timestamp.now(),
                      alreadyRead: false,
                      notificationType: utils.PARKIR_BULANAN,
                    });
                  });
                }
              } else {
                // Kuota masih ada -> Tambah slot bulanan (+1)
                transaction.update(zonaParkirRef, {
                  slotDipakaiParkirBulanan: FieldValue.increment(1),
                });
              }
            });
          }
        }

        // Eksekusi semua promise
        if (allPromises.length > 0) {
          await Promise.all(allPromises);
          info(`Berhasil update dependensi (Kamar/Parkir/Tagihan) `+
                  `untuk penyewaan: ${idPenyewaan}`);
        }
      } catch (e) {
        error(`Gagal memproses onPenyewaanUpdate id: `+
            `${event.params["penyewaanId"]}`, e);
      }
      return null;
    });
