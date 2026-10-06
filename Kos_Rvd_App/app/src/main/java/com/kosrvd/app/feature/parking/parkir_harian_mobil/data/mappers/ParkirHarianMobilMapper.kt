package com.kosrvd.app.feature.parking.parkir_harian_mobil.data.mappers

import com.kosrvd.app.core.domain.models.Account
import com.kosrvd.app.feature.parking.parkir_harian_mobil.data.repository.dto.ParkirHarianMobilDto
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.ParkirHarianMobil

fun ParkirHarianMobilDto.toParkirHarianMobil(): ParkirHarianMobil {
    return ParkirHarianMobil(
        idParkirHarianMobil = this.idParkirHarianMobil,
        idZonaParkir = this.idZonaParkir,
        numberPlate = this.numberPlate,
        carBrand = this.carBrand,
        carName = this.carName,
        notes = this.notes,
        notesRejected = this.notesRejected,
        startDate = this.startDate,
        completionDate = this.completionDate,
        paymentStatus = this.paymentStatus,
        totalCost = this.totalCost,
        idPemakai = this.idPemakai,
        namaPemakai = this.namaPemakai,
        kamarPemakai = this.kamarPemakai,
        parkingStatus = this.parkingStatus,
        createdByRole = this.createdByRole,
    )
}

fun Account.toInfoPenghuniParking(): InfoPenghuniParking {

    val numberRoom = dataPenghuni?.numberRoom ?: "Tidak Memakai Kamar"

    return InfoPenghuniParking(
        idPemakai = idAkun,
        namaPemakai = name,
        kamarPemakai = numberRoom
    )
}