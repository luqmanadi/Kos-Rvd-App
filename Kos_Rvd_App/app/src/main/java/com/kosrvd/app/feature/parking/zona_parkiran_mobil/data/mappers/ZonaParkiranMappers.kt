package com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.mappers

import com.kosrvd.app.feature.parking.zona_parkiran_mobil.data.repository.dto.ZonaParkiranDto
import com.kosrvd.app.feature.parking.zona_parkiran_mobil.domain.model.ZonaParkiran
import com.kosrvd.app.feature.rental.domain.model.InfoZonaParkir

fun ZonaParkiranDto.toZonaParkiran(): ZonaParkiran {
    return ZonaParkiran(
        idZonaParkir = this.idZonaParkir,
        monthlyFee = this.monthlyFee,
        dailyCosts = this.dailyCosts,
        capacity = this.capacity,
        slotDipakaiParkirBulanan = this.slotDipakaiParkirBulanan,
        slotDipakaiParkirHarian = this.slotDipakaiParkirHarian,
        slotDipakaiOlehTamuHomestay = this.slotDipakaiOlehTamuHomestay,
    )
}

fun List<ZonaParkiranDto>.toZonaParkiranList(): List<ZonaParkiran> {
    return this.map { it.toZonaParkiran() }
}

fun ZonaParkiran.toInfoZonaParkir(): InfoZonaParkir{
    return InfoZonaParkir(
        idZonaParkir = this.idZonaParkir,
        monthlyFee = this.monthlyFee
    )
}