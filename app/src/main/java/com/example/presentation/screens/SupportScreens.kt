@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.presentation.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.LuxeButton
import com.example.components.LuxeTextField
import com.example.models.FAQItem
import com.example.presentation.LuxeViewModel
import com.example.ui.theme.*

// ==========================================
// 1. CONTACT PRIVATE STYLISTS
// ==========================================

@Composable
fun ContactScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var inquirySent by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ATELIER PRIVATE STYLISTS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("contact_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("contact_scaffold")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(LuxeGold.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.SupportAgent, contentDescription = null, tint = LuxeGold, modifier = Modifier.size(36.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))

            if (!inquirySent) {
                Text(
                    text = "COMMISSION A CONSULTATION",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Establish direct contact with our private style consultants in Milan, Paris, or Geneva. Bespoke requests are answered within one business hour.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(36.dp))
                
                LuxeTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = "SUBJECT OF ENQUIRY",
                    placeholder = "E.g. Ring sizing custom certification, fabric request...",
                    testTag = "contact_subject_input"
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("ENQUIRY DETAILS", style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp)) },
                    placeholder = { Text("Describe your custom specifications...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxeGold,
                        unfocusedBorderColor = LuxeLightGray,
                        cursorColor = LuxeGold
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("contact_message_input")
                )
                
                Spacer(modifier = Modifier.height(36.dp))
                
                LuxeButton(
                    text = "Dispatch Enquiry",
                    onClick = {
                        if (subject.isNotBlank() && message.isNotBlank()) {
                            inquirySent = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "contact_submit_button"
                )
            } else {
                Text(
                    text = "ENQUIRY TRANSACTED",
                    style = MaterialTheme.typography.titleMedium.copy(color = LuxeGold, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Your custom request has been routed to our Lead Stylist. Your reference secure ID is AURA-STY-7719. We will respond via your secure inbox shortly.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(36.dp))
                LuxeButton(
                    text = "Send Another Enquiry",
                    onClick = {
                        subject = ""
                        message = ""
                        inquirySent = false
                    },
                    isPrimary = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ==========================================
// 2. CONCIERGE FAQS EXPANDABLE LIST
// ==========================================

@Composable
fun FAQScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val faqItems = remember {
        com.example.repository.LuxeRepository.faqs.map { FAQItem(it.question, it.answer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CONCIERGE FAQs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("faq_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("faq_scaffold")
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("faq_list"),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(faqItems) { item ->
                var expanded by remember { mutableStateOf(false) }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (expanded) LuxeGold else LuxeLightGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.question,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = LuxeGold
                            )
                        }
                        
                        AnimatedVisibility(
                            visible = expanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = item.answer,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray, lineHeight = 20.sp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. ABOUT BRAND STORY
// ==========================================

@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("THE STORY OF AURA", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("about_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("about_scaffold")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "✨", fontSize = 48.sp, color = LuxeGold)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ESTABLISHED IN SECRECY",
                style = MaterialTheme.typography.labelSmall.copy(color = LuxeGold, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "A U R A",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraLight, letterSpacing = 8.sp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "AURA was conceived in 2026 not as an e-commerce catalog, but as a sovereign gatehouse for global connoisseurs. We operate on a unique peer-to-peer atelier network, connecting master craftsman directly with distinguished patrons worldwide.",
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp, textAlign = TextAlign.Center),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Paris, Switzerland, Milan milestones
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AboutSectionRow(
                    city = "PARIS ATELIERS",
                    story = "Our high couture textiles and evening draperies are designed and hand-stitched on Rue Saint-Honoré from pure heavy mulberry silk."
                )
                AboutSectionRow(
                    city = "GENEVA WATCHMAKERS",
                    story = "Our fine horology and calendars are hand-assembled inside certified high-precision Swiss micro-mechanic private laboratories."
                )
                AboutSectionRow(
                    city = "MILAN LEATHERCRAFT",
                    story = "All bags and carryalls are hand-stitched from flawless full-grain calf leathers vegetable-tanned with select biological oak bark extracts."
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun AboutSectionRow(city: String, story: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LuxeBlack),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = city,
                style = MaterialTheme.typography.labelSmall.copy(color = LuxeGold, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = story,
                style = MaterialTheme.typography.bodyMedium.copy(color = LuxeLightGray.copy(alpha = 0.8f), lineHeight = 20.sp)
            )
        }
    }
}

// ==========================================
// 4. PRIVACY SHIELD POLICY
// ==========================================

@Composable
fun PrivacyPolicyScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PRIVACY SHIELD INSTRUCTIONS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("privacy_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("privacy_scaffold")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "AURA PRIVACY PRINCIPLES",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Last updated: June 30, 2026",
                style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Aura treats all customer interaction histories and cargo shipment logs as highly classified sovereign files. We enforce several rigid security policies to protect our elite patrons.",
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "1. ZERO DATA COMPILED FOR ADVERTISING\nWe do not, under any pretext, sell, index, or route personal profiles, transaction weights, or sizes to advertisement networks or secondary telemetry providers.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "2. BIOMETRIC HARDWARE BOUNDS\nAll fingerprint hashes, biometric access files, or password codes remain local inside your physical device's Secure Enclave hardware, utilizing Android Keystore encryptions. No biometric assets are exported to our servers.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "3. CLASSIFIED LOGISTICS CHANNELS\nShipment routes and courier locations are purged from active tracking databases exactly 48 hours after delivery verification is logged.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )
        }
    }
}

// ==========================================
// 5. TERMS OF PRIVATE ALLOCATION
// ==========================================

@Composable
fun TermsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TERMS OF PRIVATE ALLOCATION", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("terms_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("terms_scaffold")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "TERMS OF ALLOCATION AND ACQUISITION",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Last updated: June 30, 2026",
                style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Welcome to Aura. Access to our Private Salon is a privilege subject strictly to the terms detailed below. Retaining access requires unwavering compliance with our auction and allocation protocols.",
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "1. PERSONAL SPECIFICATIONS ONLY\nAll items purchased inside Aura must be for personal collections, size adjustments, or direct authenticated gifting. Arbitrage, re-listing on secondary commerce marketplaces, or scalp commercializing is strictly prohibited.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "2. TRANSACTION DEPOSIT VERIFICATION\nYour private bank card will be authenticated instantly upon dispatch. For high-value transactions exceeding $10,000, secondary multi-signature email confirm procedures are requested to verify legitimacy.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "3. LOGISTICS DISPATCH SIGNATURES\nDue to the extreme value of GIA certified diamonds, precious metals, and Swiss movements, all Aura deliveries require biometric identification matching and a physical signature by the registered patron at the courier destination.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
            )
        }
    }
}
