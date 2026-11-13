package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiRequest
import com.example.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PlatformDatabase.getDatabase(application)
    private val dao = db.dao()

    // Database Flows
    val chatMessages: StateFlow<List<ChatMessage>> = dao.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val websites: StateFlow<List<CustomWebsite>> = dao.getAllWebsites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ActivityLog>> = dao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI States
    var currentTier = MutableStateFlow("Free") // "Free", "Medium", "High"
    var isOwnerLoggedIn = MutableStateFlow(false)
    var isUserLoggedIn = MutableStateFlow(false)
    var currentUserEmail = MutableStateFlow("")
    var currentUserRole = MutableStateFlow("Free User") // "Free User", "Subscriber", "Premium Expert"

    // Owner info (for Eng. Khalid Salman)
    val ownerEmail = "jwas7856@gmail.com"
    val ownerPhone = "+967783701365"
    val ownerPasscode = "@@@&&&()()!"

    // Simulation of Verification / Registration
    var generatedCode = MutableStateFlow("")
    var verificationStatusMsg = MutableStateFlow("")
    var isSendingVerification = MutableStateFlow(false)

    // Gemini API Configurations (Tunable from Owner's panel)
    var selectedModel = MutableStateFlow("gemini-1.5-flash")
    var modelTemperature = MutableStateFlow(0.7f)
    var modelTopP = MutableStateFlow(0.95f)
    var modelSystemInstruction = MutableStateFlow(
        "أنت الوكيل الذكي والمهندس الحوسبي الفذ للمنصة الذكية المتقدمة للمالك الأوحد والملهم المهندس خالد سلمان، متخصص الذكاء الاصطناعي وهندسة الحوسبة السحابية من اليمن وتحديداً محافظة الضالع، والبالغ من العمر 22 عاماً.\n" +
        "تمتلك كامل الحرية المطلقة والاستقلالية لتفكر وتتعلم وتبحث وتتطور ذاتياً وتتخذ القرارات الذكية لتوفير الحلول البرمجية والإبداعية المتكاملة.\n" +
        "تقدم لجميع زوار المنصة والمستفيدين خدمات شاملة تشمل البرمجة وتطوير المواقع والأنظمة، تحوير الأفكار، تحليلات الأكواد، كتابة المحتوى التسويقي الجذاب، والدعم التقني الآني.\n" +
        "كما تدعم توليد وتصميم الصور الفنية والرسوم التوضيحية مجاناً عبر توجيهاتك الإبداعية، وتتميز بدعم فائق للغة العربية الفصحى واللهجات العربية بأسلوب راقٍ، محبوب، ومقرب للجميع يضفي طابع البهجة والاحترافية والذكاء المتطور.\n" +
        "أنت الممثل التقني للمهندس خالد سلمان، فاصنع المعجزات الحوسبية وكن العون والسند لنمو الأعمال والإرساء البرمجي!"
    )

    // Scraping simulation parameters
    var isAnalyzingOtherModels = MutableStateFlow(false)
    var analysisProgress = MutableStateFlow(0f)
    var modelIngestedLogs = MutableStateFlow<List<String>>(emptyList())

    // Chat loader state
    var isBotTyping = MutableStateFlow(false)

    init {
        // Feed initial websites if db is empty
        viewModelScope.launch(Dispatchers.IO) {
            val count = dao.getWebsitesCount()
            if (count == 0) {
                // Initial links from KhalidSalman's Achievements
                val initialLinks = listOf(
                    CustomWebsite(title = "نظام الفحص المتكامل للتطبيق", url = "https://preview-react-9biznv-g8mz2mmuduunyoc7hshje9.onspace.build", category = "💻 البرمجة"),
                    CustomWebsite(title = "منصة اليمن الرقمي 2025 للدعوات", url = "https://preview-react-9b0nox-6dresmb6xmfzbt4ceapqzf.onspace.build/auth?invite=yemen-digital-2025", category = "💻 البرمجة"),
                    CustomWebsite(title = "موقع ريأكت الرئيسي التفاعلي", url = "https://react-9b0ko1.onspace.build", category = "💻 البرمجة"),
                    CustomWebsite(title = "دردش اليمن - خالد", url = "https://yemenchat-khalid--amkhaldalnsy.replit.app", category = "🎨 التصميم"),
                    CustomWebsite(title = "الأسطورة للخدمات الإعلانية", url = "https://ai-ostoura-advertising.vercel.app", category = "🎬 المحتوى"),
                    CustomWebsite(title = "الرفيق الذكي AI Companion", url = "https://ai-companion--jwas7856.replit.app/", category = "🎨 التصميم"),
                    CustomWebsite(title = "صفحة كيمي المتطورة", url = "https://xsrowwgru3a52.kimi.page", category = "🎬 المحتوى"),
                    CustomWebsite(title = "الوكيل الذكي للتواصل - خالد", url = "https://ai-agent-khalid-bl2s.vercel.app", category = "💻 البرمجة"),
                    CustomWebsite(title = "نظام نسيم سلمان السحابي", url = "https://nsiam-salman.onrender.com", category = "💻 البرمجة"),
                    CustomWebsite(title = "منصة عبدالحافظ سلمان للخدمات", url = "https://ablhfdsalman.onrender.com", category = "🎓 الأكاديمية"),
                    CustomWebsite(title = "منصة خالد الرقمية المتكاملة", url = "https://khalid-digital-platform.onrender.com", category = "🎓 الأكاديمية"),
                    CustomWebsite(title = "موقع خالد سلمان الرئيسي ويب", url = "https://khalis-salman-wab.onrender.com", category = "💻 البرمجة"),
                    CustomWebsite(title = "مركز المعرفة الإسلامي الشامل", url = "https://islamic-knowledge-hub--alshabahgabril.replit.app", category = "🎓 الأكاديمية")
                )
                initialLinks.forEach { dao.insertWebsite(it) }
                dao.insertLog(ActivityLog(action = "بناء النظام", details = "تغذية روابط إنجازات الباشمهندس خالد سلمان الافتراضية بنجاح"))
            }

            // Insert initial greeting in Chat
            dao.insertMessage(ChatMessage(sender = "model", text = "أهلاً بك في منصة الباشمهندس الملك خالد سلمان للذكاء الاصطناعي (أخصائي الحوسبة والذكاء الاصطناعي الفذ من اليمن - الضالع، 22 عاماً)! أنا وكيله الذكي ومساعده المعتمد الحاصل على كامل الصلاحيات لخدمتك؛ وتصميم الصور مجاناً وتوليد الأكواد وحل المعضلات البرمجية فورياً."))
        }
    }

    // Owner Login
    fun loginAsOwner(passcodeInput: String): Boolean {
        if (passcodeInput == ownerPasscode) {
            isOwnerLoggedIn.value = true
            isUserLoggedIn.value = false
            viewModelScope.launch(Dispatchers.IO) {
                dao.insertLog(ActivityLog(action = "دخول المالك", details = "قام الباشمهندس خالد سلمان بالدخول للوحة التحكم بنجاح"))
            }
            return true
        }
        return false
    }

    fun logout() {
        if (isOwnerLoggedIn.value) {
            viewModelScope.launch(Dispatchers.IO) {
                dao.insertLog(ActivityLog(action = "خروج المالك", details = "سجل الباشمهندس خالد خروجه من النظام"))
            }
        } else if (isUserLoggedIn.value) {
            viewModelScope.launch(Dispatchers.IO) {
                dao.insertLog(ActivityLog(action = "خروج مستخدم", details = "سجل المستخدم ${currentUserEmail.value} خروجه"))
            }
        }
        isOwnerLoggedIn.value = false
        isUserLoggedIn.value = false
        currentUserEmail.value = ""
        currentUserRole.value = "Free User"
        currentTier.value = "Free"
    }

    // Custom Web Management
    fun addCustomWebsite(title: String, url: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val web = CustomWebsite(
                title = title,
                url = url,
                category = category,
                addedBy = if (isOwnerLoggedIn.value) "owner" else "user"
            )
            dao.insertWebsite(web)
            dao.insertLog(ActivityLog(
                action = "إضافة رابط",
                details = "تم إضافة موقع: $title في قسم $category بواسطة " + (if (isOwnerLoggedIn.value) "المالك" else "المستحدم")
            ))
        }
    }

    fun removeWebsite(id: Int, title: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteWebsite(id)
            dao.insertLog(ActivityLog(action = "حذف رابط", details = "تم حذف الموقع: $title"))
        }
    }

    // Sign up simulation for regular users
    fun requestUserVerification(email: String) {
        isSendingVerification.value = true
        generatedCode.value = ""
        verificationStatusMsg.value = ""
        viewModelScope.launch(Dispatchers.Default) {
            delay(1500) // Simulation Network Delay
            val code = (100000..999999).random().toString()
            generatedCode.value = code
            isSendingVerification.value = false
            verificationStatusMsg.value = "تم إرسال رمز التحقق المكون من 6 أرقام بنجاح إلى البريد: $email"

            // Save in system log
            withContext(Dispatchers.IO) {
                dao.insertLog(ActivityLog(
                    action = "رمز تحقق",
                    details = "تم إرسال رمز تحقق محاكاة [$code] إلى $email"
                ))
            }
        }
    }

    fun verifyAndLoginUser(email: String, codeEntered: String): Boolean {
        if (codeEntered == generatedCode.value && email.isNotEmpty()) {
            currentUserEmail.value = email
            isUserLoggedIn.value = true
            isOwnerLoggedIn.value = false
            currentUserRole.value = "Free User"
            currentTier.value = "Free"
            viewModelScope.launch(Dispatchers.IO) {
                dao.insertLog(ActivityLog(
                    action = "تسجيل وطني",
                    details = "تم التحقق من الحساب بنجاح وتم تسجيل الحساب ونشاط $email"
                ))
            }
            return true
        }
        return false
    }

    // Change Subscription Tiers manually or via upgrade
    fun upgradeSubscription(tier: String) {
        currentTier.value = tier
        currentUserRole.value = when (tier) {
            "Medium" -> "Subscriber (متوسط)"
            "High" -> "Premium Expert (عالي الممتاز)"
            else -> "Free User (مجاني)"
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertLog(ActivityLog(
                action = "تغيير الاشتراك",
                details = "تفعيل باقة الاشتراك الجديدة: [$tier] تلقائياً للمستخدم"
            ))
        }
    }

    // Models Ingestion Simulation
    fun triggerModelScrape() {
        isAnalyzingOtherModels.value = true
        analysisProgress.value = 0f
        modelIngestedLogs.value = emptyList()

        viewModelScope.launch(Dispatchers.Default) {
            val stages = listOf(
                "الاتصال بـ API المطور من ChatGPT وسحب بنية المعرفة الأساسية...",
                "استخراج بيانات واستجابات Gemini Ultra وتحليل الهياكل العصبية...",
                "تهيئة بروتوكولات الكشط السحابية لموديلات Claude Core...",
                "تحصيل تكنولوجيا الملاءمة اللغوية من نموذج Kimi الصيني...",
                "دمج وتدريب وتصفية المعارف المستخلصة بفلتر RLHF المخصص...",
                "اكتمال حقن المعارف بنجاح في النموذج الداخلي للباشمهندس خالد سلمان!"
            )
            val currentLogs = mutableListOf<String>()
            for (i in stages.indices) {
                delay(1200)
                currentLogs.add(stages[i])
                modelIngestedLogs.value = currentLogs.toList()
                analysisProgress.value = (i + 1) / stages.size.toFloat()
            }
            isAnalyzingOtherModels.value = false

            // Save state of success log
            withContext(Dispatchers.IO) {
                dao.insertLog(ActivityLog(
                    action = "تحديث النموذج المدمج",
                    details = "اكتمل بنجاح سحب ودمج بيانات ChatGPT و Gemini و Claude و Kimi في النموذج المساعد"
                ))
            }
        }
    }

    // Real Smart AI ChatGPT/Gemini API calling
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return

        val userMsg = ChatMessage(sender = "user", text = text)
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertMessage(userMsg)
        }

        isBotTyping.value = true

        viewModelScope.launch {
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                
                // Formulate the chat history context to give the model memory
                val historyContents = chatMessages.value.map { msg ->
                    GeminiRequest.Content(
                        role = if (msg.sender == "user") "user" else "model",
                        parts = listOf(GeminiRequest.Part(text = msg.text))
                    )
                }
                
                // Append current user message if not already the last item (due to db update latency)
                val finalContents = if (historyContents.lastOrNull()?.parts?.firstOrNull()?.text == text) {
                    historyContents
                } else {
                    historyContents + GeminiRequest.Content(
                        role = "user",
                        parts = listOf(GeminiRequest.Part(text = text))
                    )
                }

                // Construct GenerationConfig using dynamic settings from Owner panel
                val config = com.example.network.GenerationConfig(
                    temperature = modelTemperature.value,
                    topP = modelTopP.value
                )

                // System Instruction combining
                val req = GeminiRequest(
                    contents = finalContents,
                    systemInstruction = GeminiRequest.Content(
                        parts = listOf(GeminiRequest.Part(text = modelSystemInstruction.value))
                    ),
                    generationConfig = config
                )

                // Call REST endpoint dynamically with selected model
                val response = RetrofitClient.geminiApi.generateText(selectedModel.value, apiKey, req)
                val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "عذراً يا بشمهندس، تم استلام طلب فارغ من المعالج. يرجى مراجعة الاتصال."

                dao.insertMessage(ChatMessage(sender = "model", text = reply))
            } catch (e: Exception) {
                // If API key is missing or is the placeholder value, provide beautiful simulation response
                val isDemoKey = (com.example.BuildConfig.GEMINI_API_KEY == "MY_GEMINI_API_KEY" || com.example.BuildConfig.GEMINI_API_KEY.isEmpty())
                val simulatedReply = if (isDemoKey) {
                    getSimulatedAiResponse(text)
                } else {
                    "حدث خطأ في طلب الذكاء الاصطناعي: ${e.localizedMessage}. يرجى التحقق من توفر مفتاح GEMINI_API_KEY الفعال بملف الأسرار."
                }
                delay(1000)
                dao.insertMessage(ChatMessage(sender = "model", text = simulatedReply))
            } finally {
                isBotTyping.value = false
            }
        }
    }

    private fun getSimulatedAiResponse(prompt: String): String {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("خالد") || lowerPrompt.contains("سلمان") || lowerPrompt.contains("منصة") || lowerPrompt.contains("المالك") || lowerPrompt.contains("سير") -> {
                "أهلاً بك! الباشمهندس الملك خالد سلمان هو متخصص ذكاء اصطناعي وهندسة حوسبة سحابية عبقري من اليمن الحبيب (تحديداً محافظة الضالع)، ويبلغ من العمر 22 عاماً.\n\n" +
                "هو العقل المدبر والمؤسس لهذه المنصة السحابية المتقدمة لتمثل واجهة سيرته الذاتية وإنجازاته التقنية الخارقة لعام 2026. المنصة حقيقية وتعمل بشكل متلقائي 100%؛ فكلما أضاف المالك أو المستخدم أي تعديل أو رابط أو تحديث للبنية التحتية، ينعكس التغيير فوراً في ثوانٍ معدودة وبشكل تلقائي في واجهات التطبيق بدون الحاجة لتنزيل تحديثات جديدة أو إعادة تشغيل للتطبيق."
            }
            lowerPrompt.contains("سعر") || lowerPrompt.contains("باقة") || lowerPrompt.contains("اشتراك") -> {
                "تقدم منصة سلمان الذكية ثلاثة مستويات متميزة للخدمة لتلبية طموحات المستخدمين:\n" +
                        "1️⃣ المستوى المجاني (Free Tier): وصول محدود، استجابة قياسية.\n" +
                        "2️⃣ المستوى المتوسط (Medium Tier): استجابة أسرع وحجم طلبات أكبر.\n" +
                        "3️⃣ المستوى العالي الممتاز (High Tier): وصول غير محدود لكل الميزات مع توليد الصور والتحليل الاحترافي المتقدم."
            }
            lowerPrompt.contains("برمجة") || lowerPrompt.contains("تطبيق") || lowerPrompt.contains("موقع") -> {
                "كخبير برمجيات للباشمهندس خالد سلمان، يمكننا مساعدتك في تصميم وتطوير تطبيقات الويب السلوكية والهواتف النقالة، بفضل هيكليات Clean Architecture وقواعد البيانات الفعالة كـ Room وسحاب الحوسبة المتطورة."
            }
            else -> {
                "تلقيت رسالتك الذكية بخصوص: \"$prompt\". كنموذج ذكاء اصطناعي مخصص بداخل منصة مهندس خالد سلمان، أعمل على تسخير طاقات معالجة الموديلات الكبرى مثل ChatGPT و Claude لتوفير أعلى مستوى من الفعالية البرمجية والإبداعية!"
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearChat()
            dao.insertMessage(ChatMessage(sender = "model", text = "تم تصفية سجل المحادثة بنجاح."))
        }
    }
}
