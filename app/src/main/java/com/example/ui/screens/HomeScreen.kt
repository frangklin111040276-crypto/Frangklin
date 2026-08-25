package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DocumentEntity
import com.example.ui.components.LivePulseDot
import com.example.ui.components.RealtimeStatusBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonUrgent
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ScreenTab
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val realtimeStatus by viewModel.realtimeStatus.collectAsStateWithLifecycle()
    val announcements by viewModel.allAnnouncements.collectAsStateWithLifecycle()
    val urgentAnnouncements by viewModel.urgentAnnouncements.collectAsStateWithLifecycle()
    val memberCount by viewModel.memberCount.collectAsStateWithLifecycle()
    val documentCount by viewModel.documentCount.collectAsStateWithLifecycle()
    val unreadNotifs by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val recentDocuments by viewModel.allDocuments.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Hero Banner Card with Illustration
            HeroBannerCard(
                realtimeStatus = realtimeStatus,
                isAdminMode = isAdminMode,
                onBroadcastClick = { viewModel.showBroadcastSheet.value = true },
                onTestPushClick = {
                    viewModel.sendInstantPushNotification(
                        title = "Pemberitahuan Real-Time Terkirim",
                        body = "Data terbaru telah diperbarui oleh Administrator dan disinkronkan ke semua pengguna aktif."
                    )
                }
            )
        }

        item {
            RealtimeStatusBar(
                isConnected = realtimeStatus.isConnected,
                latencyMs = realtimeStatus.latencyMs,
                lastSyncTime = realtimeStatus.lastSyncTime
            )
        }

        // Quick Stats Metric Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Anggota",
                    value = "$memberCount",
                    subValue = "Terdaftar",
                    icon = Icons.Default.PersonAdd,
                    color = PrimaryBlue,
                    modifier = Modifier.weight(1f).clickable { viewModel.setTab(ScreenTab.MEMBERS) }
                )
                MetricCard(
                    title = "Dokumen",
                    value = "$documentCount",
                    subValue = "Tersedia",
                    icon = Icons.Default.FolderShared,
                    color = EmeraldTeal,
                    modifier = Modifier.weight(1f).clickable { viewModel.setTab(ScreenTab.DOCUMENTS) }
                )
                MetricCard(
                    title = "Notifikasi",
                    value = "$unreadNotifs",
                    subValue = "Belum dibaca",
                    icon = Icons.Default.NotificationsActive,
                    color = AmberAccent,
                    modifier = Modifier.weight(1f).clickable { viewModel.setTab(ScreenTab.NOTIFICATIONS) }
                )
            }
        }

        // Quick Action Buttons
        item {
            QuickActionsBar(
                isAdminMode = isAdminMode,
                onRegisterMember = { viewModel.showAddMemberSheet.value = true },
                onUploadDoc = { viewModel.showUploadDocumentSheet.value = true },
                onBroadcast = { viewModel.showBroadcastSheet.value = true },
                onViewAllDocs = { viewModel.setTab(ScreenTab.DOCUMENTS) }
            )
        }

        // Urgent Announcements Section
        if (urgentAnnouncements.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Siaran Darurat & Prioritas",
                    subtitle = "Informasi penting langsung dari Admin",
                    icon = Icons.Default.Warning
                )
            }
            items(urgentAnnouncements) { item ->
                UrgentAnnouncementCard(
                    announcement = item,
                    onClick = {
                        viewModel.markAnnouncementAsRead(item.id)
                        viewModel.selectedAnnouncementForDetail.value = item
                    }
                )
            }
        }

        // Real-Time Feed Section
        item {
            SectionHeader(
                title = "Aliran Informasi Real-Time",
                subtitle = "Pembaruan langsung dan pengumuman terkini",
                icon = Icons.Default.Sensors,
                actionLabel = if (isAdminMode) "+ Buat Siaran" else null,
                onActionClick = { viewModel.showBroadcastSheet.value = true }
            )
        }

        items(announcements) { announcement ->
            AnnouncementFeedCard(
                announcement = announcement,
                onClick = {
                    viewModel.markAnnouncementAsRead(announcement.id)
                    viewModel.selectedAnnouncementForDetail.value = announcement
                }
            )
        }

        // Recent Documents Preview
        item {
            SectionHeader(
                title = "Berkas Terbaru Administrator",
                subtitle = "Data yang dapat langsung diunduh oleh pengguna",
                icon = Icons.Default.Description,
                actionLabel = "Lihat Semua",
                onActionClick = { viewModel.setTab(ScreenTab.DOCUMENTS) }
            )
        }

        items(recentDocuments.take(3)) { doc ->
            RecentDocumentItemCard(
                document = doc,
                downloadProgress = viewModel.downloadProgress.collectAsStateWithLifecycle().value[doc.id],
                onDownload = { viewModel.downloadDocumentFile(doc) },
                onPreview = { viewModel.selectedDocumentForPreview.value = doc }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HeroBannerCard(
    realtimeStatus: com.example.ui.viewmodel.RealtimeStatus,
    isAdminMode: Boolean,
    onBroadcastClick: () -> Unit,
    onTestPushClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.gpdi_hero),
                contentDescription = "GPdI Ciledug Hero Banner",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F172A).copy(alpha = 0.35f),
                                Color(0xFF0F172A).copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.gpdi_logo),
                            contentDescription = "Logo GPdI",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color(0xFFF59E0B), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "GPdI CILEDUG",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "Portal Jemaat & Warta Digital",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFFCD34D),
                                    fontSize = 9.sp
                                )
                            )
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LivePulseDot(color = EmeraldTeal)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${realtimeStatus.activeConnections} Online",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "Selamat Datang di GPdI Ciledug",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Informasi warta jemaat, jadwal pelayanan, dokumen resmi, & KTA digital terhubung real-time.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onTestPushClick,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(34.dp).testTag("quick_push_btn")
                        ) {
                            Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Uji Push Notifikasi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (isAdminMode) {
                            Button(
                                onClick = onBroadcastClick,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp).testTag("quick_broadcast_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Warta Baru", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subValue: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(color.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = color
                )
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun QuickActionsBar(
    isAdminMode: Boolean,
    onRegisterMember: () -> Unit,
    onUploadDoc: () -> Unit,
    onBroadcast: () -> Unit,
    onViewAllDocs: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Aksi Cepat",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    icon = Icons.Default.PersonAdd,
                    label = "Daftar Anggota",
                    onClick = onRegisterMember,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = Icons.Default.CloudUpload,
                    label = if (isAdminMode) "Upload Berkas" else "Upload Data",
                    onClick = onUploadDoc,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = Icons.Default.CloudDownload,
                    label = "Unduh Data",
                    onClick = onViewAllDocs,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun UrgentAnnouncementCard(
    announcement: AnnouncementEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1015)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFFEF4444).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFFEF4444), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DARURAT • ${announcement.category}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFF87171), fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = "Baru Saja",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFFCA5A5), fontSize = 10.sp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = announcement.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFFEE2E2))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = announcement.content,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFFECACA)),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AnnouncementFeedCard(
    announcement: AnnouncementEntity,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("HH:mm • dd MMM", Locale("id", "ID"))
    val timeStr = dateFormat.format(Date(announcement.timestamp))

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = announcement.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.RemoveRedEye, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${announcement.viewCount}",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = announcement.content,
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Oleh: ${announcement.author}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun RecentDocumentItemCard(
    document: DocumentEntity,
    downloadProgress: Float?,
    onDownload: () -> Unit,
    onPreview: () -> Unit
) {
    Card(
        onClick = onPreview,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            when (document.fileType) {
                                "PDF" -> Color(0xFF3B1219)
                                "XLSX" -> Color(0xFF064E3B)
                                else -> Color(0xFF0F2942)
                            },
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = document.fileType,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = when (document.fileType) {
                                "PDF" -> Color(0xFFF87171)
                                "XLSX" -> Color(0xFF34D399)
                                else -> Color(0xFF38BDF8)
                            }
                        )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = document.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${document.fileCategory} • ${document.fileSizeKb} KB",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    )
                }
            }

            Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (document.isDownloaded) EmeraldTeal.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (document.isDownloaded) EmeraldTeal else MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(
                    imageVector = if (document.isDownloaded) Icons.Default.FolderShared else Icons.Default.CloudDownload,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (document.isDownloaded) "Tersimpan" else "Unduh",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
