const {
  onDocumentUpdated,
  onDocumentCreated,
  onDocumentDeleted,
} = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");
const {
  getFirestore,
  Timestamp,
  FieldValue,
} = require("firebase-admin/firestore");
const {info, error} = require("firebase-functions/logger");
const utils = require("./utils");

// --- 1. UPDATE TAGIHAN ---
exports.onTagihanUpdate = onDocumentUpdated("tagihan/{tagihanId}",
    async (event) => {
      try {
        const tagihanId = event.params["tagihanId"];
        const dataBefore = event.data.before.data();
        const dataAfter = event.data.after.data();

        // Jika dokumen dihapus atau data tidak valid, stop.
        if (!dataBefore || !dataAfter) return null;

        const db = getFirestore();
        const allPromises = [];

        // ==========================================
        // 1. CEK SKENARIO PERUBAHAN STATUS (KODE ASLI)
        // ==========================================
        const isToMenungguVerifikasi =
            dataBefore.paymentStatus === utils.BELUM_LUNAS &&
            dataAfter.paymentStatus === utils.MENUNGGU_VERIFIKASI;

        const isToLunas =
            dataBefore.paymentStatus === utils.MENUNGGU_VERIFIKASI &&
            dataAfter.paymentStatus === utils.LUNAS;

        const isRejected =
            dataBefore.paymentStatus === utils.MENUNGGU_VERIFIKASI &&
            dataAfter.paymentStatus === utils.BELUM_LUNAS &&
            dataAfter.rejectionStatement !== null;

        const isToLunasPaymentCash =
            dataBefore.paymentStatus === utils.BELUM_LUNAS &&
            dataAfter.paymentStatus === utils.LUNAS &&
            dataAfter.paymentMethod === utils.CASH;

        const isToLunasPaymentTransferBank =
              dataBefore.paymentStatus === utils.BELUM_LUNAS &&
              dataAfter.paymentStatus === utils.LUNAS &&
              dataAfter.paymentMethod === utils.BANK_TRANSFER;

        // ==========================================
        // 2. CEK SKENARIO PERUBAHAN DENDA & BILL AMOUNT (TAMBAHAN BARU)
        // ==========================================

        const isPenaltyAdded =
              !dataBefore.penaltyFee && dataAfter.penaltyFee === true;

        const isAmountChanged =
              dataBefore.billAmount !== dataAfter.billAmount;

        // Penanda apakah ada perubahan status bisnis yang valid
        const isCriticalStatusChange =
              isToMenungguVerifikasi ||
              isToLunas ||
              isRejected ||
              isToLunasPaymentCash ||
              isToLunasPaymentTransferBank;

        // EARLY RETURN:
        // Jika BUKAN 5 transisi status di atas
        // DAN BUKAN kena denda/ubah bill, maka SKIP!
        if (!isCriticalStatusChange && !isPenaltyAdded && !isAmountChanged) {
          info(`Tagihan ${tagihanId}: Tidak ada perubahan kritikal. Skip.`);
          return null;
        }

        info(`Tagihan ${tagihanId} berubah. Memulai create notifikasi...`);

        const roomNo = dataAfter.numberRoom;
        const residentIds = dataAfter.residentAccountIdList || [];

        // ==========================================
        // 3. SINKRONISASI KE KOLEKSI AKUN (dataPenghuni.finalBill)
        // ==========================================
        residentIds.forEach((idAkun) => {
          const updateAkunPromise = db.collection("akun").doc(idAkun).get()
              .then((docSnap) => {
                if (docSnap.exists) {
                  const akunData = docSnap.data();

                  // Pastikan tagihan yang di-update
                  // cocok dengan finalBill aktif penghuni
                  if (akunData?.dataPenghuni?.finalBill?.idTagihan ===
                      tagihanId) {
                    const updatePayload = {};

                    // A. Update paymentStatus jika ada perubahan status bisnis
                    if (isCriticalStatusChange) {
                      updatePayload["dataPenghuni.finalBill.paymentStatus"] =
                                      dataAfter.paymentStatus;
                    }

                    // B. Update total jika kena denda atau billAmount berubah
                    if (isPenaltyAdded || isAmountChanged) {
                      updatePayload["dataPenghuni.finalBill.total"] =
                                      dataAfter.billAmount;
                    }

                    if (Object.keys(updatePayload).length > 0) {
                      return docSnap.ref.update(updatePayload);
                    }
                  }
                }
                return null;
              }).catch((e) =>
                error(`Gagal update finalBill akun ${idAkun}`, e),
              );

          allPromises.push(updateAkunPromise);
        });

        // ==========================================
        // 4. LOGIKA NOTIFIKASI & DASHBOARD STATISTIK (KODE ASLI)
        // ==========================================

        // Skenario 1: Admin (Menunggu Verifikasi)
        if (isToMenungguVerifikasi) {
          // A. Update Statistik: Perlu Verif (+1), Belum Lunas (-1)
          const statUpdate = {
            billAmountNeedsVerification: FieldValue.increment(1),
            amountOfUnpaidBills: FieldValue.increment(-1),
          };

          allPromises.push(utils.updateAdminDashboardStat(db, statUpdate));

          // B. Notif ke Admin
          const adminSnapshot = await db.collection("akun")
              .where("role", "==", "admin")
              .where("status", "==", "Aktif")
              .get();

          adminSnapshot.forEach((doc) => {
            allPromises.push(
                db.collection("notifikasi").add({
                  idAkun: doc.id,
                  idDetailReferensi: tagihanId,
                  title: "Tagihan Perlu Verifikasi",
                  content: `Segera lakukan verifikasi` +
                      ` pembayaran tagihan kamar no ${roomNo}.`,
                  date: Timestamp.now(),
                  alreadyRead: false,
                  notificationType: utils.TAGIHAN,
                }),
            );
          });
        }

        // Skenario 2: Penghuni (Lunas via Admin Verif)
        // Notif Penghuni + Update Statistik
        if (isToLunas) {
          // A. Update Statistik: Perlu Verif (-1)
          const statsUpdate = {
            billAmountNeedsVerification: FieldValue.increment(-1),
          };
          allPromises.push(utils.updateAdminDashboardStat(db, statsUpdate));

          // B. Notif ke Penghuni
          residentIds.forEach((idAkun) => {
            allPromises.push(
                db.collection("notifikasi").add({
                  idAkun: idAkun,
                  idDetailReferensi: tagihanId,
                  title: "Tagihan Lunas",
                  content: `Pembayaran Tagihan Kamar no ` +
                      `${roomNo} sudah lunas. Terima kasih.`,
                  date: Timestamp.now(),
                  alreadyRead: false,
                  notificationType: utils.TAGIHAN,
                }),
            );
          });
        }

        // Skenario 3: Penghuni (Ditolak)
        // Notif Penghuni + Update Statistik
        if (isRejected) {
          // A. Update Statistik: Perlu Verif (-1), Belum Lunas (+1)
          const statsUpdate = {
            billAmountNeedsVerification: FieldValue.increment(-1),
            amountOfUnpaidBills: FieldValue.increment(1),
          };
          allPromises.push(utils.updateAdminDashboardStat(db, statsUpdate));

          // B. Notif ke Penghuni (Deadline tgl 15)
          const dueDateTs = dataAfter.dueDate;
          const deadlineDate = dueDateTs.toDate();
          const deadlineStr = deadlineDate.toLocaleDateString("id-ID", {
            day: "numeric",
            month: "long",
            year: "numeric",
          });

          residentIds.forEach((idAkun) => {
            allPromises.push(
                db.collection("notifikasi").add({
                  idAkun: idAkun,
                  idDetailReferensi: tagihanId,
                  title: "Pembayaran Tagihan ditolak",
                  content: `Pembayaran ditolak.` +
                      ` Segera lakukan pembayaran tagihan kamar no` +
                      ` ${roomNo}. paling lambat ${deadlineStr}, 23:59`,
                  date: Timestamp.now(),
                  alreadyRead: false,
                  notificationType: utils.TAGIHAN,
                }),
            );
          });
        }

        // Skenario 4: Penghuni (Lunas Cash)
        // Notif Penghuni + Update Statistik
        if (isToLunasPaymentCash) {
          // A. Update Statistik: Belum lunas (-1)
          const statsUpdate = {
            amountOfUnpaidBills: FieldValue.increment(-1),
          };
          allPromises.push(utils.updateAdminDashboardStat(db, statsUpdate));
          // B. Notif ke Penghuni
          residentIds.forEach((idAkun) => {
            allPromises.push(
                db.collection("notifikasi").add({
                  idAkun: idAkun,
                  idDetailReferensi: tagihanId,
                  title: "Tagihan Lunas",
                  content: `Pembayaran Tagihan Kamar no ${roomNo} ` +
                            `sudah diverifikasi dan lunas. Terima kasih.`,
                  date: Timestamp.now(),
                  alreadyRead: false,
                  notificationType: utils.TAGIHAN,
                }),
            );
          });
        }

        // Skenario 5: Penghuni (Lunas Transfer Bank)
        // Notif Penghuni + Update Statistik
        if (isToLunasPaymentTransferBank) {
          // A. Update Statistik: Belum lunas (-1)
          const statsUpdate = {
            amountOfUnpaidBills: FieldValue.increment(-1),
          };
          allPromises.push(utils.updateAdminDashboardStat(db, statsUpdate));
          // B. Notif ke Penghuni
          residentIds.forEach((idAkun) => {
            allPromises.push(
                db.collection("notifikasi").add({
                  idAkun: idAkun,
                  idDetailReferensi: tagihanId,
                  title: "Tagihan Lunas",
                  content: `Pembayaran Tagihan Kamar no ${roomNo} ` +
                            `sudah diverifikasi dan lunas. Terima kasih.`,
                  date: Timestamp.now(),
                  alreadyRead: false,
                  notificationType: utils.TAGIHAN,
                }),
            );
          });
        }

        if (allPromises.length > 0) {
          await Promise.all(allPromises);
          info(`Berhasil memproses ${allPromises.length} updates/notifikasi.`);
        }
      } catch (e) {
        error(`GAGAL Create Notifikasi untuk idTagihan` +
            ` ${event.params["tagihanId"]}`, e);
      }
      return null;
    });

