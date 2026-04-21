package com.example.love.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class LoveFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        remoteMessage.notification?.let { notification ->
            // Можно показать локальное уведомление с вопросом дня
            // NotificationCompat.Builder(this, CHANNEL_ID)...
        }
        remoteMessage.data["question"]?.let { question ->
            // Сохранить или показать вопрос дня из payload
        }
    }

    override fun onNewToken(token: String) {
        // Отправить token на сервер для рассылки push (вопрос дня)
    }
}
