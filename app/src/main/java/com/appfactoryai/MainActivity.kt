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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Palette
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
        setContent {
            Text("مرحباً بك في تطبيق: $appName")
        }
    }
}
""".trimIndent()

private fun defaultManifestCode(appName: String): String = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:label="$appName"
        android:supportsRtl="true">
        <activity
            android:name=".MainActivity"
            android:exported="true" />
    </application>
</manifest>
""".trimIndent()

private object AiCodeGenerator {
    fun generate(appName: String, prompt: String): Pair<String, String> {
        val p = prompt.trim()
        return when {
            p.contains("أذكار") || p.contains("تسبيح") || p.contains("سبحة") -> {
                val summary = "تم توليد تطبيق أذكار وسبحة إلكترونية تفاعلية مع عدّاد تسبيح وزر تصفير وتبديل الأذكار."
                val code = """
package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var count by remember { mutableStateOf(0) }
            val azkar = listOf("سبحان الله", "الحمد لله", "الله أكبر", "أستغفر الله")
            var index by remember { mutableStateOf(0) }

            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("$appName", fontSize = 22.sp)
                Spacer(Modifier.height(16.dp))
                Text(azkar[index], fontSize = 28.sp)
                Spacer(Modifier.height(12.dp))
                Text("العدد: ${'$'}count", fontSize = 36.sp)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { count++ }) { Text("تسبيح +1") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    count = 0
                    index = (index + 1) % azkar.size
                }) { Text("الذكر التالي") }
            }
        }
    }
}
                """.trimIndent()
                summary to code
            }
            p.contains("حاسبة") || p.contains("حساب") -> {
                val summary = "تم توليد تطبيق آلة حاسبة ذكية تدعم الجمع والطرح والضرب والقسمة مع شاشة عرض فورية."
                val code = """
package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var a by remember { mutableStateOf("") }
            var b by remember { mutableStateOf("") }
            var result by remember { mutableStateOf("0") }

            Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("$appName", fontSize = 22.sp)
                OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("الرقم الأول") })
                OutlinedTextField(value = b, onValueChange = { b = it }, label = { Text("الرقم الثاني") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { result = ((a.toDoubleOrNull() ?: 0.0) + (b.toDoubleOrNull() ?: 0.0)).toString() }) { Text("+") }
                    Button(onClick = { result = ((a.toDoubleOrNull() ?: 0.0) - (b.toDoubleOrNull() ?: 0.0)).toString() }) { Text("-") }
                    Button(onClick = { result = ((a.toDoubleOrNull() ?: 0.0) * (b.toDoubleOrNull() ?: 0.0)).toString() }) { Text("×") }
                }
                Text("النتيجة: ${'$'}result", fontSize = 24.sp)
            }
        }
    }
}
                """.trimIndent()
                summary to code
            }
            p.contains("متجر") || p.contains("تسوق") || p.contains("منتجات") -> {
                val summary = "تم توليد واجهة متجر إلكتروني تضم قائمة المنتجات، الأسعار، وسلة مشتريات تفاعلية."
                val code = """
package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var cartCount by remember { mutableStateOf(0) }
            val products = listOf("ساعة ذكية - 1200 ج.م", "سماعة لاسلكية - 650 ج.م", "حقيبة ظهر - 480 ج.م")

            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("$appName (السلة: ${'$'}cartCount)", fontSize = 22.sp)
                Spacer(Modifier.height(16.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(products) { item ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item)
                                Button(onClick = { cartCount++ }) { Text("أضف") }
                            }
                        }
                    }
                }
            }
        }
    }
}
                """.trimIndent()
                summary to code
            }
            else -> {
                val safePrompt = p.replace("\"", "'")
                val summary = "تم بناء هيكل تطبيق «$appName» مخصص بناءً على وصفك مع شاشة تفاعلية جاهزة للتشغيل."
                val code = """
package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var userInput by remember { mutableStateOf("") }
            var status by remember { mutableStateOf("جاهز للعمل") }

            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("$appName", fontSize = 24.sp)
                Text("الوصف: $safePrompt")
                OutlinedTextField(
                    value = userInput,
                    onValueChange = { userInput = it },
                    label = { Text("أدخل البيانات هنا") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { status = "تم تنفيذ: ${'$'}userInput" }) {
                    Text("تشغيل الإجراء")
                }
                Text(status, fontSize = 18.sp)
            }
        }
    }
}
                """.trimIndent()
                summary to code
            }
        }
    }
}