// --- 2. CREATE TAGIHAN ---
exports.onTagihanCreate = onDocumentCreated("tagihan/{tagihanId}",
    async (event) => {
      try {
        // Cek apakah data ada (defense mechanism)
        if (!event.data) {
          return null;
        }

        const db = getFirestore();
        const dataTagihanBaru = event.data.data();
        const tagihanId = event.params["tagihanId"];
        const allPromises = [];

        // 1. Update Statistik: Tagihan Baru -> Unpaid (+1)
        const statsUpdate = {
          amountOfUnpaidBills: FieldValue.increment(1),
        };
        allPromises.push(utils.updateAdminDashboardStat(db, statsUpdate));

        // 2. Buat Notifikasi Penghuni
        const roomNo = dataTagihanBaru.numberRoom;

        const dueDateTs = dataTagihanBaru.dueDate;
        const deadlineDate = dueDateTs.toDate();
        const deadlineStr = deadlineDate.toLocaleDateString("id-ID", {
          day: "numeric",
          month: "long",
          year: "numeric",
        });

        const residentIds = dataTagihanBaru.residentAccountIdList || [];

        // Loop ke setiap penghuni di list
        residentIds.forEach((idAkun) => {
          // Buat Notifikasi Penghuni
          allPromises.push(
              db.collection("notifikasi").add({
                idAkun: idAkun,
                idDetailReferensi: tagihanId,
                title: "Tagihan Belum Lunas",
                content: `Segera lakukan pembayaran tagihan kamar no ` +
                    `${roomNo}. paling lambat ${deadlineStr}, 23:59`,
                date: Timestamp.now(),
                alreadyRead: false,
                notificationType: utils.TAGIHAN,
              }),
          );

          // ==========================================
          // LOGIKA: Update seluruh finalBill di akun penghuni dengan model baru
          // ==========================================
          const finalBillUpdate = {
            idTagihan: tagihanId,
            total: dataTagihanBaru.billAmount || 0,
            numberRoom: dataTagihanBaru.numberRoom || "",
            paymentStatus: dataTagihanBaru.paymentStatus || utils.BELUM_LUNAS,
            periodStart: dataTagihanBaru.periodStart || null, // Perubahan
            periodEnd: dataTagihanBaru.periodEnd || null, // Perubahan
            dueDate: dataTagihanBaru.dueDate || null,
          };

          const updateAkunPromise = db.collection("akun").doc(idAkun)
              .update({"dataPenghuni.finalBill": finalBillUpdate})
              .catch((e) =>
                error(`Gagal update finalBill untuk akun ${idAkun}`, e));

          allPromises.push(updateAkunPromise);
        });

        if (allPromises.length > 0) {
          await Promise.all(allPromises);
          info(`Berhasil Create Tagihan: `+
              `Dashboard updated, Notif sent, finalBill synced.`);
        }
      } catch (e) {
        error(`GAGAL Create Notif Tagihan Baru id:` +
          ` ${event.params["tagihanId"]}`, e);
      }
      return null;
    });

