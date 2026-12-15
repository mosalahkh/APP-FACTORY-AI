package com.appfactoryai

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val BgDeep = Color(0xFF0B0D14)
private val SurfaceCard = Color(0xFF151823)
private val SurfaceElevated = Color(0xFF1E2232)
private val CodeEditorBg = Color(0xFF080A10)
private val BorderSubtle = Color(0xFF2A2F45)
private val PrimaryViolet = Color(0xFF8B6CFF)
private val AccentCyan = Color(0xFF38BDF8)
private val SuccessGreen = Color(0xFF10B981)
private val AmberGold = Color(0xFFF59E0B)
private val TextPrimary = Color(0xFFF8FAFC)
private val TextSecondary = Color(0xFF94A3B8)

data class FactoryProject(
    val id: Long,
    val name: String,
    val category: String,
    val mainCode: String,
    val manifestCode: String
)

private fun defaultKotlinCode(appName: String): String = """
package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Text("مرحباً بك في تطبيق: $appName") }
    }
}
""".trimIndent()

private fun defaultManifestCode(appName: String): String = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="$appName" android:supportsRtl="true">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
""".trimIndent()

private object ProjectStorage {
    private const val PREFS = "app_factory_storage"
    private const val KEY = "saved_projects_v1"

    fun load(context: Context): List<FactoryProject> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val n = o.getString("name")
                FactoryProject(
                    id = o.getLong("id"),
                    name = n,
                    category = o.getString("category"),
                    mainCode = o.optString("mainCode", "").ifEmpty { defaultKotlinCode(n) },
                    manifestCode = o.optString("manifestCode", "").ifEmpty { defaultManifestCode(n) }
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    fun save(context: Context, list: List<FactoryProject>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id); put("name", p.name); put("category", p.category)
                put("mainCode", p.mainCode); put("manifestCode", p.manifestCode)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppFactoryRoot() }
    }
}

@Composable
fun AppFactoryRoot() {
    val context = LocalContext.current
    val projects = remember { mutableStateListOf<FactoryProject>().apply { addAll(ProjectStorage.load(context)) } }
    var activeId by remember { mutableStateOf<Long?>(null) }
    var tool by remember { mutableStateOf("workspace") }
    val active = projects.find { it.id == activeId }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = PrimaryViolet, secondary = AccentCyan,
                background = BgDeep, surface = SurfaceCard,
                onPrimary = Color.White, onBackground = TextPrimary, onSurface = TextPrimary
            )
        ) {
            when {
                active != null && tool == "cloud_build" -> CloudBuildScreen(
                    project = active,
                    onBack = { tool = "workspace" }
                )
                active != null && tool == "live_preview" -> LivePreviewScreen(
                    project = active,
                    onBack = { tool = "workspace" },
                    onOpenCodeEditor = { tool = "code_editor" }
                )
                active != null && tool == "ai_builder" -> AiBuilderScreen(
                    project = active,
                    onBack = { tool = "workspace" },
                    onApplyGeneratedCode = { code ->
                        val i = projects.indexOfFirst { it.id == active.id }
                        if (i != -1) {
                            projects[i] = active.copy(mainCode = code)
                            ProjectStorage.save(context, projects)
                        }
                    },
                    onOpenLivePreview = { tool = "live_preview" },
                    onOpenCodeEditor = { tool = "code_editor" },
                    onOpenCloudBuild = { tool = "cloud_build" }
                )
                active != null && tool == "code_editor" -> CodeEditorScreen(
                    project = active,
                    onBack = { tool = "workspace" },
                    onSaveCode = { k, m ->
                        val i = projects.indexOfFirst { it.id == active.id }
                        if (i != -1) {
                            projects[i] = active.copy(mainCode = k, manifestCode = m)
                            ProjectStorage.save(context, projects)
                        }
                    }
                )
                active != null -> ProjectWorkspaceScreen(
                    project = active,
                    onBack = { activeId = null; tool = "workspace" },
                    onOpenAiBuilder = { tool = "ai_builder" },
                    onOpenLivePreview = { tool = "live_preview" },
                    onOpenCodeEditor = { tool = "code_editor" },
                    onOpenCloudBuild = { tool = "cloud_build" }
                )
                else -> AppFactoryHomeScreen(
                    projects = projects,
                    onCreateProject = { name, cat ->
                        val n = name.trim()
                        val created = FactoryProject(System.currentTimeMillis(), n, cat, defaultKotlinCode(n), defaultManifestCode(n))
                        projects.add(0, created)
                        ProjectStorage.save(context, projects)
                        activeId = created.id
                        tool = "workspace"
                    },
                    onOpenProject = { activeId = it.id; tool = "workspace" },
                    onDeleteProject = { projects.remove(it); ProjectStorage.save(context, projects) }
                )
            }
        }
    }
}

@Composable
fun AppFactoryHomeScreen(
    projects: List<FactoryProject>,
    onCreateProject: (String, String) -> Unit,
    onOpenProject: (FactoryProject) -> Unit,
    onDeleteProject: (FactoryProject) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("تطبيق Android") }

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(PrimaryViolet, AccentCyan))), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("APP FACTORY AI", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text("استوديو بناء التطبيقات والألعاب الذكي", fontSize = 12.sp, color = TextSecondary)
                }
                Surface(color = SurfaceElevated, shape = CircleShape, border = BorderStroke(1.dp, BorderSubtle)) {
                    Text("v0.8", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true }, containerColor = PrimaryViolet, contentColor = Color.White,
                shape = RoundedCornerShape(16.dp), icon = { Icon(Icons.Default.Add, null) },
                text = { Text("مشروع جديد", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Surface(color = SurfaceCard, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                    Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(PrimaryViolet.copy(0.16f), SurfaceCard))).padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("مصنع التطبيقات بين إيديك", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("مدعوم بمحرك Gemini AI الاحترافي لبناء تطبيقات أندرويد متكاملة وتصديرها إلى APK بضغطة زر.", color = TextSecondary, fontSize = 14.sp, lineHeight = 22.sp)
                        Button(onClick = { showCreate = true }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
                            Text("ابدأ مشروعك الأول", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("مشروعاتي", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("${projects.size} مشروع", color = TextSecondary, fontSize = 13.sp)
                }
            }
            if (projects.isEmpty()) {
                item {
                    Surface(color = SurfaceCard, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderSpecial, null, tint = TextSecondary); Spacer(Modifier.width(12.dp))
                            Text("لا توجد مشروعات محفوظة بعد. اضغط على «ابدأ مشروعك الأول» للإنشاء.", color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(projects, key = { it.id }) { p ->
                    Surface(color = SurfaceCard, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.clickable { onOpenProject(p) }) {
                        Row(Modifier.fillMaxWidth().padding(16.dp, 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(PrimaryViolet.copy(0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.FolderSpecial, null, tint = PrimaryViolet)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(p.category, color = AccentCyan, fontSize = 12.sp)
                            }
                            IconButton(onClick = { onDeleteProject(p) }) { Icon(Icons.Default.DeleteOutline, "حذف", tint = TextSecondary) }
                        }
                    }
                }
            }
            item { Text("أدوات الاستوديو", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            item { StudioFeatureCard(Icons.Default.AutoAwesome, PrimaryViolet, "المساعد الذكي (Gemini AI)", "توليد كود احترافي مخصص حسب وصفك الدقيق", "Pro", null) }
            item { StudioFeatureCard(Icons.Default.PhoneAndroid, AccentCyan, "المعاينة الحية (Live Preview)", "شغّل وجرّب تطبيقك مباشرة داخل الاستوديو", "مفعّل", null) }
            item { StudioFeatureCard(Icons.Default.Code, SuccessGreen, "محرر الأكواد الذكي", "تحكم في ملفات Kotlin و XML داخل مشروعاتك", "مفعّل", null) }
            item { StudioFeatureCard(Icons.Default.Build, AmberGold, "البناء السحابي (APK Export)", "تصدير حزمة تثبيت أندرويد بضغطة زر", "مفعّل", null) }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false }, containerColor = SurfaceElevated, titleContentColor = TextPrimary,
            title = { Text("إنشاء مشروع جديد", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المشروع") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = cat == "تطبيق Android", onClick = { cat = "تطبيق Android" }, label = { Text("تطبيق Android") })
                        FilterChip(selected = cat == "لعبة 2D/3D", onClick = { cat = "لعبة 2D/3D" }, label = { Text("لعبة 2D/3D") })
                    }
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = { onCreateProject(name, cat); showCreate = false; name = "" }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)) {
                    Text("إنشاء وفتح", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("إلغاء", color = TextSecondary) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectWorkspaceScreen(project: FactoryProject, onBack: () -> Unit, onOpenAiBuilder: () -> Unit, onOpenLivePreview: () -> Unit, onOpenCodeEditor: () -> Unit, onOpenCloudBuild: () -> Unit) {
    Scaffold(
        containerColor = BgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard, titleContentColor = TextPrimary),
                title = { Column { Text(project.name, fontSize = 18.sp, fontWeight = FontWeight.Bold); Text(project.category, fontSize = 12.sp, color = AccentCyan) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = TextPrimary) } }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Surface(color = SurfaceCard, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("مساحة العمل جاهزة", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("جميع أدوات الذكاء الاصطناعي والمعاينة والتصدير لمشروع «${project.name}» مفعّلة بالكامل:", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
            item { StudioFeatureCard(Icons.Default.AutoAwesome, PrimaryViolet, "المساعد الذكي (Gemini AI)", "اكتب تفاصيل التطبيق بالكامل لبنائه باحترافية", "افتح الآن", onOpenAiBuilder) }
            item { StudioFeatureCard(Icons.Default.PhoneAndroid, AccentCyan, "المعاينة الحية (Live Preview)", "شغّل وجرّب شاشة التطبيق وأزراره مباشرة", "افتح الآن", onOpenLivePreview) }
            item { StudioFeatureCard(Icons.Default.Code, SuccessGreen, "محرر الأكواد (Kotlin / XML)", "استعراض وتعديل ملفات المشروع البرمجية", "افتح الآن", onOpenCodeEditor) }
            item { StudioFeatureCard(Icons.Default.Build, AmberGold, "البناء السحابي (APK Export)", "تصدير حزمة تثبيت أندرويد بضغطة زر", "افتح الآن", onOpenCloudBuild) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiBuilderScreen(project: FactoryProject, onBack: () -> Unit, onApplyGeneratedCode: (String) -> Unit, onOpenLivePreview: () -> Unit, onOpenCodeEditor: () -> Unit, onOpenCloudBuild: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("app_factory_cloud", Context.MODE_PRIVATE) }
    var geminiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var prompt by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf<String?>(null) }
    val presets = listOf(
        "سبحة إلكترونية فخمة بألوان متعددة وزر Reset وإضافة أذكار وحفظ العداد",
        "آلة حاسبة علمية مع سجل عمليات وتغيير الألوان",
        "تطبيق مهام وملاحظات ذكي مع حفظ البيانات"
    )

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard, titleContentColor = TextPrimary),
                title = { Column { Text("المساعد الذكي (Gemini AI)", fontSize = 17.sp, fontWeight = FontWeight.Bold); Text(project.name, fontSize = 12.sp, color = AccentCyan) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = TextPrimary) } }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Surface(color = SurfaceCard, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Key, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("مفتاح Gemini API (اختياري - يُحفظ مرة واحدة)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        OutlinedTextField(
                            value = geminiKey,
                            onValueChange = {
                                geminiKey = it.trim()
                                prefs.edit().putString("gemini_api_key", geminiKey).apply()
                            },
                            label = { Text("AIzaSy... (اتركه فارغاً لاستخدام القوالب المطورة)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item {
                Surface(color = SurfaceCard, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("صف فكرة تطبيقك ومميزاته بالتفصيل", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.forEach { item -> SuggestionChip(onClick = { prompt = item }, label = { Text(item, fontSize = 12.sp) }) }
                        }
                        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("اكتب كل المميزات والألوان والأزرار التي تريدها...") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        Button(
                            enabled = prompt.isNotBlank() && !isGenerating,
                            onClick = {
                                isGenerating = true
                                summary = null
                                scope.launch {
                                    val (s, c) = AiCodeGenerator.generateSmart(project.name, prompt, geminiKey)
                                    onApplyGeneratedCode(c)
                                    isGenerating = false
                                    summary = s
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.5.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("جاري برمجة التطبيق بالذكاء الاصطناعي...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp))
                                Text("توليد الكود الاحترافي وحفظه", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            summary?.let { msg ->
                item {
                    Surface(color = SuccessGreen.copy(0.14f), shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, SuccessGreen.copy(0.5f))) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("تم بناء التطبيق الاحترافي بنجاح!", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(msg, color = TextPrimary, fontSize = 13.sp)
                            Button(onClick = onOpenCloudBuild, colors = ButtonDefaults.buttonColors(containerColor = AmberGold), modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Build, null, modifier = Modifier.size(18.dp), tint = Color.Black); Spacer(Modifier.width(6.dp))
                                Text("تصدير وبناء ملف APK الآن", fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                            OutlinedButton(onClick = onOpenCodeEditor, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Code, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                                Text("مراجعة الكود في المحرر", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeEditorScreen(project: FactoryProject, onBack: () -> Unit, onSaveCode: (String, String) -> Unit) {
    var file by remember { mutableStateOf("MainActivity.kt") }
    var kotlinCode by remember(project.id) { mutableStateOf(project.mainCode) }
    var manifestCode by remember(project.id) { mutableStateOf(project.manifestCode) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard, titleContentColor = TextPrimary),
                title = { Column { Text("محرر الأكواد", fontSize = 17.sp, fontWeight = FontWeight.Bold); Text(project.name, fontSize = 12.sp, color = AccentCyan) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = TextPrimary) } },
                actions = {
                    Button(onClick = { onSaveCode(kotlinCode, manifestCode); saved = true }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen), modifier = Modifier.padding(end = 10.dp)) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("حفظ", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (saved) {
                Surface(color = SuccessGreen.copy(0.16f), shape = RoundedCornerShape(12.dp)) {
                    Text("تم حفظ تعديلات الكود بنجاح", color = SuccessGreen, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().padding(12.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = file == "MainActivity.kt", onClick = { file = "MainActivity.kt" }, label = { Text("MainActivity.kt") })
                FilterChip(selected = file == "AndroidManifest.xml", onClick = { file = "AndroidManifest.xml" }, label = { Text("AndroidManifest.xml") })
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = if (file == "MainActivity.kt") kotlinCode else manifestCode,
                    onValueChange = { saved = false; if (file == "MainActivity.kt") kotlinCode = it else manifestCode = it },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = TextPrimary),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CodeEditorBg, unfocusedContainerColor = CodeEditorBg, focusedBorderColor = PrimaryViolet, unfocusedBorderColor = BorderSubtle)
                )
            }
        }
    }
}

@Composable
private fun StudioFeatureCard(icon: ImageVector, accent: Color, title: String, subtitle: String, badge: String, onClick: (() -> Unit)?) {
    Surface(color = SurfaceCard, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, BorderSubtle), modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(0.15f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            Surface(color = accent.copy(0.14f), shape = RoundedCornerShape(8.dp)) {
                Text(badge, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(9.dp, 4.dp))
            }
        }
    }
}
