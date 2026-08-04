const {onDocumentUpdated} = require("firebase-functions/v2/firestore");
const {getFirestore} = require("firebase-admin/firestore");
const {info, error} = require("firebase-functions/logger");

exports.onZonaParkirUpdate = onDocumentUpdated("zonaParkiran/{zonaParkirId}",
    async (event) => {
      try {
        if (!event.data) return null;

        const zonaParkirId = event.params["zonaParkirId"];
        const dataBefore = event.data.before.data();
        const dataAfter = event.data.after.data();

        if (!dataBefore || !dataAfter) return null;

        // --- DETEKSI PERUBAHAN HARGA BULANAN ---
        const monthlyFeeChanged =
            dataBefore.monthlyFee !== dataAfter.monthlyFee;

        // Early Return: Jika tidak ada
        // perubahan pada harga bulanan, skip (hemat kuota)
        if (!monthlyFeeChanged) {
          info(`Tidak ada perubahan monthlyFee `+
              `pada zona ${zonaParkirId}. Skipping...`);
          return null;
        }

        const db = getFirestore();

        // Query dokumen penyewaan aktif yang terikat dengan zona parkir ini
        const penyewaanQuery = db.collection("penyewaan")
            .where("rentalStatus", "==", "Aktif")
            .where("pemakaianParkirMobilBulanan.zonaParkir.idZonaParkir",
                "==", zonaParkirId);

        const snapshot = await penyewaanQuery.get();
        if (snapshot.empty) {
          info(`Tidak ada penyewaan aktif yang `+
              `menggunakan zona ${zonaParkirId}.`);
          return null;
        }

        // Kumpulkan semua promise update
        const updates = [];
        snapshot.forEach((doc) => {
          updates.push(
              doc.ref.update({
                "pemakaianParkirMobilBulanan.zonaParkir.monthlyFee":
                dataAfter.monthlyFee,
              }),
          );
        });

        await Promise.all(updates);
        info(`Berhasil update monthlyFee pada `+
            `${updates.length} data Penyewaan Aktif.`);

        return null;
      } catch (e) {
        error(`Terjadi kesalahan pada onZonaParkirUpdate: ${e.message}`, e);
        return null;
      }
    });
