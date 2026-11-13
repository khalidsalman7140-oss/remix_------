package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ChatMessage
import com.example.data.CustomWebsite
import com.example.ui.theme.*
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.foundation.lazy.rememberLazyListState

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Observe StateFlows
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val websites by viewModel.websites.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()

    val isOwnerLoggedIn by viewModel.isOwnerLoggedIn.collectAsStateWithLifecycle()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val currentUserEmail by viewModel.currentUserEmail.collectAsStateWithLifecycle()
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val currentTier by viewModel.currentTier.collectAsStateWithLifecycle()

    val modelTemperature by viewModel.modelTemperature.collectAsStateWithLifecycle()
    val modelTopP by viewModel.modelTopP.collectAsStateWithLifecycle()
    val modelSystemInstruction by viewModel.modelSystemInstruction.collectAsStateWithLifecycle()

    val isAnalyzingOtherModels by viewModel.isAnalyzingOtherModels.collectAsStateWithLifecycle()
    val analysisProgress by viewModel.analysisProgress.collectAsStateWithLifecycle()
    val modelIngestedLogs by viewModel.modelIngestedLogs.collectAsStateWithLifecycle()

    val isBotTyping by viewModel.isBotTyping.collectAsStateWithLifecycle()

    // Navigation state
    var selectedTab by remember { mutableStateOf(0) } // 0: الرئيسية, 1: إنجازاتنا, 2: الأقسام, 3: الدردشة الذكية, 4: المالك
    val tabs = listOf(
        TabInfo("الرئيسية", Icons.Default.Home, 0),
        TabInfo("إنجازاتنا", Icons.Default.Star, 1),
        TabInfo("الخدمات والمهن", Icons.Default.Build, 2),
        TabInfo("الدردشة الذكية", Icons.Default.Send, 3),
        TabInfo("لوحة المالك", Icons.Default.Person, 4)
    )

    // Layout configuration
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = CardSlate,
                tonalElevation = 8.dp,
                modifier = Modifier.shadow(16.dp)
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.index,
                        onClick = { selectedTab = tab.index },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (selectedTab == tab.index) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (selectedTab == tab.index) LuxuryGold else TextGray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = LuxuryGold,
                            unselectedIconColor = TextGray,
                            selectedTextColor = LuxuryGold,
                            unselectedTextColor = TextGray,
                            indicatorColor = CardSlateElevated
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        // Gradient backdrop representing cosmic luxury theme
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CosmicBg, CardSlate)
                    )
                )
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    slideInHorizontally { width -> if (targetState > initialState) width else -width } + fadeIn() with
                            slideOutHorizontally { width -> if (targetState > initialState) -width else width } + fadeOut()
                }
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> DashboardTab(
                        viewModel = viewModel,
                        currentTier = currentTier,
                        currentUserEmail = currentUserEmail,
                        currentUserRole = currentUserRole,
                        isUserLoggedIn = isUserLoggedIn,
                        isOwnerLoggedIn = isOwnerLoggedIn,
                        onUpgrade = { tier -> viewModel.upgradeSubscription(tier) },
                        onNavigateToChat = { selectedTab = 3 }
                    )
                    1 -> AchievementsTab(
                        viewModel = viewModel,
                        websites = websites,
                        isOwner = isOwnerLoggedIn
                    )
                    2 -> DepartmentsTab(
                        viewModel = viewModel,
                        currentTier = currentTier
                    )
                    3 -> ChatTab(
                        viewModel = viewModel,
                        chatMessages = chatMessages,
                        isBotTyping = isBotTyping,
                        currentTier = currentTier
                    )
                    4 -> OwnerTab(
                        viewModel = viewModel,
                        isOwnerLoggedIn = isOwnerLoggedIn,
                        logs = logs,
                        websitesCount = websites.size,
                        modelTemperature = modelTemperature,
                        modelTopP = modelTopP,
                        modelSystemInstruction = modelSystemInstruction,
                        isAnalyzing = isAnalyzingOtherModels,
                        progress = analysisProgress,
                        ingestedLogs = modelIngestedLogs
                    )
                }
            }
        }
    }
}

data class TabInfo(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val index: Int)