private object ProjectStorage {
    private const val PREFS_NAME = "app_factory_storage"
    private const val KEY_PROJECTS = "saved_projects_v1"

    fun load(context: Context): List<FactoryProject> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PROJECTS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<FactoryProject>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.getString("name")
                result.add(
                    FactoryProject(
                        id = obj.getLong("id"),
                        name = name,
                        category = obj.getString("category"),
                        mainCode = obj.optString("mainCode", "").ifEmpty { defaultKotlinCode(name) },
                        manifestCode = obj.optString("manifestCode", "").ifEmpty { defaultManifestCode(name) }
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, projects: List<FactoryProject>) {
        val array = JSONArray()
        for (p in projects) {
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("category", p.category)
            obj.put("mainCode", p.mainCode)
            obj.put("manifestCode", p.manifestCode)
            array.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PROJECTS, array.toString())
            .apply()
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
    val projects = remember {
        mutableStateListOf<FactoryProject>().apply {
            addAll(ProjectStorage.load(context))
        }
    }
    var activeProjectId by remember { mutableStateOf<Long?>(null) }
    var activeTool by remember { mutableStateOf("workspace") }

    val activeProject = projects.find { it.id == activeProjectId }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = PrimaryViolet,
                secondary = AccentCyan,
                background = BgDeep,
                surface = SurfaceCard,
                onPrimary = Color.White,
                onBackground = TextPrimary,
                onSurface = TextPrimary
            )
        ) {
            if (activeProject != null && activeTool == "ai_builder") {
                AiBuilderScreen(
                    project = activeProject,
                    onBack = { activeTool = "workspace" },
                    onApplyGeneratedCode = { generatedKotlin ->
                        val index = projects.indexOfFirst { it.id == activeProject.id }
                        if (index != -1) {
                            projects[index] = activeProject.copy(mainCode = generatedKotlin)
                            ProjectStorage.save(context, projects)
                        }
                    },
                    onOpenCodeEditor = { activeTool = "code_editor" }
                )
            } else if (activeProject != null && activeTool == "code_editor") {
                CodeEditorScreen(
                    project = activeProject,
                    onBack = { activeTool = "workspace" },
                    onSaveCode = { updatedKotlin, updatedManifest ->
                        val index = projects.indexOfFirst { it.id == activeProject.id }
                        if (index != -1) {
                            projects[index] = activeProject.copy(
                                mainCode = updatedKotlin,
                                manifestCode = updatedManifest
                            )
                            ProjectStorage.save(context, projects)
                        }
                    }
                )
            } else if (activeProject != null) {
                ProjectWorkspaceScreen(
                    project = activeProject,
                    onBack = {
                        activeProjectId = null
                        activeTool = "workspace"
                    },
                    onOpenAiBuilder = { activeTool = "ai_builder" },
                    onOpenCodeEditor = { activeTool = "code_editor" }
                )
            } else {
                AppFactoryHomeScreen(
                    projects = projects,
                    onCreateProject = { name, category ->
                        val cleanName = name.trim()
                        val created = FactoryProject(
                            id = System.currentTimeMillis(),
                            name = cleanName,
                            category = category,
                            mainCode = defaultKotlinCode(cleanName),
                            manifestCode = defaultManifestCode(cleanName)
                        )
                        projects.add(0, created)
                        ProjectStorage.save(context, projects)
                        activeProjectId = created.id
                        activeTool = "workspace"
                    },
                    onOpenProject = {
                        activeProjectId = it.id
                        activeTool = "workspace"
                    },
                    onDeleteProject = {
                        projects.remove(it)
                        ProjectStorage.save(context, projects)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFactoryHomeScreen(
    projects: List<FactoryProject>,
    onCreateProject: (String, String) -> Unit,
    onOpenProject: (FactoryProject) -> Unit,
    onDeleteProject: (FactoryProject) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("تطبيق Android") }

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.linearGradient(listOf(PrimaryViolet, AccentCyan))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "APP FACTORY AI",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "استوديو بناء التطبيقات والألعاب الذكي",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = SurfaceElevated,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = "v0.5",
                        color = AccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PrimaryViolet,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = {
                    Text(
                        text = "مشروع جديد",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        PrimaryViolet.copy(alpha = 0.16f),
                                        SurfaceCard
                                    )
                                )
                            )
                            .padding(22.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "مصنع التطبيقات بين إيديك",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 30.sp
                        )
                        Text(
                            text = "حوّل فكرتك إلى تطبيق أندرويد متكامل أو لعبة تفاعلية باستخدام الذكاء الاصطناعي والمحرر المرئي.",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ابدأ مشروعك الأول",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "مشروعاتي",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${projects.size} مشروع",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderSpecial,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "لا توجد مشروعات محفوظة بعد. اضغط على «ابدأ مشروعك الأول» للإنشاء.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            } else {
                items(projects, key = { it.id }) { project ->
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.clickable { onOpenProject(project) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PrimaryViolet.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderSpecial,
                                    contentDescription = null,
                                    tint = PrimaryViolet,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = project.name,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = project.category,
                                    color = AccentCyan,
                                    fontSize = 12.sp
                                )
                            }
                            IconButton(onClick = { onDeleteProject(project) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "حذف المشروع",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "أدوات الاستوديو",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.AutoAwesome,
                    accent = PrimaryViolet,
                    title = "المساعد الذكي (AI Builder)",
                    subtitle = "اكتب فكرة التطبيق بالعربية لتوليد الكود تلقائياً",
                    badge = "مفعّل",
                    onClick = null
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.Code,
                    accent = SuccessGreen,
                    title = "محرر الأكواد الذكي",
                    subtitle = "تحكم في ملفات Kotlin و XML داخل مشروعاتك",
                    badge = "مفعّل",
                    onClick = null
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.Palette,
                    accent = AccentCyan,
                    title = "المصمم المرئي",
                    subtitle = "صمّم واجهات التطبيق بالسحب والإفلات",
                    badge = "قريبًا",
                    onClick = null
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.Gamepad,
                    accent = Color(0xFFF59E0B),
                    title = "استوديو الألعاب",
                    subtitle = "بناء ألعاب 2D و 3D تفاعلية",
                    badge = "قريبًا",
                    onClick = null
                )
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = SurfaceElevated,
            titleContentColor = TextPrimary,
            title = {
                Text(
                    text = "إنشاء مشروع جديد",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = projectName,
                        onValueChange = { projectName = it },
                        label = { Text("اسم المشروع (مثال: متجري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(
                        text = "نوع المشروع:",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedCategory == "تطبيق Android",
                            onClick = { selectedCategory = "تطبيق Android" },
                            label = { Text("تطبيق Android") }
                        )
                        FilterChip(
                            selected = selectedCategory == "لعبة 2D/3D",
                            onClick = { selectedCategory = "لعبة 2D/3D" },
                            label = { Text("لعبة 2D/3D") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = projectName.isNotBlank(),
                    onClick = {
                        onCreateProject(projectName, selectedCategory)
                        showCreateDialog = false
                        projectName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)
                ) {
                    Text("إنشاء وفتح", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectWorkspaceScreen(
    project: FactoryProject,
    onBack: () -> Unit,
    onOpenAiBuilder: () -> Unit,
    onOpenCodeEditor: () -> Unit
) {
    Scaffold(
        containerColor = BgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = project.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = project.category,
                            fontSize = 12.sp,
                            color = AccentCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "العودة للرئيسية",
                            tint = TextPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "مساحة العمل جاهزة",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "ابدأ بالمساعد الذكي لكتابة فكرة مشروع «${project.name}» وسيقوم بتوليد الأكواد تلقائياً:",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.AutoAwesome,
                    accent = PrimaryViolet,
                    title = "المساعد الذكي (AI Builder)",
                    subtitle = "اكتب وصف التطبيق ليقوم الذكاء الاصطناعي ببنائه",
                    badge = "افتح الآن",
                    onClick = onOpenAiBuilder
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.Code,
                    accent = SuccessGreen,
                    title = "محرر الأكواد (Kotlin / XML)",
                    subtitle = "استعراض وتعديل ملفات المشروع البرمجية",
                    badge = "افتح الآن",
                    onClick = onOpenCodeEditor
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.Palette,
                    accent = AccentCyan,
                    title = "المصمم المرئي (Drag & Drop)",
                    subtitle = "ترتيب العناصر والأزرار والشاشات بصرياً",
                    badge = "قريبًا",
                    onClick = null
                )
            }

            item {
                StudioFeatureCard(
                    icon = Icons.Default.Build,
                    accent = Color(0xFFF59E0B),
                    title = "البناء السحابي (APK / AAB)",
                    subtitle = "تصدير حزمة تثبيت أندرويد مباشرة",
                    badge = "قريبًا",
                    onClick = null
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiBuilderScreen(
    project: FactoryProject,
    onBack: () -> Unit,
    onApplyGeneratedCode: (String) -> Unit,
    onOpenCodeEditor: () -> Unit
) {
    var promptText by remember { mutableStateOf("") }
    var generationSummary by remember { mutableStateOf<String?>(null) }
    val presets = listOf(
        "تطبيق أذكار وتسبيح بعدّاد",
        "آلة حاسبة ذكية",
        "متجر إلكتروني لعرض المنتجات"
    )

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = "المساعد الذكي (AI Builder)",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = project.name,
                            fontSize = 12.sp,
                            color = AccentCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "رجوع",
                            tint = TextPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "صف فكرة تطبيقك بالعربية",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "اكتب ما تريده أو اختر أحد القوالب السريعة بالأسفل وسيقوم المحرك بكتابة كود Kotlin وحفظه في مشروعك فوراً:",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { preset ->
                                SuggestionChip(
                                    onClick = { promptText = preset },
                                    label = { Text(preset, fontSize = 12.sp) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            label = { Text("اكتب وصف التطبيق هنا...") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            enabled = promptText.isNotBlank(),
                            onClick = {
                                val (summary, code) = AiCodeGenerator.generate(project.name, promptText)
                                onApplyGeneratedCode(code)
                                generationSummary = summary
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "توليد الكود وحفظه في المشروع",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            generationSummary?.let { summary ->
                item {
                    Surface(
                        color = SuccessGreen.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "تم توليد التطبيق بنجاح!",
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = summary,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                            Button(
                                onClick = onOpenCodeEditor,
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("معاينة الكود المولّد في المحرر", fontWeight = FontWeight.Bold)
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
fun CodeEditorScreen(
    project: FactoryProject,
    onBack: () -> Unit,
    onSaveCode: (String, String) -> Unit
) {
    var selectedFile by remember { mutableStateOf("MainActivity.kt") }
    var kotlinText by remember(project.id) { mutableStateOf(project.mainCode) }
    var manifestText by remember(project.id) { mutableStateOf(project.manifestCode) }
    var savedMessage by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = "محرر الأكواد",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = project.name,
                            fontSize = 12.sp,
                            color = AccentCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "رجوع",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSaveCode(kotlinText, manifestText)
                            savedMessage = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("حفظ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (savedMessage) {
                Surface(
                    color = SuccessGreen.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "تم حفظ تعديلات الكود في ذاكرة الهاتف بنجاح",
                            color = SuccessGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { savedMessage = false }) {
                            Text("إخفاء", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = selectedFile == "MainActivity.kt",
                    onClick = { selectedFile = "MainActivity.kt" },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("MainActivity.kt", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = selectedFile == "AndroidManifest.xml",
                    onClick = { selectedFile = "AndroidManifest.xml" },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("AndroidManifest.xml", fontSize = 12.sp) }
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = if (selectedFile == "MainActivity.kt") kotlinText else manifestText,
                    onValueChange = { newValue ->
                        savedMessage = false
                        if (selectedFile == "MainActivity.kt") {
                            kotlinText = newValue
                        } else {
                            manifestText = newValue
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = TextPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CodeEditorBg,
                        unfoc
