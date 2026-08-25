package com.example.data.repository

import android.content.Context
import com.example.data.local.AnnouncementDao
import com.example.data.local.DocumentDao
import com.example.data.local.MemberDao
import com.example.data.local.NotificationDao
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DocumentEntity
import com.example.data.model.MemberEntity
import com.example.data.model.PushNotificationEntity
import com.example.util.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val context: Context,
    private val memberDao: MemberDao,
    private val documentDao: DocumentDao,
    private val announcementDao: AnnouncementDao,
    private val notificationDao: NotificationDao
) {
    // Flow streams for UI
    val allMembers: Flow<List<MemberEntity>> = memberDao.getAllMembers()
    val memberCount: Flow<Int> = memberDao.getMemberCount()

    val allDocuments: Flow<List<DocumentEntity>> = documentDao.getAllDocuments()
    val documentCount: Flow<Int> = documentDao.getDocumentCount()

    val allAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.getAllAnnouncements()
    val urgentAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.getUrgentAnnouncements()
    val announcementCount: Flow<Int> = announcementDao.getAnnouncementCount()

    val allNotifications: Flow<List<PushNotificationEntity>> = notificationDao.getAllNotifications()
    val unreadNotificationCount: Flow<Int> = notificationDao.getUnreadCount()

    // Member Operations
    suspend fun registerMember(
        name: String,
        email: String,
        phone: String,
        role: String,
        department: String,
        notes: String
    ): Long {
        val colorPalettes = listOf("#1E40AF", "#0D9488", "#D97706", "#7C3AED", "#2563EB", "#059669")
        val chosenColor = colorPalettes.random()
        val randomNum = (1000..9999).random()
        val randomSuffix = (10..99).random()
        val idCard = "ID-$randomNum-$randomSuffix"

        val member = MemberEntity(
            fullName = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            role = role,
            department = department,
            status = "Aktif",
            joinedTimestamp = System.currentTimeMillis(),
            avatarColorHex = chosenColor,
            idCardNumber = idCard,
            notes = notes.trim()
        )
        val id = memberDao.insertMember(member)

        // Trigger real-time push notification for registration
        val notifTitle = "Pendaftaran Anggota Berhasil"
        val notifBody = "Jemaat baru '${member.fullName}' (${member.role}) telah terdaftar dengan ID $idCard di komisi $department."
        val notifEntity = PushNotificationEntity(
            title = notifTitle,
            body = notifBody,
            timestamp = System.currentTimeMillis(),
            category = "Member"
        )
        notificationDao.insertNotification(notifEntity)
        NotificationHelper.sendPushNotification(context, notifTitle, notifBody, category = "Member")

        return id
    }

    suspend fun updateMemberDetails(
        id: Long,
        name: String,
        email: String,
        phone: String,
        role: String,
        department: String,
        status: String,
        notes: String
    ) {
        val existing = memberDao.getMemberById(id) ?: return
        val updated = existing.copy(
            fullName = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            role = role,
            department = department,
            status = status,
            notes = notes.trim()
        )
        memberDao.updateMember(updated)

        val notifTitle = "Data Anggota Diperbarui"
        val notifBody = "Profil '${updated.fullName}' diperbarui ($status - $department)."
        val notifEntity = PushNotificationEntity(
            title = notifTitle,
            body = notifBody,
            timestamp = System.currentTimeMillis(),
            category = "Member"
        )
        notificationDao.insertNotification(notifEntity)
        NotificationHelper.sendPushNotification(context, notifTitle, notifBody, category = "Member")
    }

    suspend fun updateMemberStatus(member: MemberEntity, newStatus: String) {
        val updated = member.copy(status = newStatus)
        memberDao.updateMember(updated)

        val notifTitle = "Status Keanggotaan Berubah"
        val notifBody = "Status jemaat '${member.fullName}' telah diubah menjadi '$newStatus'."
        val notif = PushNotificationEntity(
            title = notifTitle,
            body = notifBody,
            timestamp = System.currentTimeMillis(),
            category = "Member"
        )
        notificationDao.insertNotification(notif)
        NotificationHelper.sendPushNotification(context, notifTitle, notifBody, category = "Member")
    }

    suspend fun deleteMember(member: MemberEntity) {
        memberDao.deleteMember(member)
    }

    // Document Operations
    suspend fun uploadDocument(
        title: String,
        description: String,
        category: String,
        fileType: String,
        fileSizeKb: Int,
        uploadedBy: String,
        isAdmin: Boolean
    ): Long {
        val document = DocumentEntity(
            title = title.trim(),
            description = description.trim(),
            fileCategory = category,
            fileType = fileType.uppercase(),
            fileSizeKb = fileSizeKb,
            uploadTimestamp = System.currentTimeMillis(),
            uploadedBy = uploadedBy,
            isAdminUpload = isAdmin,
            downloadCount = 0,
            isDownloaded = false
        )
        val id = documentDao.insertDocument(document)

        // Trigger push notification about new document
        val notifTitle = "Dokumen Baru Telah Dimuat"
        val notifBody = "Administrator mengunggah '${document.title}' ($category, $fileType). Segera unduh untuk membaca."
        val notif = PushNotificationEntity(
            title = notifTitle,
            body = notifBody,
            timestamp = System.currentTimeMillis(),
            category = "Document"
        )
        notificationDao.insertNotification(notif)
        NotificationHelper.sendPushNotification(context, notifTitle, notifBody, category = "Document")

        return id
    }

    suspend fun downloadDocument(
        document: DocumentEntity,
        onProgress: (Float) -> Unit
    ) {
        // Simulate real-time progress chunks
        for (step in 1..10) {
            delay(120)
            onProgress(step / 10f)
        }
        val mockLocalPath = "/storage/emulated/0/Download/${document.title}"
        documentDao.markDocumentDownloaded(document.id, mockLocalPath)

        val notifTitle = "Unduhan Selesai"
        val notifBody = "Berkas '${document.title}' (${document.fileSizeKb} KB) berhasil disimpan ke memori perangkat."
        val notif = PushNotificationEntity(
            title = notifTitle,
            body = notifBody,
            timestamp = System.currentTimeMillis(),
            category = "Download"
        )
        notificationDao.insertNotification(notif)
        NotificationHelper.sendPushNotification(context, notifTitle, notifBody, category = "Download")
    }

    suspend fun deleteDocument(document: DocumentEntity) {
        documentDao.deleteDocument(document)
    }

    // Announcement Operations
    suspend fun publishAnnouncement(
        title: String,
        content: String,
        category: String,
        isUrgent: Boolean,
        author: String
    ): Long {
        val announcement = AnnouncementEntity(
            title = title.trim(),
            content = content.trim(),
            category = category,
            timestamp = System.currentTimeMillis(),
            isUrgent = isUrgent,
            author = author,
            viewCount = 0
        )
        val id = announcementDao.insertAnnouncement(announcement)

        // Trigger urgent / broadcast push notification
        val notifTitle = if (isUrgent) "🚨 WARTA DARURAT: ${announcement.title}" else "📢 Warta Jemaat: ${announcement.title}"
        val notifBody = announcement.content.take(120) + if (announcement.content.length > 120) "..." else ""
        val notifCat = if (isUrgent) "Urgent" else "Broadcast"
        val notif = PushNotificationEntity(
            title = notifTitle,
            body = notifBody,
            timestamp = System.currentTimeMillis(),
            category = notifCat
        )
        notificationDao.insertNotification(notif)
        NotificationHelper.sendPushNotification(context, notifTitle, notifBody, category = notifCat)

        return id
    }

    suspend fun markAnnouncementRead(id: Long) {
        announcementDao.incrementView(id)
    }

    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) {
        announcementDao.deleteAnnouncement(announcement)
    }

    // Notification Operations
    suspend fun triggerTestPushNotification(title: String, body: String, category: String) {
        val notif = PushNotificationEntity(
            title = title,
            body = body,
            timestamp = System.currentTimeMillis(),
            category = category
        )
        notificationDao.insertNotification(notif)
        NotificationHelper.sendPushNotification(context, title, body)
    }

    suspend fun markNotificationAsRead(id: Long) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun clearAllNotifications() {
        notificationDao.clearAllNotifications()
    }
}
