package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LivePulseDot
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdminManageScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val realtimeStatus by viewModel.realtimeStatus.collectAsStateWithLifecycle()
    val memberCount by viewModel.memberCount.collectAsStateWithLifecycle()
    val documentCount by viewModel.documentCount.collectAsStateWithLifecycle()
    val announcementCount by viewModel.allAnnouncements.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Admin Mode Switcher Banner
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isAdminMode) Color(0xFF0F2942) else MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (isAdminMode) Color(0xFF38BDF8) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    if (isAdminMode) Color(0xFF38BDF8) else MaterialTheme.colorScheme.primaryContainer,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = if (isAdminMode) Color(0xFF0B0F19) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = if (isAdminMode) "Mode Administrator Aktif" else "Mode Pengguna Biasa",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAdminMode) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = if (isAdminMode) "Akses penuh unggah berkas, broadcast, dan kelola anggota" else "Ganti ke mode admin untuk mengunggah berkas resmi",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isAdminMode) Color(0xFF7DD3FC) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Switch(
                        checked = isAdminMode,
                        onCheckedChange = { viewModel.toggleAdminMode() },
                        modifier = Modifier.testTag("switch_admin_mode")
                    )
                }
            }
        }

        // Live Telemetry Box
        item {
            SectionHeader(
                title = "Status Mesin Real-Time & Notifikasi",
                subtitle = "Pemantauan server siaran dan latensi jaringan",
                icon = Icons.Default.Speed
            )
        }

        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LivePulseDot(color = EmeraldTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Layanan Push & Live Data Aktif",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldTeal
                                )
                            )
                        }
                        Text(
                            text = "Latensi: ${realtimeStatus.latencyMs} ms",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            DetailRow(label = "Koneksi Anggota Aktif:", value = "${realtimeStatus.activeConnections} perangkat")
                            Spacer(modifier = Modifier.height(6.dp))
                            DetailRow(label = "Waktu Sinkronisasi Terakhir:", value = realtimeStatus.lastSyncTime)
                            Spacer(modifier = Modifier.height(6.dp))
                            DetailRow(label = "Kanal Push Notification:", value = "channel_realtime_updates (Tinggi)")
                            Spacer(modifier = Modifier.height(6.dp))
                            DetailRow(label = "Database Engine:", value = "Room SQLite + Reactive Flow")
                        }
                    }
                }
            }
        }

        // Admin Management Tools
        item {
            SectionHeader(
                title = "Alat Pengelola Administrator",
                subtitle = "Aksi cepat publikasi dan pengelolaan data",
                icon = Icons.Default.Security
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminToolCard(
                    title = "Siarkan Pengumuman Real-Time",
                    description = "Kirim pesan siaran instan dengan prioritas darurat ke seluruh pengguna.",
                    icon = Icons.Default.Campaign,
                    color = PrimaryBlue,
                    buttonLabel = "Buat Siaran Baru",
                    onClick = { viewModel.showBroadcastSheet.value = true }
                )

                AdminToolCard(
                    title = "Unggah Berkas Administrator",
                    description = "Muat dokumen PDF, laporan Excel, SK, atau formulir untuk diunduh anggota.",
                    icon = Icons.Default.CloudUpload,
                    color = EmeraldTeal,
                    buttonLabel = "Unggah Berkas Baru",
                    onClick = { viewModel.showUploadDocumentSheet.value = true }
                )

                AdminToolCard(
                    title = "Pendaftaran Anggota Langsung",
                    description = "Daftarkan pengurus atau anggota baru secara manual ke basis data.",
                    icon = Icons.Default.PersonAdd,
                    color = Color(0xFF7C3AED),
                    buttonLabel = "Daftarkan Anggota",
                    onClick = { viewModel.showAddMemberSheet.value = true }
                )
            }
        }

        // Summary Data Card
        item {
            SectionHeader(
                title = "Ringkasan Basis Data",
                subtitle = "Total entitas yang dikelola pada aplikasi",
                icon = Icons.Default.Storage
            )
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    DetailRow(label = "Total Anggota Terdaftar:", value = "$memberCount orang")
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailRow(label = "Total Dokumen Dimuat:", value = "$documentCount berkas")
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailRow(label = "Total Siaran Pengumuman:", value = "${announcementCount.size} siaran")
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun AdminToolCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    buttonLabel: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp),
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = color),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = buttonLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
