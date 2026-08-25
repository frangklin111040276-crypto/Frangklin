package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String, // e.g. "Anggota Reguler", "Pengurus", "Staff Teknis", "Administrator", "Koordinator Wilayah"
    val department: String, // e.g. "Teknologi Informasi", "Administrasi", "Keanggotaan", "Publikasi & Humas", "Operasional"
    val status: String = "Aktif", // "Aktif", "Menunggu Verifikasi", "Pending"
    val joinedTimestamp: Long = System.currentTimeMillis(),
    val avatarColorHex: String = "#1E40AF",
    val idCardNumber: String = "ID-${(1000..9999).random()}-${(10..99).random()}",
    val notes: String = ""
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val fileCategory: String, // "Surat Keputusan", "Laporan & Rekap", "Formulir Resmi", "Panduan / Modul", "Data Arsip"
    val fileType: String, // "PDF", "XLSX", "DOCX", "ZIP", "PNG"
    val fileSizeKb: Int,
    val uploadTimestamp: Long = System.currentTimeMillis(),
    val uploadedBy: String, // "Administrator", "Admin Humas", "Pengguna"
    val isAdminUpload: Boolean = true,
    val downloadCount: Int = 0,
    val isDownloaded: Boolean = false,
    val localDownloadPath: String? = null
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // "PENTING", "KEGIATAN", "PEMBARUAN SISTEM", "DOKUMEN BARU", "INFORMASI UMUM"
    val timestamp: Long = System.currentTimeMillis(),
    val isUrgent: Boolean = false,
    val author: String = "Admin Pusat",
    val isRead: Boolean = false,
    val viewCount: Int = 1
)

@Entity(tableName = "notifications")
data class PushNotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val category: String = "Info", // "Broadcast", "Document", "Member", "System"
    val actionPayload: String? = null
)