// --- 3. DELETE TAGIHAN ---
exports.onTagihanDelete = onDocumentDeleted("tagihan/{tagihanId}",
    async (event) => {
      try {
        if (!event.data) return null;

        const data = event.data.data();
        const proofOfPayment = data.proofOfPayment;
        const paymentStatus = data.paymentStatus;
        const residentIds = data.residentAccountIdList || [];
        const tagihanId = event.params["tagihanId"];
        const db = getFirestore();
        const allPromises = [];

        // A. Hapus Storage (Bukti Bayar)
        if (proofOfPayment) {
          const filePath = utils.getFilePathFromUrl(proofOfPayment);
          if (filePath) {
            allPromises.push(
                admin.storage().bucket().file(filePath).delete()
                    .catch((err) => {
                      // Ignore 404, log other errors
                      if (err.code !== 404) error("Gagal hapus file", err);
                    }),
            );
          }
        }

        // B. Hapus Notifikasi Terkait (Cascade Delete)
        const notifSnapshot = await db.collection("notifikasi")
            .where("idDetailReferensi", "==", tagihanId)
            .get();

        if (!notifSnapshot.empty) {
          const batch = db.batch();
          notifSnapshot.docs.forEach((doc) => {
            batch.delete(doc.ref);
          });

          allPromises.push(batch.commit());
        }

        // C. Update Statistik Dashboard (Pengurangan agar konsisten)
        let statsUpdate = null;
        if (paymentStatus === utils.BELUM_LUNAS) {
          // Kalau yang dihapus tagihan belum lunas -> Kurangi Unpaid
          statsUpdate = {
            amountOfUnpaidBills: FieldValue.increment(-1),
          };
        } else if (paymentStatus === utils.MENUNGGU_VERIFIKASI) {
          // Kalau yang dihapus tagihan waiting -> Kurangi NeedsVerif
          statsUpdate = {
            billAmountNeedsVerification: FieldValue.increment(-1),
          };
        }

        if (statsUpdate) {
          allPromises.push(utils.updateAdminDashboardStat(db, statsUpdate));
        }

        // ==========================================
        // LOGIKA: Fallback finalBill menggunakan orderBy("periodStart", "desc")
        // ==========================================
        residentIds.forEach((idAkun) => {
          const updateAkunPromise = db.collection("akun").doc(idAkun).get()
              .then(async (docSnap) => {
                if (docSnap.exists) {
                  const akunData = docSnap.data();

                  // Jika tagihan yang dihapus adalah
                  // tagihan yang sedang nangkring di finalBill
                  if (akunData?.dataPenghuni?.finalBill?.idTagihan ===
                      tagihanId) {
                    // Cari tagihan bulan sebelumnya untuk
                    // penghuni ini menggunakan periodStart
                    const prevTagihanQuery = await db.collection("tagihan")
                        .where("residentAccountIdList",
                            "array-contains", idAkun)
                        .orderBy("periodStart", "desc") // Perubahan disini
                        .limit(1)
                        .get();

                    if (!prevTagihanQuery.empty) {
                      // Ada tagihan lama, ganti dengan data tagihan lama
                      const prevTagihanDoc = prevTagihanQuery.docs[0];
                      const prevTagihanData = prevTagihanDoc.data();

                      const fallbackBill = {
                        idTagihan: prevTagihanDoc.id,
                        total: prevTagihanData.billAmount || 0,
                        numberRoom: prevTagihanData.numberRoom || "",
                        paymentStatus: prevTagihanData.paymentStatus ||
                            utils.BELUM_LUNAS,
                        periodStart: prevTagihanData.periodStart ||
                            Timestamp.now(),
                        periodEnd: prevTagihanData.periodEnd || Timestamp.now(),
                        dueDate: prevTagihanData.dueDate || Timestamp.now(),
                      };

                      return docSnap.ref.update({
                        "dataPenghuni.finalBill": fallbackBill,
                      });
                    } else {
                      // Tidak ada tagihan sama sekali (kosong)
                      return docSnap.ref.update({
                        "dataPenghuni.finalBill": null,
                      });
                    }
                  }
                }
                return null;
              }).catch((e) =>
                error(`Gagal rollback finalBill untuk akun ${idAkun}`, e));

          allPromises.push(updateAkunPromise);
        });

        await Promise.all(allPromises);
        info(`Tagihan ${tagihanId} Deleted. Clean up complete.`);
      } catch (e) {
        error(`GAGAL proses onTagihanDelete untuk ID: ` +
              `${event.params["tagihanId"]}`, e);
      }
      return null;
    });
