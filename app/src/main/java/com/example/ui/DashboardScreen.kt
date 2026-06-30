package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProcessedVideo
import com.example.data.ViralClip
import com.example.viewmodel.ClipViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ClipViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userAccount.collectAsState()
    val videos by viewModel.processedVideos.collectAsState()
    val allClipsList by viewModel.allClips.collectAsState()

    var expandedVideoId by remember { mutableStateOf<String?>(null) }

    val darkBg = Color(0xFF07050A)
    val neonColor = Color(0xFF00FFCC)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = neonColor)
                        Text("CLIPAI STUDIO", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.currentScreen = "admin" }) {
                        Icon(Icons.Default.Settings, contentDescription = "Admin", tint = Color.LightGray)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.LightGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = darkBg)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.currentScreen = "upload" },
                containerColor = neonColor,
                contentColor = Color(0xFF07050A),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("NEW VIDEO", fontWeight = FontWeight.ExtraBold) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("upload_fab")
            )
        },
        containerColor = darkBg,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile & Credits Banner Card
            item {
                user?.let {
                    ProfileBannerCard(
                        name = it.name,
                        email = it.email,
                        tier = it.subscriptionTier,
                        credits = it.creditsRemaining,
                        onUpgradeClick = { viewModel.currentScreen = "subscription" }
                    )
                }
            }

            // Background Processing Progress Card
            if (viewModel.isProcessing) {
                item {
                    ProcessingProgressCard(
                        progress = viewModel.processingProgress,
                        statusText = viewModel.processingStatusText
                    )
                }
            }

            // Videos and Clips List Section
            item {
                Text(
                    text = "YOUR CREATIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
            }

            if (videos.isEmpty()) {
                item {
                    EmptyCreationsState(onUploadClick = { viewModel.currentScreen = "upload" })
                }
            } else {
                items(videos) { video ->
                    val videoClips = allClipsList.filter { it.videoId == video.id }
                    val isExpanded = expandedVideoId == video.id

                    VideoItemCard(
                        video = video,
                        clipsCount = videoClips.size,
                        isExpanded = isExpanded,
                        onCardClick = {
                            expandedVideoId = if (isExpanded) null else video.id
                        },
                        onDeleteClick = {
                            viewModel.deleteVideo(video.id)
                        }
                    )

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, top = 4.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (videoClips.isEmpty() && video.status == "COMPLETED") {
                                Text(
                                    text = "No viral moments detected.",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                videoClips.forEach { clip ->
                                    ClipRowItem(
                                        clip = clip,
                                        onClipSelect = {
                                            viewModel.selectedVideoId = video.id
                                            viewModel.selectedClipId = clip.id
                                            viewModel.subtitleStyleState = clip.subtitleStyle
                                            viewModel.selectedLanguage = clip.language
                                            viewModel.currentScreen = "editor"
                                        },
                                        onDeleteClip = {
                                            viewModel.deleteClip(clip.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun ProfileBannerCard(
    name: String,
    email: String,
    tier: String,
    credits: Int,
    onUpgradeClick: () -> Unit
) {
    val tierLabel = when (tier) {
        "creator_pro" -> "CREATOR PRO"
        "studio_max" -> "STUDIO MAX"
        else -> "FREE TIER"
    }
    val tierColor = when (tier) {
        "creator_pro" -> Color(0xFF00E5FF)
        "studio_max" -> Color(0xFFD4AF37) // Gold
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Box(
                        modifier = Modifier
                            .background(tierColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, tierColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = tierLabel, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = tierColor)
                    }
                }
                Text(text = email, fontSize = 12.sp, color = Color.Gray)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFF00FFCC), modifier = Modifier.size(14.dp))
                    Text(
                        text = "$credits processing credits left",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00FFCC)
                    )
                }
            }

            if (tier == "free") {
                Button(
                    onClick = onUpgradeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("upgrade_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Upgrade, contentDescription = null, tint = Color(0xFF07050A), modifier = Modifier.size(16.dp))
                        Text("UPGRADE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF07050A))
                    }
                }
            }
        }
    }
}

@Composable
fun ProcessingProgressCard(
    progress: Float,
    statusText: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF00FFCC).copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Color(0xFF00FFCC).copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        color = Color(0xFF00FFCC),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("ACTIVE ANALYSIS QUEUE", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00FFCC))
                }
                Text("${(progress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FFCC))
            }

            Text(text = statusText, fontSize = 13.sp, color = Color.White)

            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFF00FFCC),
                trackColor = Color(0xFF00FFCC).copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
fun VideoItemCard(
    video: ProcessedVideo,
    clipsCount: Int,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val statusColor = when (video.status) {
        "COMPLETED" -> Color(0xFF00FFCC)
        "FAILED" -> Color(0xFFFF5252)
        else -> Color(0xFFFFB300)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("video_item_${video.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f)),
        border = BorderStroke(
            width = 1.dp,
            color = if (isExpanded) Color(0xFF00FFCC).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Source icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.04f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (video.videoType == "YOUTUBE") Icons.Default.SmartDisplay else Icons.Default.VideoFile,
                    contentDescription = null,
                    tint = if (video.videoType == "YOUTUBE") Color(0xFFFF0000) else Color(0xFF00E5FF),
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = video.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${video.durationSeconds / 60}m ${video.durationSeconds % 60}s",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Box(modifier = Modifier.size(3.dp).background(Color.Gray, CircleShape))
                    Text(
                        text = video.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                    if (video.status == "COMPLETED") {
                        Box(modifier = Modifier.size(3.dp).background(Color.Gray, CircleShape))
                        Text(
                            text = "$clipsCount clips",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00FFCC)
                        )
                    }
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Gray)
            }
        }
    }
}

@Composable
fun ClipRowItem(
    clip: ViralClip,
    onClipSelect: () -> Unit,
    onDeleteClip: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClipSelect() }
            .testTag("clip_item_${clip.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Virality score badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF00FFCC).copy(alpha = 0.1f), CircleShape)
                    .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${clip.viralityScore}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00FFCC))
                    Text(text = "SCORE", fontSize = 6.sp, fontWeight = FontWeight.Medium, color = Color(0xFF00FFCC))
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = clip.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${clip.startTimeSeconds}s - ${clip.endTimeSeconds}s (${clip.endTimeSeconds - clip.startTimeSeconds}s)",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDeleteClip) {
                    Icon(Icons.Default.Close, contentDescription = "Delete Clip", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun EmptyCreationsState(onUploadClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.01f)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SmartDisplay,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = "No processed videos yet.",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Upload an MP4 file or paste a YouTube podcast URL to generate ultra-viral short clips in seconds!",
                color = Color.Gray,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 18.sp
            )
            Button(
                onClick = onUploadClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FFCC)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("GET STARTED", color = Color(0xFF07050A), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
