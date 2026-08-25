package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DocumentEntity
import com.example.data.model.MemberEntity
import com.example.data.model.PushNotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MemberEntity::class,
        DocumentEntity::class,
        AnnouncementEntity::class,
        PushNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun documentDao(): DocumentDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inforealtime_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(
                            database.memberDao(),
                            database.documentDao(),
                            database.announcementDao(),
                            database.notificationDao()
                        )
                    }
                }
            }

            private suspend fun populateInitialData(
                memberDao: MemberDao,
                docDao: DocumentDao,
                announcementDao: AnnouncementDao,
                notifDao: NotificationDao
            ) {
                // Initial Announcements
                val now = System.currentTimeMillis()
                announcementDao.insertAnnouncement(
                    AnnouncementEntity(
                        title = "Jadwal Ibadah Raya Minggu & Perjamuan Kudus",
                        content = "Ibadah Raya GPdI Ciledug dilaksanakan setiap Minggu: Sesi 1 (07.00 WIB), Sesi 2 (09.30 WIB), dan Sesi 3 (17.00 WIB). Perjamuan Kudus diadakan pada Minggu pertama setiap bulan. Jemaat dimohon hadir tepat waktu.",
                        category = "KEGIATAN",
                        timestamp = now - (1000 * 60 * 15),
                        isUrgent = true,
                        author = "Gembala Sidang & Majelis",
                        viewCount = 384
                    )
                )
                announcementDao.insertAnnouncement(
                    AnnouncementEntity(
                        title = "Pertemuan Doa Puasa & Menara Doa Pelayanan",
                        content = "Diberitahukan kepada seluruh pelayan jemaat dan kaum Pria/Wanita (Pelprip/Pelwap) bahwa Doa Puasa diadakan setiap hari Sabtu pukul 08:30 WIB di Ruang Doa Lantai 2.",
                        category = "KEGIATAN",
                        timestamp = now - (1000 * 60 * 120),
                        isUrgent = false,
                        author = "Sekretariat GPdI Ciledug",
                        viewCount = 192
                    )
                )
                announcementDao.insertAnnouncement(
                    AnnouncementEntity(
                        title = "Pendaftaran Anggota Jemaat Baru & KTA Digital GPdI 2026",
                        content = "Bagi jemaat baru dan simpatisan yang ingin mendaftarkan keanggotaan resmi atau mutasi pelayanan, formulir dan KTA Digital resmi GPdI Ciledug dapat diakses melalui aplikasi ini.",
                        category = "INFORMASI UMUM",
                        timestamp = now - (1000 * 60 * 360),
                        isUrgent = false,
                        author = "Divisi Keanggotaan & Data",
                        viewCount = 512
                    )
                )

                // Initial Members of GPdI Ciledug
                memberDao.insertMember(
                    MemberEntity(
                        fullName = "Pdt. Samuel Tumbel, M.Th.",
                        email = "gembala@gpdiciledug.org",
                        phone = "+62 812-9876-5432",
                        role = "Gembala Sidang",
                        department = "Majelis Pertimbangan Rohani",
                        status = "Aktif",
                        joinedTimestamp = now - (1000L * 60 * 60 * 24 * 365 * 3),
                        avatarColorHex = "#1E40AF",
                        idCardNumber = "GPdI-CLD-001",
                        notes = "Gembala Sidang GPdI Ciledug."
                    )
                )
                memberDao.insertMember(
                    MemberEntity(
                        fullName = "Daniel Christian, S.Kom.",
                        email = "daniel.christian@gpdiciledug.org",
                        phone = "+62 813-8899-7711",
                        role = "Administrator",
                        department = "Multimedia & Sound System",
                        status = "Aktif",
                        joinedTimestamp = now - (1000L * 60 * 60 * 24 * 180),
                        avatarColorHex = "#0D9488",
                        idCardNumber = "GPdI-CLD-042",
                        notes = "Admin sistem informasi jemaat & live streaming warta ibadah."
                    )
                )
                memberDao.insertMember(
                    MemberEntity(
                        fullName = "Lidia Susanti",
                        email = "lidia.susanti@gmail.com",
                        phone = "+62 856-4321-9988",
                        role = "Koordinator Pelayanan",
                        department = "Pelwap (Kaum Wanita)",
                        status = "Aktif",
                        joinedTimestamp = now - (1000L * 60 * 60 * 24 * 90),
                        avatarColorHex = "#D97706",
                        idCardNumber = "GPdI-CLD-108",
                        notes = "Koordinator komisi doa & persekutuan wanita GPdI Ciledug."
                    )
                )
                memberDao.insertMember(
                    MemberEntity(
                        fullName = "Jonathan Kevin",
                        email = "kevin.jonathan@gmail.com",
                        phone = "+62 878-1122-3344",
                        role = "Pelayan Altar",
                        department = "Pelrap (Pemuda Remaja)",
                        status = "Aktif",
                        joinedTimestamp = now - (1000L * 60 * 60 * 24 * 30),
                        avatarColorHex = "#7C3AED",
                        idCardNumber = "GPdI-CLD-215",
                        notes = "Pemusik keyboard & tim praise youth service."
                    )
                )
                memberDao.insertMember(
                    MemberEntity(
                        fullName = "Maria Theresia",
                        email = "maria.theresia@gmail.com",
                        phone = "+62 811-2233-4455",
                        role = "Guru Sekolah Minggu",
                        department = "Pelnap (Anak)",
                        status = "Menunggu Verifikasi",
                        joinedTimestamp = now - (1000L * 60 * 60 * 12),
                        avatarColorHex = "#059669",
                        idCardNumber = "GPdI-CLD-304",
                        notes = "Calon pengajar sekolah minggu kelas pratama."
                    )
                )

                // Initial Administrator Documents
                docDao.insertDocument(
                    DocumentEntity(
                        title = "Warta_Jemaat_GPdI_Ciledug_Edisi_Agustus_2026.pdf",
                        description = "Warta jemaat mingguan berisikan pokok doa syafaat, laporan persembahan, jadwal ibadah, dan pengumuman kegiatan.",
                        fileCategory = "Warta Jemaat",
                        fileType = "PDF",
                        fileSizeKb = 2450,
                        uploadTimestamp = now - (1000 * 60 * 450),
                        uploadedBy = "Sekretariat Gereja",
                        isAdminUpload = true,
                        downloadCount = 184,
                        isDownloaded = true,
                        localDownloadPath = "/storage/emulated/0/Download/Warta_Jemaat_GPdI_Ciledug_Edisi_Agustus_2026.pdf"
                    )
                )
                docDao.insertDocument(
                    DocumentEntity(
                        title = "Jadwal_Pelayanan_Ibadah_Raya_Bulan_Ini.xlsx",
                        description = "Daftar susunan pelayan ibadah raya (Worship Leader, Singers, Pemusik, Multimedia, Usher, Kolektan).",
                        fileCategory = "Jadwal Pelayanan",
                        fileType = "XLSX",
                        fileSizeKb = 1120,
                        uploadTimestamp = now - (1000 * 60 * 300),
                        uploadedBy = "Koordinator Ibadah",
                        isAdminUpload = true,
                        downloadCount = 142,
                        isDownloaded = false
                    )
                )
                docDao.insertDocument(
                    DocumentEntity(
                        title = "Formulir_Pendaftaran_Penyerahan_Anak_Baptisan.pdf",
                        description = "Dokumen resmi permohonan sakramen baptisan selam dan penyerahan anak GPdI Ciledug.",
                        fileCategory = "Formulir Resmi",
                        fileType = "PDF",
                        fileSizeKb = 980,
                        uploadTimestamp = now - (1000 * 60 * 180),
                        uploadedBy = "Admin Tata Usaha",
                        isAdminUpload = true,
                        downloadCount = 76,
                        isDownloaded = false
                    )
                )
                docDao.insertDocument(
                    DocumentEntity(
                        title = "Materi_Khotbah_Pembinaan_Pemuridan_2026.pdf",
                        description = "Modul bahan ajar kelompok sel (Family Altar) dan seri pengajaran pemuridan jemaat dewasa.",
                        fileCategory = "Bahan Khotbah & Modul",
                        fileType = "PDF",
                        fileSizeKb = 3890,
                        uploadTimestamp = now - (1000 * 60 * 60),
                        uploadedBy = "Tim Pengajaran",
                        isAdminUpload = true,
                        downloadCount = 210,
                        isDownloaded = false
                    )
                )

                // Initial Push Notifications
                notifDao.insertNotification(
                    PushNotificationEntity(
                        title = "Selamat Datang di Portal GPdI CILEDUG",
                        body = "Sistem informasi real-time jemaat, warta ibadah, KTA digital, dan dokumen resmi gereja siap digunakan.",
                        timestamp = now - (1000 * 60 * 30),
                        isRead = false,
                        category = "System"
                    )
                )
                notifDao.insertNotification(
                    PushNotificationEntity(
                        title = "Warta Jemaat Edisi Terbaru Telah Terbit",
                        body = "Warta Jemaat GPdI Ciledug Edisi Agustus 2026 telah diunggah oleh Sekretariat Gereja. Silakan unduh di tab Berkas.",
                        timestamp = now - (1000 * 60 * 60),
                        isRead = false,
                        category = "Document"
                    )
                )
            }
        }
    }
}
