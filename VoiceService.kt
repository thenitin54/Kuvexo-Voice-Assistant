package com.kuvexocore.voiceassistant

import android.app.*
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat

class VoiceService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "KuvexoVoice"
        val channel = NotificationChannel(channelId, "Kuvexo Active", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("KUVEXO CORE")
            .setContentText("Listening in background...")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()

        startForeground(1, notification)
        // यहाँ SpeechRecognizer का बैकग्राउंड लूप चलता है
        return START_STICKY
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
