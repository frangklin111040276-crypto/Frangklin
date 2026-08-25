package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AddMemberBottomSheet
import com.example.ui.components.AnnouncementDetailDialog
import com.example.ui.components.BroadcastAnnouncementBottomSheet
import com.example.ui.components.DigitalIdCardDialog
import com.example.ui.components.DocumentPreviewDialog
import com.example.ui.components.EditMemberDialog
import com.example.ui.components.LivePulseDot
import com.example.ui.components.MemberProfileDialog
import com.example.ui.components.UploadDocumentBottomSheet
import com.example.ui.screens.AdminManageScreen
import com.example.ui.screens.DataRepositoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemberDirectoryScreen
import com.example.ui.screens.NotificationCenterScreen
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ScreenTab
import com.example.util.NotificationHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(this)

        setContent {
            MyApplicationTheme {
                MainApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val unreadNotifs by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog & Sheet States
    val showAddMemberSheet by viewModel.showAddMemberSheet.collectAsStateWithLifecycle()
    val showUploadDocSheet by viewModel.showUploadDocumentSheet.collectAsStateWithLifecycle()
    val showBroadcastSheet by viewModel.showBroadcastSheet.collectAsStateWithLifecycle()

    val selectedMemberForCard by viewModel.selectedMemberForCard.collectAsStateWithLifecycle()
    val selectedMemberForProfile by viewModel.selectedMemberForProfile.collectAsStateWithLifecycle()
    val selectedMemberForEdit by viewModel.selectedMemberForEdit.collectAsStateWithLifecycle()
    val selectedDocForPreview by viewModel.selectedDocumentForPreview.collectAsStateWithLifecycle()
    val selectedAnnouncement by viewModel.selectedAnnouncementForDetail.collectAsStateWithLifecycle()
    val downloadProgressMap by viewModel.downloadProgress.collectAsStateWithLifecycle()

    // Request Notification permission for Android 13+ (Tiramisu)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.showSnackbar("Izin Notifikasi Push Berhasil Diberikan!")
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Handle Snackbar messages
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.gpdi_logo),
                            contentDescription = "GPdI Logo",
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GPdI CILEDUG",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LivePulseDot(color = EmeraldTeal)
                    }
                },
                navigationIcon = {
                    Surface(
                        onClick = { viewModel.toggleAdminMode() },
                        color = if (isAdminMode) Color(0xFF0F2942) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isAdminMode) Color(0xFF38BDF8).copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .testTag("btn_top_toggle_admin")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isAdminMode) Icons.Default.AdminPanelSettings else Icons.Default.Security,
                                contentDescription = "Mode",
                                tint = if (isAdminMode) Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAdminMode) "ADMIN" else "MEMBER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAdminMode) Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.setTab(ScreenTab.NOTIFICATIONS) },
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("top_notif_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifs > 0) {
                                    Badge(
                                        containerColor = Color(0xFFEF4444),
                                        contentColor = Color.White
                                    ) {
                                        Text("$unreadNotifs")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifikasi",
                                tint = if (currentTab == ScreenTab.NOTIFICATIONS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavigationBar(
                currentTab = currentTab,
                unreadNotifs = unreadNotifs,
                onTabSelected = { viewModel.setTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { tab ->
                when (tab) {
                    ScreenTab.HOME -> HomeScreen(viewModel = viewModel)
                    ScreenTab.MEMBERS -> MemberDirectoryScreen(viewModel = viewModel)
                    ScreenTab.DOCUMENTS -> DataRepositoryScreen(viewModel = viewModel)
                    ScreenTab.NOTIFICATIONS -> NotificationCenterScreen(viewModel = viewModel)
                    ScreenTab.ADMIN -> AdminManageScreen(viewModel = viewModel)
                }
            }
        }
    }

    // Modal Bottom Sheets
    if (showAddMemberSheet) {
        AddMemberBottomSheet(
            onDismiss = { viewModel.showAddMemberSheet.value = false },
            onSubmit = { name, email, phone, role, dept, notes ->
                viewModel.registerNewMember(name, email, phone, role, dept, notes) {
                    // callback handled in VM
                }
            }
        )
    }

    if (showUploadDocSheet) {
        UploadDocumentBottomSheet(
            isAdminMode = isAdminMode,
            onDismiss = { viewModel.showUploadDocumentSheet.value = false },
            onSubmit = { title, desc, cat, type, sizeKb, uploader, isAdmin ->
                viewModel.uploadNewDocument(title, desc, cat, type, sizeKb, uploader, isAdmin) {
                    // callback
                }
            }
        )
    }

    if (showBroadcastSheet) {
        BroadcastAnnouncementBottomSheet(
            onDismiss = { viewModel.showBroadcastSheet.value = false },
            onSubmit = { title, content, cat, isUrgent, author ->
                viewModel.publishBroadcast(title, content, cat, isUrgent, author) {
                    // callback
                }
            }
        )
    }

    // Dialogs
    selectedMemberForProfile?.let { member ->
        MemberProfileDialog(
            member = member,
            isAdminMode = isAdminMode,
            onDismiss = { viewModel.selectedMemberForProfile.value = null },
            onViewCard = {
                viewModel.selectedMemberForProfile.value = null
                viewModel.selectedMemberForCard.value = member
            },
            onEdit = {
                viewModel.selectedMemberForProfile.value = null
                viewModel.selectedMemberForEdit.value = member
            },
            onStatusChange = { newStatus ->
                viewModel.updateMemberStatus(member, newStatus)
            },
            onDelete = {
                viewModel.deleteMemberItem(member)
                viewModel.selectedMemberForProfile.value = null
            }
        )
    }

    selectedMemberForEdit?.let { member ->
        EditMemberDialog(
            member = member,
            onDismiss = { viewModel.selectedMemberForEdit.value = null },
            onSave = { name, email, phone, role, dept, status, notes ->
                viewModel.updateMemberDetails(
                    id = member.id,
                    name = name,
                    email = email,
                    phone = phone,
                    role = role,
                    department = dept,
                    status = status,
                    notes = notes
                )
            }
        )
    }

    selectedMemberForCard?.let { member ->
        DigitalIdCardDialog(
            member = member,
            onDismiss = { viewModel.selectedMemberForCard.value = null }
        )
    }

    selectedDocForPreview?.let { doc ->
        DocumentPreviewDialog(
            document = doc,
            downloadProgress = downloadProgressMap[doc.id],
            onDownload = { viewModel.downloadDocumentFile(doc) },
            onDismiss = { viewModel.selectedDocumentForPreview.value = null }
        )
    }

    selectedAnnouncement?.let { announcement ->
        AnnouncementDetailDialog(
            announcement = announcement,
            onDismiss = { viewModel.selectedAnnouncementForDetail.value = null }
        )
    }
}

data class NavItem(
    val tab: ScreenTab,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun AppBottomNavigationBar(
    currentTab: ScreenTab,
    unreadNotifs: Int,
    onTabSelected: (ScreenTab) -> Unit
) {
    val navItems = listOf(
        NavItem(ScreenTab.HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
        NavItem(ScreenTab.MEMBERS, "Anggota", Icons.Filled.People, Icons.Outlined.People),
        NavItem(ScreenTab.DOCUMENTS, "Berkas", Icons.Filled.FolderShared, Icons.Outlined.FolderShared),
        NavItem(ScreenTab.NOTIFICATIONS, "Notifikasi", Icons.Filled.Notifications, Icons.Outlined.Notifications, unreadNotifs),
        NavItem(ScreenTab.ADMIN, "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        navItems.forEach { item ->
            val isSelected = currentTab == item.tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.tab) },
                icon = {
                    if (item.badgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = Color(0xFFDC2626),
                                    contentColor = Color.White
                                ) {
                                    Text("${item.badgeCount}")
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title
                        )
                    }
                },
                label = {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
            )
        }
    }
}
