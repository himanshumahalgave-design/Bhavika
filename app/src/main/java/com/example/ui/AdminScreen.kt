package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun AdminScreen(
    viewModel: ClipViewModel,
    modifier: Modifier = Modifier
) {
    val darkBg = Color(0xFF07050A)
    val neonColor = Color(0xFF00FFCC)

    val stats = listOf(
        AdminStatSpec("Total Video Conversions", "1,842 clips", Icons.Default.AutoAwesome, neonColor),
        AdminStatSpec("Registered Users", "312 creators", Icons.Default.People, Color(0xFF00E5FF)),
        AdminStatSpec("Active Server Threads", "4 running", Icons.Default.Dns, Color(0xFFFF9100)),
        AdminStatSpec("API Key Verification", "Active (REST API)", Icons.Default.Key, Color(0xFFFFD54F))
    )

    val emailTemplates = listOf(
        EmailTemplateSpec(
            subject = "Your Viral Clips are Ready! 🚀",
            body = "Hey Creator, your video has been successfully analyzed by ClipAI! We found 3 hyper-viral moments with subtitles and hashtags waiting for you. Open your dashboard to view them."
        ),
        EmailTemplateSpec(
            subject = "Subscription upgraded - Pro Tier",
            body = "Thank you for upgrading! Your account has been credited with 150 processing minutes. Go make some hits!"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ADMIN CONSOLE", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = Color.White) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "REAL-TIME SERVICE TELEMETRY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
            }

            // Stats items
            items(stats) { stat ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(stat.color.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .border(1.dp, stat.color, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(stat.icon, contentDescription = null, tint = stat.color, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(stat.label, fontSize = 12.sp, color = Color.Gray)
                            Text(stat.value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "EMAIL NOTIFICATION SYSTEM",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Gray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            items(emailTemplates) { template ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.01f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.03f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = neonColor, modifier = Modifier.size(16.dp))
                            Text(template.subject, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        }
                        Text(
                            template.body,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

private data class AdminStatSpec(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

private data class EmailTemplateSpec(
    val subject: String,
    val body: String
)
