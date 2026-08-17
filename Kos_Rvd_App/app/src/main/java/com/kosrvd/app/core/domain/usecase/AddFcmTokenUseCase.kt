package com.kosrvd.app.core.domain.usecase

import com.google.firebase.Timestamp
import com.google.firebase.installations.FirebaseInstallations
import com.google.firebase.messaging.FirebaseMessaging
import com.kosrvd.app.core.data.networking.safeCall
import com.kosrvd.app.core.domain.models.FcmToken
import com.kosrvd.app.core.domain.repository.AccountRepository
import com.kosrvd.app.core.domain.repository.DeviceInfoProvider
import com.kosrvd.app.core.domain.utils.DataError
import com.kosrvd.app.core.domain.utils.Result
import com.kosrvd.app.core.domain.utils.onError
import com.kosrvd.app.core.domain.utils.onSuccess
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AddFcmTokenUseCase @Inject constructor() {
    suspend operator fun invoke(): Result<Unit, DataError>{
        return safeCall {
            // register FCM
            FirebaseMessaging.getInstance().register().await()
            Result.Success(Unit)
        }
    }
}