// SECTION 1: DASHBOARD TAB
@Composable
fun DashboardTab(
    viewModel: MainViewModel,
    currentTier: String,
    currentUserEmail: String,
    currentUserRole: String,
    isUserLoggedIn: Boolean,
    isOwnerLoggedIn: Boolean,
    onUpgrade: (String) -> Unit,
    onNavigateToChat: () -> Unit
) {
    val context = LocalContext.current
    var emailInput by remember { mutableStateOf("") }
    var codeInput by remember { mutableStateOf("") }
    var showVerificationBox by remember { mutableStateOf(false) }

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isSendingCode by viewModel.isSendingVerification.collectAsStateWithLifecycle()
    val verificationMsg by viewModel.verificationStatusMsg.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Hero Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Try to load hero banner or fallback
                    Image(
                        painter = painterResource(id = R.drawable.ai_hero_banner),
                        contentDescription = "AI Platform Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Semi-transparent overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                    )
                    // Banner Title / Creator greetings
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Surface(
                            color = LuxuryGold.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, LuxuryGold)
                        ) {
                            Text(
                                text = "منصة الذكاء الاصطناعي الأقوى",
                                color = LuxuryGold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "بوابة المعرفة الذكية للمهندس خالد سلمان",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        // Active Subscription & User Registration Center
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = when (currentTier) {
                                "High" -> ElectricPink.copy(alpha = 0.2f)
                                "Medium" -> CyberTeal.copy(alpha = 0.2f)
                                else -> TextGray.copy(alpha = 0.15f)
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, when (currentTier) {
                                "High" -> ElectricPink
                                "Medium" -> CyberTeal
                                else -> TextGray
                            })
                        ) {
                            Text(
                                text = when (currentTier) {
                                    "High" -> "باقة عالي الممتاز (High)"
                                    "Medium" -> "الباقة المتوسطة (Medium)"
                                    else -> "المستوى المجاني (Free)"
                                },
                                color = when (currentTier) {
                                    "High" -> ElectricPink
                                    "Medium" -> CyberTeal
                                    else -> TextWhite
                                },
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "حالة الاشتراك والنظام",
                            color = LuxuryGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isOwnerLoggedIn) {
                        Text(
                            text = "مرحباً بالباشمهندس خالد سلمان (المالك الأوحد للمنصة)",
                            color = LightGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (isUserLoggedIn) {
                        Text(
                            text = "مرحباً بمستخدمنا الفاضل: $currentUserEmail",
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "دور الحساب: $currentUserRole",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // User needs to sign up or log in
                        Text(
                            text = "قم بتسجيل حسابك السحابي للوصول للمستويات المتقدمة:",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (!showVerificationBox) {
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("البريد الإلكتروني") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_email_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = LuxuryGold,
                                    unfocusedBorderColor = TextGray,
                                    focusedLabelColor = LuxuryGold
                                ),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (emailInput.isNotEmpty() && emailInput.contains("@")) {
                                        viewModel.requestUserVerification(emailInput)
                                        showVerificationBox = true
                                    } else {
                                        Toast.makeText(context, "الرجاء كتاية بريد إلكتروني صحيح", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("get_verif_code_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold)
                            ) {
                                if (isSendingCode) {
                                    CircularProgressIndicator(color = TextDark, modifier = Modifier.size(20.dp))
                                } else {
                                    Text("أرسل رمز التحقق السحابي", color = TextDark, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // Verification Code Input box
                            Text(
                                text = verificationMsg,
                                color = CyberTeal,
                                fontSize = 11.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it },
                                label = { Text("رمز التحقق (6 أرقام)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_code_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberTeal,
                                    unfocusedBorderColor = TextGray
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showVerificationBox = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("تغيير البريد", color = TextWhite)
                                }
                                Button(
                                    onClick = {
                                        val ok = viewModel.verifyAndLoginUser(emailInput, codeInput)
                                        if (ok) {
                                            Toast.makeText(context, "تم التحقق وتسجيل الدخول بنجاح", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "عذراً، الرمز لا يطابق الرمز السحابي", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .testTag("verify_code_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberTeal)
                                ) {
                                    Text("تحقق وتسجيل", color = TextDark, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (isUserLoggedIn || isOwnerLoggedIn) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(TextGray.copy(alpha = 0.2f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        // Logout capability
                        OutlinedButton(
                            onClick = {
                                viewModel.logout()
                                showVerificationBox = false
                                emailInput = ""
                                codeInput = ""
                            },
                            modifier = Modifier.align(Alignment.End),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricPink)
                        ) {
                            Text("تسجيل الخروج السحابي")
                        }
                    }
                }
            }
        }

        // PRESTIGIOUS BIO & CV OF OWNER ENG. KHALID SALMAN
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.5.dp, Brush.radialGradient(listOf(LuxuryGold, CyberTeal))),
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Portrait image of Khalid Salman
                        Image(
                            painter = painterResource(id = R.drawable.eng_khalid_portrait),
                            contentDescription = "الملك الباشمهندس خالد سلمان",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(2.dp, LuxuryGold, CircleShape)
                        )

                        // Info fields alignment
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Surface(
                                color = LuxuryGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "👑 مؤسس المنصة وبطل الذكاء الاصطناعي",
                                    color = LuxuryGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "الباشمهندس خالد سلمان",
                                color = TextWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = "متخصص ذكاء اصطناعي وهندسة سحابية",
                                color = CyberTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "📍 اليمن، محافظة الضالع العريقة\n🎂 العمر: 22 عاماً من الريادة التقنية",
                                color = TextGray,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.End
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(TextGray.copy(alpha = 0.15f))
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "⚡ الخلاصة المهنية والسيرة الذاتية الاختصاصية",
                        color = LuxuryGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "مبتكر تقني وخبير واعد في هندسة الحوسبة السحابية وأبحاث الذكاء الاصطناعي التطبيقي. متخصص في صياغة الحلول البرمجية عالية الكفاءة ودمج نماذج اللغات الضخمة وتدشين واجهات تفاعلية مذهلة. يقود المشاريع الريادية لتمكين التحول الرقمي المتميز عالمياً بأسلوب شامل ومبتكر.",
                        color = TextWhite,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dynamic update info indicator
                    Surface(
                        color = CyberTeal.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "تحديث تلقائي وفوري",
                                tint = CyberTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مزامنة سحابية حية: تظهر كافة المدخلات أو روابط الإنجازات والخدمات المضافة مباشرة وبشكل فوري في لوحات التطبيق دون حاجة لتنزيل نسخة جديدة.",
                                color = CyberTeal,
                                fontSize = 9.sp,
                                lineHeight = 13.sp,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Right
                            )
                        }
                    }
                }
            }
        }

        // Tiers Selector & Auto Upgrade (Automatic Tier Unlocking via Stripe simulated integration)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "🌟 ترقية وتفعيل المستويات (Automatic Unlocking)",
                    color = LuxuryGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Medium Tier Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (currentTier == "Medium") CyberTeal else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        onClick = { onUpgrade("Medium") }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("المستوى المتوسط", fontSize = 12.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$29/Month", fontSize = 14.sp, color = CyberTeal, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "سرعة استجابة مدمجة وعدد مضاعف من الطلبات",
                                fontSize = 9.sp,
                                color = TextGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (currentTier == "Medium") {
                                Icon(Icons.Default.Done, contentDescription = "نشط", tint = CyberTeal)
                            } else {
                                Text("تفعيل تلقائي", fontSize = 9.sp, color = LuxuryGold, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // High Tier Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (currentTier == "High") ElectricPink else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        onClick = { onUpgrade("High") }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("المستوى العالي", fontSize = 12.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$99/Month", fontSize = 14.sp, color = ElectricPink, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "جميع ذكاء ChatGPT و Gemini و Kimi بلا حدود",
                                fontSize = 9.sp,
                                color = TextGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (currentTier == "High") {
                                Icon(Icons.Default.Done, contentDescription = "نشط", tint = ElectricPink)
                            } else {
                                Text("تفعيل تلقائي", fontSize = 9.sp, color = LuxuryGold, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Gemini AI Consultation CTA Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToChat() }
                    .border(
                        BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(LuxuryGold, CyberTeal))),
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = LuxuryGold.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "الدردشة الذكية",
                            tint = LuxuryGold,
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "استشارة المساعد الذكي الفورية",
                            color = LuxuryGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "تحدث الآن مع المساعد المعتمد للمكتب البرمجي والذكاء الاصطناعي للاستفسار عن هندسة الحوسبة، تطوير البرمجيات، والتقنيات المستخدمة بالمنصة.",
                            color = TextWhite,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "اضغط لبدء المحادثة السحابية 🤖 ✨",
                            color = CyberTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        // Recharts-style AI Analytics & Statistics Dashboard
        item {
            var selectedTopic by remember { mutableStateOf("استشارة تقنية 🧠") }
            val totalCreatedMessages = chatMessages.size
            val activeModel = viewModel.selectedModel.value

            val modelRuns = listOf(
                Pair("gemini-1.5-flash", 140 + totalCreatedMessages),
                Pair("gemini-1.5-pro", 75),
                Pair("gemini-2.0-flash", 52),
                Pair("gemini-2.5-flash", 35),
                Pair("gemini-2.5-pro", 18)
            )
            val maxRuns = modelRuns.maxOf { it.second }.toFloat()
            val totalAllRuns = modelRuns.sumOf { it.second }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.25f)),
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = LuxuryGold.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Recharts Engine 📊",
                                color = LuxuryGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "لوحة تحكم إحصائيات الذكاء الاصطناعي",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "محاكاة معالجة البيانات والطلبات الحية عبر النماذج العصبية المدمجة في خوادم سلمان التقنية بالمنصة.",
                        color = TextGray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Spark Mini-cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stat 1: Total requests
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSlateElevated),
                            border = BorderStroke(0.5.dp, TextGray.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("إجمالي الطلبات", color = TextGray, fontSize = 9.sp)
                                Text("$totalAllRuns", color = CyberTeal, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Stat 2: Active model
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSlateElevated),
                            border = BorderStroke(0.5.dp, TextGray.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("النموذج النشط حالياً", color = TextGray, fontSize = 9.sp)
                                Text(activeModel.replace("gemini-", ""), color = LuxuryGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }

                        // Stat 3: Avg Response
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSlateElevated),
                            border = BorderStroke(0.5.dp, TextGray.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("زمن الاستجابة", color = TextGray, fontSize = 9.sp)
                                Text("240ms", color = ElectricPink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "📈 الرسم البياني التوزيعي لمعدل الطلبات:",
                        color = LightGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Recharts bar chart implementation for each model
                    modelRuns.forEach { run ->
                        val ratio = if (maxRuns > 0f) run.second / maxRuns else 0f
                        val isCurrentModel = run.first == activeModel

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${run.second} طلب",
                                        color = if (isCurrentModel) CyberTeal else TextWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCurrentModel) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Surface(
                                            color = CyberTeal.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "نشط ⚡",
                                                color = CyberTeal,
                                                fontSize = 8.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = run.first,
                                    color = if (isCurrentModel) LuxuryGold else TextWhite,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isCurrentModel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            // Chart Bar representing Recharts dynamic graphics
                            Box(
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .background(CardSlateElevated, RoundedCornerShape(5.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .fillMaxHeight()
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = if (isCurrentModel) {
                                                        listOf(CyberTeal, LuxuryGold)
                                                    } else {
                                                        listOf(LuxuryGold.copy(alpha = 0.5f), LuxuryGold)
                                                    }
                                                ),
                                                RoundedCornerShape(5.dp)
                                            )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = TextGray.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // CONTACT SPECIAL LINK CONTAINER: "الرابط الخاص في التواصل"
                    Text(
                        text = "🔗 مُنشئ روابط التواصل المخصصة مع الباشمهندس خالد",
                        color = LuxuryGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Text(
                        text = "اختر طبيعة الاستفسار أو الخدمة التي تود طلبها، وسيقوم النظام بتوليد وتشفير رابط ذكي جاهز للاستخدام الفوري عبر الواتساب مع خوارزميات سلمان.",
                        color = TextWhite,
                        fontSize = 11.sp,
                        textAlign = TextAlign.End,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Topic Chips Selector
                    val topics = listOf(
                        "طلب مشروع أندرويد 📱",
                        "استشارة تقنية 🧠",
                        "عمل برمجيات ذكية 💻",
                        "دعم ذكاء اصطناعي 🤖"
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        reverseLayout = true
                    ) {
                        items(topics) { topic ->
                            val isSelected = selectedTopic == topic
                            Surface(
                                modifier = Modifier
                                    .clickable { selectedTopic = topic }
                                    .padding(vertical = 2.dp),
                                color = if (isSelected) CyberTeal else CardSlateElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) CyberTeal else TextGray.copy(alpha = 0.2f)
                                )
                            ) {
                                Text(
                                    text = topic,
                                    color = if (isSelected) TextDark else TextWhite,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Generated message review box
                    val greetingHeader = "السلام عليكم بشمهندس خالد سلمان، أنا زائر لمنصتك الذكية."
                    val formattedMessage = when (selectedTopic) {
                        "طلب مشروع أندرويد 📱" -> "$greetingHeader أود الاستفسار عن كلفة ووقت برمجة تطبيق أندرويد ذكي بالاعتماد على ذكاء $activeModel مخصص للأعمال."
                        "عمل برمجيات ذكية 💻" -> "$greetingHeader أريد طلب خدمات برمجية وتطوير حزمة متكاملة تتوافق مع نظام السحابة الذكية وقواعد البيانات للمنصة."
                        "دعم ذكاء اصطناعي 🤖" -> "$greetingHeader أحتاج إلى استشارة بخصوص دمج ومعايرة النماذج العصبية وخوارزميات المعالجة السحابية الخاصة بمفتاح API."
                        else -> "$greetingHeader أود الحصول على استشارة تقنية مستعجلة معكم للحديث عن خدمات الحوسبة ومشاريعكم البرمجية الرائدة."
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardSlateElevated, RoundedCornerShape(10.dp))
                            .border(BorderStroke(0.5.dp, TextGray.copy(alpha = 0.15f)), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "💬 معاينة الرسالة السحابية الجاهزة:",
                                color = TextGray,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = formattedMessage,
                                color = LightGold,
                                fontSize = 10.5.sp,
                                textAlign = TextAlign.End,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Launch Contact CTA Button
                    Button(
                        onClick = {
                            val encodedMessage = Uri.encode(formattedMessage)
                            val uri = Uri.parse("https://api.whatsapp.com/send?phone=+967783701365&text=$encodedMessage")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "تواصل واتساب",
                                tint = TextDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تواصل فوري مخصص عبر الواتساب الرائد",
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }

        // WhatsApp / Phone Direct Support representing Bshmohandes Khalid Salman
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
            ) {
                Row(
                    modifier = Modifier
                        .clickable {
                            val uri = Uri.parse("https://api.whatsapp.com/send?phone=+967783701365")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(intent)
                        }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CyberTeal.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "اتصل بنا",
                            tint = CyberTeal,
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "الدعم المباشر ومجتمع المطور",
                            color = LuxuryGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "للتواصل عبر الواتساب مع الباشمهندس خالد سلمان",
                            color = TextWhite,
                            fontSize = 11.sp,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "+967783701365",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // System Performance stats (Real-time CPU and GPU simulator scales for scholars)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏛️ مراقبة موارد البنية التحتية السحابية",
                        color = LuxuryGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "نظام تشغيل نماذج الذكاء الاصطناعي على AWS EC2 & Double GPU cluster",
                        color = TextGray,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // CPU Metric
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("34%", color = CyberTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("ويد تحريكة المعالجات المركزي (CPU Metric)", color = TextWhite, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = 0.34f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                        color = CyberTeal,
                        trackColor = CardSlateElevated
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // GPU Memory Metric
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("88%", color = ElectricPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("قوة معالجة النماذج المدمجة للرسوميات (GPU Unit)", color = TextWhite, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = 0.88f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                        color = ElectricPink,
                        trackColor = CardSlateElevated
                    )
                }
            }
        }

        // QUICK PORTAL & NATIVE APP INSTALLATION GUIDE
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f)),
                        RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CyberTeal.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "الرابط الأساسي المعتمد",
                                color = CyberTeal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📲 مركز التثبيت والوصول السحابي المباشر",
                                color = LuxuryGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "الآن يمكنك تشغيل المنصة السحابية كبرنامج متكامل مستقل بذاته على هاتفك أو كمبيوترك بلمسة واحدة بدون متصفح لتبقيك متزامناً مع الباشمهندس خالد سلمان.",
                        color = TextWhite,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Right
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "💡 خطوات التثبيت السحابي الفوري:",
                        color = CyberTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1️⃣ من متصفح الجوال (Chrome / Safari): اضغط على زر القائمة (الثلاث نقاط) ثم اختر الإضافة إلى الشاشة الرئيسية (Add to Home Screen).\n" +
                               "2️⃣ من الكمبيوتر (Windows / macOS): اضغط على رمز الشاشة الصغير المتواجد في شريط البحث العلوي لتثبيت التطبيق كبرنامج أصيل.",
                        color = TextGray,
                        fontSize = 10.sp,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Right
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

                        Button(
                            onClick = {
                                try {
                                    uriHandler.openUri("https://ais-pre-cisng2hcn54cl2rphbfxr4-973323617947.europe-west2.run.app")
                                } catch (e: Exception) {
                                    Toast.makeText(context, "جاري فتح متصفحك الافتراضي...", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1.2f),
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("الرابط السحابي للتثبيت", color = TextDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                try {
                                    uriHandler.openUri("https://ais-dev-cisng2hcn54cl2rphbfxr4-973323617947.europe-west2.run.app")
                                } catch (e: Exception) {
                                    Toast.makeText(context, "جاري الانتقال لمركز التطوير...", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(0.9f),
                            colors = ButtonDefaults.buttonColors(containerColor = CardSlateElevated),
                            border = BorderStroke(1.dp, CyberTeal)
                        ) {
                            Text("رابط المطور الفني", color = CyberTeal, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// SECTION 2: ACHIEVEMENTS TAB ("إنجازاتنا")
@Composable
fun AchievementsTab(
    viewModel: MainViewModel,
    websites: List<CustomWebsite>,
    isOwner: Boolean
) {
    val context = LocalContext.current
    var titleInput by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("💻 البرمجة") }
    var showReportDialog by remember { mutableStateOf<CustomWebsite?>(null) }

    val categories = listOf("💻 البرمجة", "🎨 التصميم", "🎬 المحتوى", "🎓 الأكاديمية", "أخرى")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Achievements greeting banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "🏆 إنجازات الباشمهندس خالد سلمان",
                    color = LuxuryGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تصفح وتحليل الروابط والمواقع التي قام بابتكارها وتطويرها المهندس الأوحد.",
                    color = TextGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Right
                )
            }
        }

        // Add custom link capability for checking/verifying
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                var isExpanded by remember { mutableStateOf(false) }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.Warning else Icons.Default.Add,
                            contentDescription = "Expand",
                            tint = LuxuryGold
                        )
                        Text(
                            text = "🔗 إضافة رابط أو منصة جديدة للفحص",
                            color = LuxuryGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("اسم الموقع أو الإنجاز") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            label = { Text("الرابط الكامل (https://...)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Category slider select
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = categoryInput == cat,
                                    onClick = { categoryInput = cat },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LuxuryGold,
                                        selectedLabelColor = TextDark
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (titleInput.isNotEmpty() && urlInput.startsWith("http")) {
                                    viewModel.addCustomWebsite(titleInput, urlInput, categoryInput)
                                    titleInput = ""
                                    urlInput = ""
                                    isExpanded = false
                                    Toast.makeText(context, "تم إضافة الرابط بنجاح في قاعدة البيانات", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "الرجاء تعبئة البيانات وصحة رابط HTTPS", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonColors(
                                containerColor = LuxuryGold,
                                contentColor = TextDark,
                                disabledContainerColor = CardSlateElevated,
                                disabledContentColor = TextGray
                            )
                        ) {
                            Text("حفظ وتغذية الرابط للمنصة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // List of Achievements
        items(websites) { web ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = LuxuryGold.copy(alpha = 0.15f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = web.category,
                                color = LuxuryGold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (web.addedBy == "owner") {
                                Surface(
                                    color = CyberTeal.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Text(
                                        text = "المالك",
                                        color = CyberTeal,
                                        fontSize = 8.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = web.title,
                                color = TextWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = web.url,
                        color = TextGray,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Left,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (isOwner) {
                            IconButton(onClick = { viewModel.removeWebsite(web.id, web.title) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ElectricPink)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showReportDialog = web },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("فحص وطني AI", color = CyberTeal, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(web.url))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "عذراً تعذر فتح الرابط", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold)
                            ) {
                                Text("تصفح", color = TextDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // AI report dialog presentation
    if (showReportDialog != null) {
        AlertDialog(
            onDismissRequest = { showReportDialog = null },
            confirmButton = {
                Button(
                    onClick = { showReportDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold)
                ) {
                    Text("إغلاق", color = TextDark)
                }
            },
            title = {
                Text(
                    text = "تقرير دمج الذكاء الاصطناعي للفحص",
                    color = LuxuryGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "الموقع: ${showReportDialog?.title}",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "التقرير الأوتوماتيكي المعزز بست ركائز:\n" +
                                "• البنية التحتية: يستجيب بسرعة فائقة متصل بشبكات سحابية مرنة.\n" +
                                "• لغة التطوير: هيكلية HTML5/CSS3 المتجاوبة مع تزويد ريأكت.\n" +
                                "• توافق الهواتف: يدعم بروتوكولات PWA والتشغيل بدون إنترنت.\n" +
                                "• الفجوات الأمنية: حماية نشطة SSL متقنة.\n" +
                                "• الذكاء المدعوم: يربط مع نماذج ChatGPT اللغوية وسريع التبادل.\n\n" +
                                "توصيات المهندس خالد سلمان: يحتاج لبعض تحسينات SEO التصديرية لعام 2026 لتصدر الواهات العالمية.",
                        color = TextGray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.End
                    )
                }
            },
            containerColor = CardSlate
        )
    }
}

// SECTION 3: DEPARTMENTS & SERVICES TAB ("الخدمات والمهن")
@Composable
fun DepartmentsTab(viewModel: MainViewModel, currentTier: String) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedDept by remember { mutableStateOf<String?>(null) }

    // Department data
    val depts = listOf(
        DeptInfo(
            title = "🎨 قسم التصميم والإبداع",
            subtitle = "أدوات الهوية البصرية، جيل الصور بالذكاء، والشهادات المعتمدة",
            features = listOf("توليد هوية مرئية متكاملة للشركات", "إنشاء تصاميم ديكور داخلي AI", "صناعة شهادات تقدير وطنية وعالمية"),
            utilityName = "مولد الصور وشعارات الهوية (محاكاة)"
        ),
        DeptInfo(
            title = "🎬 قسم المحتوى الرقمي",
            subtitle = "فيديوهات AI، تأليف كتب إلكترونية، وعروض تقديمية جذابة",
            features = listOf("صناعة سكريبت وفيديو تسويقي متقن", "تخطيط وبناء هيكلية كتب PDF متقدمة", "تصميم شرائح عروض جامعية احترافية"),
            utilityName = "مخطط وباني هيكليات الكتب المطور"
        ),
        DeptInfo(
            title = "🎓 قسم الخدمات الأكاديمية",
            subtitle = "مشاريع التخرج، التقارير الجامعية والتحكيم الهندسي",
            features = listOf("بناء مخططات البحث العلمي ومشاريع التخرج", "مراجعة الكود وفحص التقارير البحثية", "توليد مراجع الأبحاث وفق تنسيق APA"),
            utilityName = "الرفيق الأكاديمي لمشاريع التخرج"
        ),
        DeptInfo(
            title = "💻 قسم البرمجة والبيانات",
            subtitle = "هندسة الأنظمة والتطبيقات السلوكية، وتحليل قواعد البيانات الفعال",
            features = listOf("كتابة كود نظيف بلغات Kotlin/Java/React", "تحليل وتنظيم قواعد بيانات Room و PostgreSQL", "كشف واستكشاف الأخطاء البرمجية الفهرسية"),
            utilityName = "مصحح الكود ومفهرس قواعد البيانات"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "💼 الأقسام والخدمات التقنية المقترحة",
                    color = LuxuryGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "استكشف الأدوات الحوسبية التخصصية التي يقدمها الباشمهندس خالد سلمان لتسهيل عملك.",
                    color = TextGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Right
                )
            }
        }

        items(depts) { dept ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                onClick = { selectedDept = dept.title }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star",
                            tint = LuxuryGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = dept.title,
                            color = LuxuryGold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dept.subtitle,
                        color = TextWhite,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(TextGray.copy(alpha = 0.15f))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    dept.features.forEach { feature ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = feature,
                                color = TextGray,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Right
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Active",
                                tint = CyberTeal,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { selectedDept = dept.title },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberTeal)
                    ) {
                        Text("تشغيل الأداة الذكية الملحقة: ${dept.utilityName}", fontSize = 11.sp)
                    }
                }
            }
        }
    }

    // Modal Presentation showing customized AI utilities
    if (selectedDept != null) {
        val currentDept = depts.find { it.title == selectedDept }
        AlertDialog(
            onDismissRequest = { selectedDept = null },
            confirmButton = {
                Button(
                    onClick = { selectedDept = null },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold)
                ) {
                    Text("رجوع للأقسام", color = TextDark)
                }
            },
            title = {
                Text(
                    text = currentDept?.utilityName ?: "الأداة الذكية الفرعية",
                    color = LuxuryGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            },
            text = {
                var queryInput by remember { mutableStateOf("") }
                var outputText by remember { mutableStateOf("") }
                var isSimulating by remember { mutableStateOf(false) }

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "أدخل تفاصيل الطلب لإنشاء النماذج:",
                        color = TextWhite,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = queryInput,
                        onValueChange = { queryInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (queryInput.isNotEmpty()) {
                                isSimulating = true
                                outputText = ""
                                coroutineScope.launch {
                                    delay(1500)
                                    isSimulating = false
                                    outputText = when {
                                        selectedDept!!.contains("التصميم") -> {
                                            "🎨 تم صياغة الشعار والخلفيات للهوية البصرية لمشروع \"$queryInput\" بنجاح!\n" +
                                                    "• الألوان المقترحة: ذهبي معدني مع كحلي سداسي.\n" +
                                                    "• الأيقونة: خطوط مدمجة هندسية تعكس الرقي.\n" +
                                                    "توصية: تم الحفظ والرفع بنظام سحب الصور التلقائي."
                                        }
                                        selectedDept!!.contains("المحتوى") -> {
                                            "🎬 تم صياغة هيكلية مسودة الكتاب الإلكتروني حول \"$queryInput\":\n" +
                                                    "• الفصل الأول: اللبنات الأولية للمحتوى ومقدمة الأفكار.\n" +
                                                    "• الفصل الثاني: طرق معالجة وحقن الأفكار السلوكية ووسائل الإعلان.\n" +
                                                    "• الفصل الثالث: تطبيقات الإدلاء بمقاطع الفيديو باستخدام الذكاء كأداة إبداع."
                                        }
                                        selectedDept!!.contains("الأكاديمية") -> {
                                            "🎓 إليك مقترح مسار وأدوات مشروع تخرج \"$queryInput\":\n" +
                                                    "• العنوان المقترح: نظام الإدارة التلقائي للأنشطة الرقمية.\n" +
                                                    "• لغة التطبيق: كوتلن وجيت باك كومبوز كبيئة محاذاة حية.\n" +
                                                    "• المراجع المقترحة: معهد مهندسي الكهرباء والإلكترونيات IEEE 2026."
                                        }
                                        else -> {
                                            "💻 إليك التقرير والحل البرمجي لخلل \"$queryInput\":\n" +
                                                    "تم الكشف عن كسر في استدعاء الـ Context بداخل Coroutine Scope.\n" +
                                                    "الحل البرمجي المقترح: استخدام viewmodelScope أو SwitchTo Dispatchers.Main لسلامة العرض المباشر."
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonColors(
                            containerColor = CyberTeal,
                            contentColor = TextDark,
                            disabledContainerColor = CardSlateElevated,
                            disabledContentColor = TextGray
                        )
                    ) {
                        if (isSimulating) {
                            CircularProgressIndicator(color = TextDark, modifier = Modifier.size(20.dp))
                        } else {
                            Text("توليد وتنفيد بالـ AI", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (outputText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
                        ) {
                            Text(
                                text = outputText,
                                modifier = Modifier.padding(12.dp),
                                color = TextWhite,
                                fontSize = 11.sp,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            },
            containerColor = CardSlate
        )
    }
}

data class DeptInfo(val title: String, val subtitle: String, val features: List<String>, val utilityName: String)

// SECTION 4: SMART CHATBOT TAB (Real Gemini Service integrated)
@Composable
fun ChatTab(
    viewModel: MainViewModel,
    chatMessages: List<ChatMessage>,
    isBotTyping: Boolean,
    currentTier: String
) {
    var txtInput by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val currentModel by viewModel.selectedModel.collectAsStateWithLifecycle()

    val modelsList = listOf(
        "gemini-1.5-flash",
        "gemini-1.5-pro",
        "gemini-2.0-flash",
        "gemini-2.5-flash",
        "gemini-2.5-pro"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = CardSlate)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.clearHistory() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "تصفية المحادثة", tint = ElectricPink)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("المساعد الذكي لمنصة سلمان", color = LuxuryGold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircleStateIndicator()
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("النموذج النشط: $currentModel", color = TextGray, fontSize = 11.sp)
                    }
                }
            }
        }

        // Model Selection UI
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardSlateElevated),
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🧠 إدارة وتحديد النموذج العصبي",
                        color = LuxuryGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Surface(
                        color = CyberTeal.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "نشط ومترابط",
                            color = CyberTeal,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    reverseLayout = true
                ) {
                    items(modelsList) { model ->
                        val isSelected = currentModel == model
                        Surface(
                            modifier = Modifier
                                .clickable { viewModel.selectedModel.value = model }
                                .padding(vertical = 2.dp),
                            color = if (isSelected) LuxuryGold else CardSlate,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) LuxuryGold else TextGray.copy(alpha = 0.3f)
                            )
                        ) {
                            Text(
                                text = model,
                                color = if (isSelected) TextDark else TextWhite,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Messages Box
        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatMessages) { msg ->
                    val isModel = msg.sender == "model"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isModel) Arrangement.Start else Arrangement.End
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 280.dp),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isModel) 4.dp else 16.dp,
                                bottomEnd = if (isModel) 16.dp else 4.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isModel) CardSlateElevated else LuxuryGold
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (isModel) TextWhite else TextDark,
                                    fontSize = 12.sp,
                                    textAlign = if (isModel) TextAlign.Right else TextAlign.Left,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Loader bubble
                if (isBotTyping) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Card(
                                modifier = Modifier.width(80.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = CyberTeal,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text("...", color = TextGray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Scroll trigger
            LaunchedEffect(chatMessages.size, isBotTyping) {
                if (chatMessages.isNotEmpty()) {
                    lazyListState.animateScrollToItem(chatMessages.size)
                }
            }
        }

        // Suggestion Chips
        val suggestions = listOf(
            "ما هي خدمات المهندس خالد؟",
            "ما هي التقنيات المستخدمة بالمنصة؟",
            "هل يطور تطبيقات أندرويد؟",
            "كيف أتواصل مع المالك للاستشارة؟"
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            reverseLayout = true
        ) {
            items(suggestions) { text ->
                Surface(
                    modifier = Modifier
                        .clickable { viewModel.sendChatMessage(text) }
                        .padding(vertical = 2.dp),
                    color = CardSlateElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = text,
                        color = LightGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Input bottom bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSlate)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (txtInput.isNotEmpty()) {
                            viewModel.sendChatMessage(txtInput)
                            txtInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .background(LuxuryGold, CircleShape)
                        .testTag("send_chat_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "إرسال", tint = TextDark)
                }

                OutlinedTextField(
                    value = txtInput,
                    onValueChange = { txtInput = it },
                    placeholder = { Text("اكتب رسالتك للمساعد الذكي للباشمهندس خالد...", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = TextGray
                    ),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun CircleStateIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(CyberTeal.copy(alpha = alpha))
    )
}

// SECTION 5: OWNER TAB FOR BSHMOHANDES KHALID SALMAN
@Composable
fun OwnerTab(
    viewModel: MainViewModel,
    isOwnerLoggedIn: Boolean,
    logs: List<com.example.data.ActivityLog>,
    websitesCount: Int,
    modelTemperature: Float,
    modelTopP: Float,
    modelSystemInstruction: String,
    isAnalyzing: Boolean,
    progress: Float,
    ingestedLogs: List<String>
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var passcodeEntered by remember { mutableStateOf("") }
    var emailSearched by remember { mutableStateOf("") }

    if (!isOwnerLoggedIn) {
        // Authenticate screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.eng_khalid_portrait),
                        contentDescription = "الباشمهندس خالد سلمان",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, LuxuryGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "منطقة تسيير المالك خالد سلمان",
                        color = LuxuryGold,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "المنطقة تخضع لتشفير SSL 256. للوصول، أدخل الرقم السري والمفتاح السحابي الموثق.",
                        color = TextGray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = "jwas7856@gmail.com",
                        onValueChange = {},
                        label = { Text("بريد المالك المسجل") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            disabledBorderColor = TextGray
                        ),
                        enabled = false,
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = passcodeEntered,
                        onValueChange = { passcodeEntered = it },
                        label = { Text("الرقم السري للمدخل الآمن") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_passcode_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val ok = viewModel.loginAsOwner(passcodeEntered)
                            if (ok) {
                                Toast.makeText(context, "مرحباً يا باشمهندس خالد سلمان!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "عذراً الكلمة والرمز غير صحيحين", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold)
                    ) {
                        Text("الولوج الآمن لقمرة القيادة", color = TextDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        // Logged dashboard screen for Eng. Khalid
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPink)
                    ) {
                        Text("مغادرة الآمن", color = TextWhite, fontSize = 11.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "لوحة التحكم: الباشمهندس خالد سلمان",
                            color = LuxuryGold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الرقم الهاتفي الموثق: +967783701365",
                            color = TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Quick Stats summary
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(CardSlate, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$websitesCount", fontSize = 18.sp, color = CyberTeal, fontWeight = FontWeight.Bold)
                        Text("المواقع المفهرسة", fontSize = 10.sp, color = TextGray)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(CardSlate, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("1,248", fontSize = 18.sp, color = LuxuryGold, fontWeight = FontWeight.Bold)
                        Text("المستخدمين (محاكاة)", fontSize = 10.sp, color = TextGray)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(CardSlate, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$10,410", fontSize = 18.sp, color = ElectricPink, fontWeight = FontWeight.Bold)
                        Text("الأرباح التقديرية", fontSize = 10.sp, color = TextGray)
                    }
                }
            }

            // Models Ingestion Hub (ChatGPT / Gemini / Claude / Kimi)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSlate)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🤖 تكنولوجيا سحب ونمذجة ChatGPT & Claude & Kimi",
                            color = LuxuryGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "قم بنسخ وتدريب النموذج الداخلي الحوسبي من البيانات المستخلصة من عمالقة الذكاء الاصطناعي.",
                            color = TextGray,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!isAnalyzing) {
                            Button(
                                onClick = { viewModel.triggerModelScrape() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberTeal)
                            ) {
                                Text("بدأ سحب ودمج البيانات الفوري", color = TextDark, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${(progress * 100).toInt()}%", color = CyberTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("جاري تشغيل خوارزميات الاستخلاص والتعلم...", color = TextWhite, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = progress,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(CircleShape),
                                    color = CyberTeal,
                                    trackColor = CardSlateElevated
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                // Scrolling logs of simulation
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .background(CardSlateElevated, RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                                        ingestedLogs.forEach { logText ->
                                            Text(
                                                text = "• $logText",
                                                color = GlowTeal,
                                                fontSize = 9.sp,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Model parameter sliders configuration (Temperature / System Instruction / Top P custom config)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🎛️ ضبط معايير ومحركات الـ Gemini الأساسية",
                            color = LuxuryGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Slider 1: Temperature
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(String.format("%.2f", modelTemperature), color = CyberTeal, fontSize = 11.sp)
                            Text("درجة الابتكار والاستجابة (Temperature)", color = TextWhite, fontSize = 11.sp)
                        }
                        Slider(
                            value = modelTemperature,
                            onValueChange = { viewModel.modelTemperature.value = it },
                            valueRange = 0f..2f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberTeal,
                                activeTrackColor = CyberTeal
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // System Instruction Edit Box
                        Text(
                            text = "توجيهات نموذج النظام المساعد الأساسي (System Prompt):",
                            color = TextWhite,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = modelSystemInstruction,
                            onValueChange = { viewModel.modelSystemInstruction.value = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(fontSize = 11.sp, color = TextWhite, textAlign = TextAlign.Right),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                    }
                }
            }

            // User Management list search
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSlate)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "👥 محرك البحث عن المستخدمين والمؤشرات",
                            color = LuxuryGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = emailSearched,
                            onValueChange = { emailSearched = it },
                            placeholder = { Text("أدخل البريد الإلكتروني للبحث...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_user_search"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold),
                            singleLine = true
                        )

                        if (emailSearched.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            // Simple mock search response
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.End) {
                                    if (emailSearched.lowercase().contains("salman") || emailSearched.lowercase().contains("gmail")) {
                                        Text("اسم المستخدم: ${emailSearched}", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("تاريخ التسجيل: 21 يونيو 2026", color = TextGray, fontSize = 11.sp)
                                        Text("المستوى: عالي الممتاز (High Tier)", color = CyberTeal, fontSize = 11.sp)
                                        Text("سجلات الحركة: تم سحب واجهات واستطلاع 12 رابط إنجاز بنجاح.", color = TextWhite, fontSize = 10.sp)
                                    } else {
                                        Text("لا توجد سجلات مطابقة تماماً للمستند.", color = ElectricPink, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Marketing / Ads / Social Media Campaign generator
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSlate)
                ) {
                    var adTopicInput by remember { mutableStateOf("") }
                    var adGeneratedOutput by remember { mutableStateOf("") }
                    var isCreatingAd by remember { mutableStateOf(false) }

                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "📢 مولد ومحفز الحملات الإعلانية والتسويقية",
                            color = LuxuryGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اكتب موضوعاً للحصول على بوست تسويقي جذاب جاهز للنشر على فيسبوك وتويتر بضغطة زر.",
                            color = TextGray,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Right
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = adTopicInput,
                            onValueChange = { adTopicInput = it },
                            placeholder = { Text("ترويج تصميم داخلي بالـ AI، منصة برمجية...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (adTopicInput.isNotEmpty()) {
                                    isCreatingAd = true
                                    adGeneratedOutput = ""
                                    coroutineScope.launch {
                                        delay(1500)
                                        isCreatingAd = false
                                        adGeneratedOutput = "🚀 أطلقت منصة الباشمهندس خالد سلمان الذكية حملتها الإعلانية حول [$adTopicInput]!\n\n" +
                                                "هل أردت يوماً أن تصنع إنجازاتك التقنية بدقة وسرعة وبلا جهد؟ 😎\n" +
                                                "مع منصة الذكاء الاصطناعي الأقوى المدمجة بين موديلات ChatGPT و Gemini و Claude، نقدم لك أدوات الإبداع الأذكى بأعلى جودة وتصميم متجاوب!\n\n" +
                                                "🔗 تصفح موقعنا الآن وسجل باشتراكك لتطلق العنان لقدراتك مصلحة:\n" +
                                                "📱 واتساب المطور للتنسيق: +967783701365\n" +
                                                "#منصة_سلمان #المهندس_الأوحد_خالد #ذكاء_اصطناعي"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTeal)
                        ) {
                            if (isCreatingAd) {
                                CircularProgressIndicator(color = TextDark, modifier = Modifier.size(20.dp))
                            } else {
                                Text("توليد المنشور التسويقي", color = TextDark, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (adGeneratedOutput.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = adGeneratedOutput,
                                        color = TextWhite,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        IconButton(onClick = {
                                            val shareIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, adGeneratedOutput)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "نشر المنشور"))
                                        }) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("نشر ومشاركة", color = CyberTeal, fontSize = 11.sp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(Icons.Default.Share, contentDescription = "شارك", tint = CyberTeal)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Real SQLite databases log events for audit scholars
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "🗄️ سجلات الأنشطة الحركية (Real SQLite Log Tracker)",
                        color = LuxuryGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    logs.take(15).forEach { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSlateElevated)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp)),
                                    color = TextGray,
                                    fontSize = 9.sp
                                )

                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(log.action, color = CyberTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.Info, contentDescription = null, tint = CyberTeal, modifier = Modifier.size(10.dp))
                                    }
                                    Text(
                                        text = log.details,
                                        color = TextWhite,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Right
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
