package com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.usecase

import com.google.firebase.Timestamp
import com.kosrvd.app.core.data.constant.Constant
import com.kosrvd.app.core.domain.usecase.CheckNetworkUseCase
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.DataParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.InfoPenghuniParking
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.model.TambahParkirHarianMobil
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.LocationRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.repository.ParkirHarianMobilRepository
import com.kosrvd.app.feature.parking.parkir_harian_mobil.domain.utils.ParkingLocationValidation
import javax.inject.Inject

class CheckInParkirPenghuniUseCase @Inject constructor(
    private val parkirHarianMobilRepository: ParkirHarianMobilRepository,
    private val checkNetworkUseCase: CheckNetworkUseCase,
    private val validateParkingLocationUseCase: ValidateParkingLocationUseCase,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(
        idZonaParkir: String,
        infoPenghuni: InfoPenghuniParking?,
        dataParking: DataParking,
    ): Result<Unit, DataError> {
        if (!checkNetworkUseCase()) {
            return Result.Error(DataError.NETWORK_NO_INTERNET)
        }

        if (infoPenghuni == null) {
            return Result.Error(DataError.BUSINESS_RESIDENT_NOT_FOUND)
        }

        val locationData = locationRepository.getCurrentLocation()
        if (locationData is Result.Error) {
            return Result.Error(locationData.error)
        }

        val location = (locationData as Result.Success).data
        val validationResult = validateParkingLocationUseCase(location)
        val dataValidation = when(validationResult){
            is ParkingLocationValidation.AccuracyTooLow -> return Result.Error(DataError.LOCATION_ACCURACY_TOO_LOW)
            is ParkingLocationValidation.OutsideRadius -> return Result.Error(DataError.LOCATION_OUTSIDE_RADIUS)
            is ParkingLocationValidation.InsideRadius -> {
                TambahParkirHarianMobil(
                    idZonaParkir = idZonaParkir,
                    numberPlate = dataParking.numberPlate,
                    carBrand = dataParking.carBrand,
                    carName = dataParking.carName,
                    notes = dataParking.notes,
                    notesRejected = "",
                    startDate = Timestamp.now(),
                    paymentStatus = Constant.BELUM_BAYAR,
                    totalCost = null,
                    idPemakai = infoPenghuni.idPemakai,
                    namaPemakai = infoPenghuni.namaPemakai,
                    kamarPemakai = infoPenghuni.kamarPemakai,
                    completionDate = null,
                    parkingStatus = Constant.SEDANG_PARKIR,
                    createdByRole = Constant.PENGHUNI_ROLE,
                )
            }
        }

        return parkirHarianMobilRepository.addParkirHarianMobil(dataValidation)
    }
}
