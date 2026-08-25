package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DocumentEntity
import com.example.data.model.MemberEntity
import com.example.data.model.PushNotificationEntity
import com.example.data.repository.AppRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ScreenTab {
    HOME,
    MEMBERS,
    DOCUMENTS,
    NOTIFICATIONS,
    ADMIN
}

data class RealtimeStatus(
    val isConnected: Boolean = true,
    val latencyMs: Int = 28,
    val lastSyncTime: String = "Baru saja",
    val activeConnections: Int = 142
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = AppRepository(
            context = application,
            memberDao = db.memberDao(),
            documentDao = db.documentDao(),
            announcementDao = db.announcementDao(),
            notificationDao = db.notificationDao()
        )
        startRealtimeTicker()
    }

    // Active Navigation
    private val _currentTab = MutableStateFlow(ScreenTab.HOME)
    val currentTab: StateFlow<ScreenTab> = _currentTab.asStateFlow()

    // Mode Administrator vs Mode Pengguna
    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    // Real-time Connectivity Status
    private val _realtimeStatus = MutableStateFlow(RealtimeStatus())
    val realtimeStatus: StateFlow<RealtimeStatus> = _realtimeStatus.asStateFlow()

    // Search and Filter States
    val memberSearchQuery = MutableStateFlow("")
    val memberFilterRole = MutableStateFlow("Semua")
    val memberFilterDepartment = MutableStateFlow("Semua")
    val memberFilterStatus = MutableStateFlow("Semua")

    val documentSearchQuery = MutableStateFlow("")
    val documentFilterCategory = MutableStateFlow("Semua")

    // Active Dialogs & Selected Items
    val selectedMemberForProfile = MutableStateFlow<MemberEntity?>(null)
    val selectedMemberForEdit = MutableStateFlow<MemberEntity?>(null)
    val selectedMemberForCard = MutableStateFlow<MemberEntity?>(null)
    val selectedDocumentForPreview = MutableStateFlow<DocumentEntity?>(null)
    val selectedAnnouncementForDetail = MutableStateFlow<AnnouncementEntity?>(null)

    val showAddMemberSheet = MutableStateFlow(false)
    val showUploadDocumentSheet = MutableStateFlow(false)
    val showBroadcastSheet = MutableStateFlow(false)

    // Download Progress per Document ID
    private val _downloadProgress = MutableStateFlow<Map<Long, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<Long, Float>> = _downloadProgress.asStateFlow()

    // Data streams from repository
    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val urgentAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.urgentAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMembers: StateFlow<List<MemberEntity>> = repository.allMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredMembers: StateFlow<List<MemberEntity>> = combine(
        repository.allMembers,
        memberSearchQuery,
        memberFilterRole,
        memberFilterDepartment,
        memberFilterStatus
    ) { members, query, roleFilter, deptFilter, statusFilter ->
        members.filter { member ->
            val matchQuery = query.isBlank() ||
                member.fullName.contains(query, ignoreCase = true) ||
                member.email.contains(query, ignoreCase = true) ||
                member.department.contains(query, ignoreCase = true) ||
                member.idCardNumber.contains(query, ignoreCase = true)
            val matchRole = roleFilter == "Semua" || member.role == roleFilter
            val matchDept = deptFilter == "Semua" || member.department == deptFilter
            val matchStatus = statusFilter == "Semua" || member.status == statusFilter
            matchQuery && matchRole && matchDept && matchStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDocuments: StateFlow<List<DocumentEntity>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredDocuments: StateFlow<List<DocumentEntity>> = combine(
        repository.allDocuments,
        documentSearchQuery,
        documentFilterCategory
    ) { docs, query, categoryFilter ->
        docs.filter { doc ->
            val matchQuery = query.isBlank() ||
                doc.title.contains(query, ignoreCase = true) ||
                doc.description.contains(query, ignoreCase = true) ||
                doc.uploadedBy.contains(query, ignoreCase = true)
            val matchCategory = categoryFilter == "Semua" || doc.fileCategory == categoryFilter
            matchQuery && matchCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<PushNotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = repository.unreadNotificationCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val memberCount: StateFlow<Int> = repository.memberCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val documentCount: StateFlow<Int> = repository.documentCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // User Feedback Message (Snackbar)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setTab(tab: ScreenTab) {
        _currentTab.value = tab
    }

    fun toggleAdminMode() {
        _isAdminMode.value = !_isAdminMode.value
        val modeName = if (_isAdminMode.value) "Mode Administrator Aktif" else "Mode Pengguna Biasa Aktif"
        showSnackbar(modeName)
    }

    // Real-time live status loop simulation
    private var tickerJob: Job? = null
    private fun startRealtimeTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            while (true) {
                delay(4000)
                val newLatency = (16..42).random()
                val currentMembers = (138..155).random()
                val timeStr = timeFormat.format(Date())
                _realtimeStatus.value = RealtimeStatus(
                    isConnected = true,
                    latencyMs = newLatency,
                    lastSyncTime = timeStr,
                    activeConnections = currentMembers
                )
            }
        }
    }

    // Register Member
    fun registerNewMember(
        name: String,
        email: String,
        phone: String,
        role: String,
        department: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {
            showSnackbar("Mohon lengkapi Nama, Email, dan No. Telepon.")
            return
        }
        viewModelScope.launch {
            val id = repository.registerMember(
                name = name,
                email = email,
                phone = phone,
                role = role,
                department = department,
                notes = notes
            )
            showSnackbar("Anggota '$name' berhasil didaftarkan secara real-time!")
            showAddMemberSheet.value = false
            onSuccess()
        }
    }

    // Upload Document
    fun uploadNewDocument(
        title: String,
        description: String,
        category: String,
        fileType: String,
        fileSizeKb: Int,
        uploadedBy: String,
        isAdmin: Boolean,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank()) {
            showSnackbar("Nama berkas tidak boleh kosong.")
            return
        }
        viewModelScope.launch {
            repository.uploadDocument(
                title = title,
                description = description,
                category = category,
                fileType = fileType,
                fileSizeKb = fileSizeKb,
                uploadedBy = uploadedBy,
                isAdmin = isAdmin
            )
            showSnackbar("Berkas '$title' berhasil dimuat & notifikasi push dikirim!")
            showUploadDocumentSheet.value = false
            onSuccess()
        }
    }

    // Download Document with Progress simulation
    fun downloadDocumentFile(document: DocumentEntity) {
        if (_downloadProgress.value.containsKey(document.id)) {
            showSnackbar("Berkas sedang dalam proses pengunduhan...")
            return
        }
        viewModelScope.launch {
            showSnackbar("Memulai unduhan '${document.title}'...")
            repository.downloadDocument(document) { progress ->
                _downloadProgress.value = _downloadProgress.value.toMutableMap().apply {
                    if (progress >= 1f) {
                        remove(document.id)
                    } else {
                        put(document.id, progress)
                    }
                }
            }
            showSnackbar("Berkas '${document.title}' berhasil diunduh!")
        }
    }

    // Publish Broadcast Announcement
    fun publishBroadcast(
        title: String,
        content: String,
        category: String,
        isUrgent: Boolean,
        author: String,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank() || content.isBlank()) {
            showSnackbar("Judul dan isi pengumuman wajib diisi.")
            return
        }
        viewModelScope.launch {
            repository.publishAnnouncement(
                title = title,
                content = content,
                category = category,
                isUrgent = isUrgent,
                author = author
            )
            showSnackbar("Pengumuman berhasil disiarkan ke seluruh pengguna!")
            showBroadcastSheet.value = false
            onSuccess()
        }
    }

    // Push Notification Test Simulation
    fun sendInstantPushNotification(title: String, body: String, category: String = "Broadcast") {
        viewModelScope.launch {
            repository.triggerTestPushNotification(title, body, category)
            showSnackbar("Notifikasi Push Terkirim ke Perangkat!")
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
            showSnackbar("Semua notifikasi ditandai telah dibaca.")
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
            showSnackbar("Riwayat notifikasi telah dibersihkan.")
        }
    }

    fun updateMemberDetails(
        id: Long,
        name: String,
        email: String,
        phone: String,
        role: String,
        department: String,
        status: String,
        notes: String,
        onSuccess: () -> Unit = {}
    ) {
        if (name.isBlank()) {
            showSnackbar("Nama lengkap wajib diisi.")
            return
        }
        viewModelScope.launch {
            repository.updateMemberDetails(
                id = id,
                name = name,
                email = email,
                phone = phone,
                role = role,
                department = department,
                status = status,
                notes = notes
            )
            showSnackbar("Data jemaat '$name' berhasil diperbarui!")
            selectedMemberForEdit.value = null
            onSuccess()
        }
    }

    fun updateMemberStatus(member: MemberEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateMemberStatus(member, newStatus)
            showSnackbar("Status '${member.fullName}' diubah menjadi $newStatus")
        }
    }

    fun deleteMemberItem(member: MemberEntity) {
        viewModelScope.launch {
            repository.deleteMember(member)
            showSnackbar("Data jemaat '${member.fullName}' telah dihapus.")
            if (selectedMemberForProfile.value?.id == member.id) {
                selectedMemberForProfile.value = null
            }
        }
    }

    fun deleteDocumentItem(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
            showSnackbar("Berkas '${doc.title}' telah dihapus.")
        }
    }

    fun deleteAnnouncementItem(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcement)
            showSnackbar("Pengumuman telah dihapus.")
        }
    }

    fun markAnnouncementAsRead(id: Long) {
        viewModelScope.launch {
            repository.markAnnouncementRead(id)
        }
    }
}
