package tmg.flashback.composeApp.firebase

import swiftPMImport.tmg.flashback.composeApp.FIRMessaging
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.annotation.Single
import tmg.flashback.infrastructure.log.logDebug
import tmg.flashback.infrastructure.log.logInfo
import tmg.flashback.notifications.firebase.FirebaseMessagingService
import kotlin.coroutines.suspendCoroutine

@OptIn(ExperimentalForeignApi::class)
@Single
internal actual class FirebaseMessagingServiceImpl actual constructor() : FirebaseMessagingService {
    actual override suspend fun subscribeToTopic(topicId: String) = suspendCoroutine { continuation ->
        FIRMessaging.messaging().subscribeToTopic(topic = topicId) { error ->
            logDebug("Firebase", "Subscribed to notification topic '$topicId' ($error)")
            continuation.resumeWith(Result.success(error == null))
        }
    }

    actual override suspend fun unsubscribeFromTopic(topicId: String) = suspendCoroutine { continuation ->
        FIRMessaging.messaging().unsubscribeFromTopic(topicId) { error ->
            logDebug("Firebase", "Unsubscribed from notification topic '$topicId' ($error)")
            continuation.resumeWith(Result.success(error == null))
        }
    }
}