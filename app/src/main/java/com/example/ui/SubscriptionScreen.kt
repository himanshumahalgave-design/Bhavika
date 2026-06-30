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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ClipViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    viewModel: ClipViewModel,
    modifier: Modifier = Modifier
) {
    val darkBg = Color(0xFF07050A)
    val neonColor = Color(0xFF00FFCC)

    var selectedTier by remember { mutableStateOf<String?>(null) }
    var isCheckingOut by remember { mutableStateOf(false) }
    var paymentSuccess by remember { mutableStateOf(false) }

    val tiers = listOf(
        SubscriptionTierSpec(
            id = "creator_pro",
            title = "Creator Pro",
            price = "$29",
            minutes = "150 mins",
            accentColor = Color(0xFF00E5FF),
            features = listOf(
                "150 minutes of AI video processing",
                "Advanced subtitles (Hormozi / Beast style)",
                "Full multi-language translations",
                "Priority cloud rendering queue",
                "Download up to 4K clips directly"
            )
        ),
        SubscriptionTierSpec(
            id = "studio_max",
            title = "Studio Max",
            price = "$99",
            minutes = "500 mins",
            accentColor = Color(0xFFFFD54F),
            features = listOf(
                "500 minutes of AI video processing",
                "All features in Creator Pro included",
                "Multi-language dynamic translation cloning",
                "Custom visual branding & subtitle styling",
                "Direct API access & custom bulk upload"
            )
        )
    )

    LaunchedEffect(isCheckingOut) {
        if (isCheckingOut) {
            delay(1500) // Simulate payment verification
            paymentSuccess = true
            delay(1500)
            isCheckingOut = false
            paymentSuccess = false
            selectedTier?.let { viewModel.upgradeSubscription(it) }
            selectedTier = null
            viewModel.currentScreen = "dashboard"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PRICING PLANS", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = Color.White) },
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
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Text("UNLEASH VIRAL CLIPPING LIMITS", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = neonColor)
                    Text("Upgrade your package to unlock 4K clips, extra processing, and translations.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                }
            }

            items(tiers) { tier ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f)),
                    border = BorderStroke(1.dp, tier.accentColor.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(tier.title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text(tier.minutes, fontSize = 12.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tier.price, fontSize = 28.sp, fontWeight = FontWeight.Black, color = tier.accentColor)
                                Text("/month", fontSize = 10.sp, color = Color.Gray)
                            }
                        }

                        Divider(color = Color.White.copy(alpha = 0.05f))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tier.features.forEach { feature ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = tier.accentColor, modifier = Modifier.size(16.dp))
                                    Text(feature, fontSize = 12.sp, color = Color.LightGray)
                                }
                            }
                        }

                        Button(
                            onClick = { selectedTier = tier.id },
                            colors = ButtonDefaults.buttonColors(containerColor = tier.accentColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("purchase_${tier.id}")
                        ) {
                            Text("GET ${tier.title.uppercase()}", color = Color(0xFF07050A), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    // Stripe checkout simulation modal
    if (selectedTier != null) {
        val tierSpec = tiers.find { it.id == selectedTier }
        tierSpec?.let { spec ->
            AlertDialog(
                onDismissRequest = { if (!isCheckingOut) selectedTier = null },
                confirmButton = {},
                dismissButton = {},
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = spec.accentColor)
                            Text("STRIPE SECURE CHECKOUT", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                        }
                        IconButton(onClick = { selectedTier = null }, enabled = !isCheckingOut) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Selected: ${spec.title}", fontWeight = FontWeight.Bold, color = Color.White)
                            Text(spec.price, fontWeight = FontWeight.ExtraBold, color = spec.accentColor)
                        }

                        if (isCheckingOut) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (paymentSuccess) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = neonColor, modifier = Modifier.size(48.dp))
                                        Text("Payment Complete!", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(color = spec.accentColor)
                                        Text("Verifying Transaction...", color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            // Credit Card Text inputs
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = "•••• •••• •••• 4242",
                                    onValueChange = {},
                                    label = { Text("Card Number") },
                                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.Gray) },
                                    colors = textFieldColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = "12 / 29",
                                        onValueChange = {},
                                        label = { Text("Expires") },
                                        colors = textFieldColors(),
                                        shape = RoundedCornerShape(10.dp),
                                        readOnly = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = "•••",
                                        onValueChange = {},
                                        label = { Text("CVC") },
                                        colors = textFieldColors(),
                                        shape = RoundedCornerShape(10.dp),
                                        readOnly = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Button(
                                    onClick = { isCheckingOut = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = neonColor),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("stripe_confirm_pay")
                                ) {
                                    Text("PAY ${spec.price} SECURELY", color = Color(0xFF07050A), fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = Color(0xFF13101E)
            )
        }
    }
}

private data class SubscriptionTierSpec(
    val id: String,
    val title: String,
    val price: String,
    val minutes: String,
    val accentColor: Color,
    val features: List<String>
)
