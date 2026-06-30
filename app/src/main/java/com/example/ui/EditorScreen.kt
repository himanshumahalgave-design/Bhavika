package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ViralClip
import com.example.network.GeminiWordSubtitle
import com.example.network.RetrofitClient
import com.example.viewmodel.ClipViewModel
import com.squareup.moshi.Types
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: ClipViewModel,
    modifier: Modifier = Modifier
) {
    val clips by viewModel.allClips.collectAsState()
    val clip = clips.find { it.id == viewModel.selectedClipId }

    val darkBg = Color(0xFF07050A)
    val neonColor = Color(0xFF00FFCC)

    var showMetadataDrawer by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }

    // Subtitle word list cache
    val subtitlesList = remember(clip?.subtitlesJson) {
        if (clip != null) {
            try {
                val adapter = RetrofitClient.jsonParser.adapter<List<GeminiWordSubtitle>>(
                    Types.newParameterizedType(List::class.java, GeminiWordSubtitle::class.java)
                )
                adapter.fromJson(clip.subtitlesJson) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    // Playback loop controller coroutine
    val startMs = (clip?.startTimeSeconds ?: 0) * 1000L
    val endMs = (clip?.endTimeSeconds ?: 20) * 1000L

    LaunchedEffect(viewModel.isPlaying, clip?.id) {
        if (viewModel.isPlaying) {
            if (viewModel.activePlaybackTimeMs < startMs || viewModel.activePlaybackTimeMs >= endMs) {
                viewModel.activePlaybackTimeMs = startMs
            }
            while (viewModel.isPlaying) {
                delay(33L) // ~30 fps tick
                viewModel.activePlaybackTimeMs += 33L
                if (viewModel.activePlaybackTimeMs >= endMs) {
                    viewModel.activePlaybackTimeMs = startMs // Loop
                }
            }
        }
    }

    // Export simulation handler
    LaunchedEffect(isExporting) {
        if (isExporting) {
            exportProgress = 0f
            while (exportProgress < 1.0f) {
                delay(150L)
                exportProgress += 0.05f
            }
            delay(1000)
            isExporting = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI CLIP EDITOR", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.isPlaying = false
                        viewModel.currentScreen = "dashboard"
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { showMetadataDrawer = !showMetadataDrawer }) {
                        Icon(
                            imageVector = if (showMetadataDrawer) Icons.Default.Info else Icons.Default.Analytics,
                            contentDescription = "Analysis Info",
                            tint = if (showMetadataDrawer) neonColor else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = darkBg)
            )
        },
        containerColor = darkBg,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (clip == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Clip not found", color = Color.Gray)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Main visual editor layout splitting the 9:16 frame and controls
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column: The Aspect-Ratio-Locked 9:16 Player Viewport
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.Black)
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Mock916PlayerViewport(
                            clip = clip,
                            currentTimeMs = viewModel.activePlaybackTimeMs,
                            subtitles = subtitlesList,
                            style = viewModel.subtitleStyleState,
                            isPlaying = viewModel.isPlaying
                        )
                    }

                    // Right Column: Settings & Customizers Panel (Optimized for larger landscape screens too)
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Virality score badge
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(neonColor.copy(alpha = 0.15f), CircleShape)
                                        .border(1.dp, neonColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = neonColor, modifier = Modifier.size(18.dp))
                                }
                                Column {
                                    Text("VIRALITY SCORE: ${clip.viralityScore}%", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    Text("High audience retention potential", color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }

                        // Subtitle style tabs selector
                        Text("SUBTITLE FORMATS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Gray, letterSpacing = 0.5.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val styles = listOf("HORMOZI", "MRBEAST", "MINIMAL")
                            styles.forEach { styleKey ->
                                val isSelected = viewModel.subtitleStyleState == styleKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isSelected) Color.White.copy(alpha = 0.06f) else Color.Transparent)
                                        .clickable { viewModel.subtitleStyleState = styleKey }
                                        .testTag("style_tab_$styleKey"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = styleKey,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) neonColor else Color.Gray
                                    )
                                }
                            }
                        }

                        // Localization / Translation Selector
                        Text("TRANSLATE AUDIO & CAPTIONS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Gray, letterSpacing = 0.5.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val languages = listOf("English", "Spanish", "French", "Hindi")
                            languages.forEach { lang ->
                                val isSelected = viewModel.selectedLanguage == lang
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) neonColor.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.02f))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) neonColor else Color.White.copy(alpha = 0.05f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.translateClipSubtitles(clip.id, lang) }
                                        .testTag("lang_tab_$lang"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) neonColor else Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Trigger export
                        Button(
                            onClick = { isExporting = true },
                            colors = ButtonDefaults.buttonColors(containerColor = neonColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("export_clip")
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF07050A))
                                Text("EXPORT VIRAL SHORT", color = Color(0xFF07050A), fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // Bottom Timeline Audio Seek panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.01f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.isPlaying = !viewModel.isPlaying },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = neonColor.copy(alpha = 0.1f)),
                            modifier = Modifier.testTag("play_pause_editor")
                        ) {
                            Icon(
                                imageVector = if (viewModel.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = neonColor
                            )
                        }

                        val durationMs = endMs - startMs
                        val progressMs = viewModel.activePlaybackTimeMs - startMs
                        val progressRatio = (progressMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { progressRatio },
                                color = neonColor,
                                trackColor = Color.White.copy(alpha = 0.05f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format("%02d:%02d", (progressMs / 1000) / 60, (progressMs / 1000) % 60),
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                                Text(
                                    text = String.format("%02d:%02d", (durationMs / 1000) / 60, (durationMs / 1000) % 60),
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Virality report dialog sheet overlay
    if (showMetadataDrawer && clip != null) {
        AlertDialog(
            onDismissRequest = { showMetadataDrawer = false },
            confirmButton = {
                Button(onClick = { showMetadataDrawer = false }, colors = ButtonDefaults.buttonColors(containerColor = neonColor)) {
                    Text("DONE", color = Color(0xFF07050A), fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = neonColor)
                    Text("AI ANALYSIS INSIGHTS", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Suggested Title", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(clip.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Viral Description Hook", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(clip.description, fontSize = 13.sp, color = Color.LightGray, lineHeight = 18.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Suggested Social Tags", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(clip.hashtags, fontSize = 12.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Why this goes viral (Gemini Engine)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(clip.viralityReason, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
                    }
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color(0xFF13101E)
        )
    }

    // Exporting overlay modal
    if (isExporting) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = neonColor, modifier = Modifier.size(24.dp))
                    Text("BURNING IN SUBTITLES...", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Applying ${viewModel.subtitleStyleState} styling, embedding audio tracks, and exporting vertical 9:16 video layers...",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        lineHeight = 16.sp
                    )
                    LinearProgressIndicator(
                        progress = { exportProgress },
                        color = neonColor,
                        trackColor = Color.White.copy(alpha = 0.05f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Text(
                        "${(exportProgress * 100).toInt()}% Rendered",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = neonColor,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color(0xFF13101E)
        )
    }
}

@Composable
fun Mock916PlayerViewport(
    clip: ViralClip,
    currentTimeMs: Long,
    subtitles: List<GeminiWordSubtitle>,
    style: String,
    isPlaying: Boolean
) {
    // Pulse animation factor based on whether audio is playing to simulate speaking waves
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isPlaying) 1.25f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveform"
    )

    // Find the active word at current playback time
    val activeSubWord = subtitles.find { currentTimeMs >= it.startMs && currentTimeMs <= it.endMs }?.word ?: ""

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2C1E4E), // Cyber violet depth
                        Color(0xFF0F0B1E)  // Dark shadow
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Speaker Avatar & Expanding Audio Visual Waves
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight()
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                // Outer Ring 1
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF00FFCC).copy(alpha = 0.05f * pulseScale),
                        radius = 80.dp.toPx() * pulseScale,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                // Outer Ring 2
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF00E5FF).copy(alpha = 0.1f * pulseScale),
                        radius = 60.dp.toPx() * (pulseScale * 0.9f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                // Avatar Center block
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .background(Color(0xFF07050A), CircleShape)
                        .border(2.dp, Color(0xFF00FFCC), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color(0xFF00FFCC),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "SPEAKING AUDIO TRACK",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00FFCC).copy(alpha = 0.7f),
                letterSpacing = 2.sp
            )
            Text(
                text = "Synced clip segment: ${clip.startTimeSeconds}s - ${clip.endTimeSeconds}s",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // synched subtitle block overlays on top of visual canvas
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (activeSubWord.isNotEmpty()) {
                val cleanWord = activeSubWord.uppercase()

                when (style) {
                    "HORMOZI" -> {
                        // Impact style, neon background block, scale bounce pop
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFEA00))
                                .border(2.dp, Color.Black, RoundedCornerShape(8.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cleanWord,
                                color = Color.Black,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    "MRBEAST" -> {
                        // Giant red slanted impact text
                        Text(
                            text = "$cleanWord!!",
                            color = Color(0xFFFF1744),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier.rotate(-6f),
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {
                        // MINIMAL style: Modern subtle elegant bar
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = activeSubWord,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
