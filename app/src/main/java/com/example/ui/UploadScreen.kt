package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ClipViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    viewModel: ClipViewModel,
    modifier: Modifier = Modifier
) {
    var uploadMode by remember { mutableStateOf("YOUTUBE") } // "YOUTUBE" or "FILE"
    var title by remember { mutableStateOf("") }
    var sourceUrl by remember { mutableStateOf("https://www.youtube.com/watch?v=9v0XvV0Zg10") }
    var selectedFileName by remember { mutableStateOf("") }
    var fileDurationSec by remember { mutableStateOf(300) }
    var descriptionContext by remember { mutableStateOf("") }

    val darkBg = Color(0xFF07050A)
    val neonColor = Color(0xFF00FFCC)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ADD VIDEO SOURCE", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.currentScreen = "dashboard" }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = darkBg)
            )
        },
        containerColor = darkBg,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Segmented mode selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (uploadMode == "YOUTUBE") Color.White.copy(alpha = 0.05f) else Color.Transparent)
                        .clickable { uploadMode = "YOUTUBE" }
                        .testTag("youtube_mode_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SmartDisplay, contentDescription = null, tint = if (uploadMode == "YOUTUBE") Color(0xFFFF0000) else Color.Gray)
                        Text("YouTube URL", fontWeight = FontWeight.Bold, color = if (uploadMode == "YOUTUBE") Color.White else Color.Gray)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (uploadMode == "FILE") Color.White.copy(alpha = 0.05f) else Color.Transparent)
                        .clickable { uploadMode = "FILE" }
                        .testTag("file_mode_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, tint = if (uploadMode == "FILE") Color(0xFF00E5FF) else Color.Gray)
                        Text("Local MP4 File", fontWeight = FontWeight.Bold, color = if (uploadMode == "FILE") Color.White else Color.Gray)
                    }
                }
            }

            // Input Fields Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Video Title / Project Name") },
                        placeholder = { Text("e.g. My Podcast Interview #2") },
                        colors = textFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("video_title_input")
                    )

                    if (uploadMode == "YOUTUBE") {
                        OutlinedTextField(
                            value = sourceUrl,
                            onValueChange = { sourceUrl = it },
                            label = { Text("YouTube Video URL") },
                            placeholder = { Text("https://www.youtube.com/watch?v=...") },
                            colors = textFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("youtube_url_input")
                        )
                    } else {
                        // File Uploader design representation
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.02f))
                                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedFileName = "interview_finance_coaching_hq.mp4"
                                    fileDurationSec = 360
                                    if (title.isBlank()) title = "Finance Coaching Interview"
                                }
                                .testTag("file_upload_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (selectedFileName.isEmpty()) Icons.Default.CloudUpload else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (selectedFileName.isEmpty()) Color(0xFF00E5FF) else neonColor,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = if (selectedFileName.isEmpty()) "Click to select local MP4 video file" else selectedFileName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedFileName.isEmpty()) Color.Gray else Color.White
                                )
                                if (selectedFileName.isNotEmpty()) {
                                    Text("File size: 84.2 MB | Duration: 6m 0s", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = descriptionContext,
                        onValueChange = { descriptionContext = it },
                        label = { Text("Custom AI Analysis context (Optional)") },
                        placeholder = { Text("What is this video about? Help the AI find the exact segments you care about...") },
                        colors = textFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Warning prompt if API key is missing
            val isApiKeyMissing = com.example.BuildConfig.GEMINI_API_KEY.isEmpty() || com.example.BuildConfig.GEMINI_API_KEY.startsWith("MY_GEMINI")
            if (isApiKeyMissing) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFB300).copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(20.dp))
                        Text(
                            text = "Gemini API key is not configured in Secrets. The app will run in a super rich simulated mode automatically!",
                            color = Color(0xFFE5A100),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Submit Button
            Button(
                onClick = {
                    val finalUrl = if (uploadMode == "YOUTUBE") sourceUrl else "local_file://$selectedFileName"
                    viewModel.processVideo(title, finalUrl, uploadMode)
                },
                colors = ButtonDefaults.buttonColors(containerColor = neonColor),
                shape = RoundedCornerShape(14.dp),
                enabled = uploadMode == "YOUTUBE" || selectedFileName.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_video_process")
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF07050A))
                    Text("GENERATE VIRAL CLIPS", color = Color(0xFF07050A), fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }
        }
    }
}
