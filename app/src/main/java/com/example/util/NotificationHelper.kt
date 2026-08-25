package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_ID_URGENT = "channel_gpdi_urgent"
    const val CHANNEL_NAME_URGENT = "🚨 Warta Penting & Siaran Darurat"
    const val CHANNEL_DESC_URGENT = "Notifikasi prioritas tinggi untuk warta khusus, siaran mendesak, dan pengumuman jemaat."

    const val CHANNEL_ID_DOCS = "channel_gpdi_documents"
    const val CHANNEL_NAME_DOCS = "📄 Dokumen & Warta Jemaat"
    const val CHANNEL_DESC_DOCS = "Notifikasi saat administrator mengunggah warta mingguan, jadwal pelayanan, atau formulir baru."

    const val CHANNEL_ID_MEMBERS = "channel_gpdi_members"
    const val CHANNEL_NAME_MEMBERS = "👥 Keanggotaan & Pelayanan Jemaat"
    const val CHANNEL_DESC_MEMBERS = "Notifikasi status pendaftaran jemaat baru, verifikasi KTA, dan mutasi komisi pelayanan."

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            // 1. Urgent Channel (High priority, strong vibration, lights)
            val urgentChannel = NotificationChannel(
                CHANNEL_ID_URGENT,
                CHANNEL_NAME_URGENT,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC_URGENT
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300, 150, 300)
                setSound(defaultSoundUri, audioAttributes)
            }

            // 2. Documents Channel
            val docsChannel = NotificationChannel(
                CHANNEL_ID_DOCS,
                CHANNEL_NAME_DOCS,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC_DOCS
                enableLights(true)
                lightColor = Color.CYAN
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
                setSound(defaultSoundUri, audioAttributes)
            }

            // 3. Members Channel
            val membersChannel = NotificationChannel(
                CHANNEL_ID_MEMBERS,
                CHANNEL_NAME_MEMBERS,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC_MEMBERS
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 150, 100, 150)
                setSound(defaultSoundUri, audioAttributes)
            }

            notificationManager.createNotificationChannels(listOf(urgentChannel, docsChannel, membersChannel))
        }
    }

    fun sendPushNotification(
        context: Context,
        title: String,
        message: String,
        category: String = "General",
        notificationId: Int = System.currentTimeMillis().toInt()
    ) {
        createNotificationChannel(context)

        val channelId = when (category.lowercase()) {
            "urgent", "darurat", "penting" -> CHANNEL_ID_URGENT
            "document", "dokumen", "berkas", "download", "unduhan" -> CHANNEL_ID_DOCS
            "member", "anggota", "jemaat" -> CHANNEL_ID_MEMBERS
            else -> CHANNEL_ID_DOCS
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val isUrgent = category.equals("urgent", ignoreCase = true) || category.equals("darurat", ignoreCase = true)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSubText("GPdI CILEDUG")
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setPriority(if (isUrgent) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)

        val notificationManager = NotificationManagerCompat.from(context)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(notificationId, builder.build())
        }
    }
}
