package com.appfactoryai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudBuildScreen(
    project: FactoryProject,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("app_factory_cloud", Context.MODE_PRIVATE) }

    val bgDeep = Color(0xFF0B0D14)
    val surfaceCard = Color(0xFF151823)
    val borderSubtle = Color(0xFF2A2F45)
    val primaryViolet = Color(0xFF8B6CFF)
    val accentCyan = Color(0xFF38BDF8)
    val successGreen = Color(0xFF10B981)
    val amberGold = Color(0xFFF59E0B)
    val textPrimary = Color(0xFFF8FAFC)
    val textSecondary = Color(0xFF94A3B8)

    var token by remember { mutableStateOf(prefs.getString("gh_token", "") ?: "") }
    var owner by remember { mutableStateOf(prefs.getString("gh_owner", "mosalahkh") ?: "mosalahkh") }
    var repo by remember { mutableStateOf(prefs.getString("gh_repo", "APP-FACTORY-EXPORTS") ?: "APP-FACTORY-EXPORTS") }

    var isBuilding by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var statusColor by remember { mutableStateOf(accentCyan) }
    var latestRunUrl by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = bgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surfaceCard, titleContentColor = textPrimary),
                title = {
                    Column {
                        Text("البناء السحابي (APK Export)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(project.name, fontSize = 12.sp, color = amberGold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = textPrimary)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = surfaceCard, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, borderSubtle)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, null, tint = accentCyan, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("إعدادات الربط السحابي (تُحفظ مرة واحدة)", color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    OutlinedTextField(
                        value = token,
                        onValueChange = {
                            token = it.trim()
                            prefs.edit().putString("gh_token", token).apply()
                        },
                        label = { Text("رمز الأمان (GitHub Token: ghp_...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = owner,
                            onValueChange = {
                                owner = it.trim()
                                prefs.edit().putString("gh_owner", owner).apply()
                            },
                            label = { Text("اسم المستخدم") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = repo,
                            onValueChange = {
                                repo = it.trim()
                                prefs.edit().putString("gh_repo", repo).apply()
                            },
                            label = { Text("مستودع التصدير") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }

            Surface(color = surfaceCard, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, borderSubtle)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("تصدير وبناء ملف APK حقيقي", color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "سيتم رفع كود مشروع «${project.name}» تلقائياً وتشغيل خادم البناء السحابي لإنتاج حزمة تثبيت أندرويد جاهزة.",
                        color = textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                    Button(
                        enabled = token.isNotBlank() && !isBuilding,
                        onClick = {
                            isBuilding = true
                            statusColor = accentCyan
                            statusText = "جاري تجهيز ورفع ملفات المشروع إلى السحابة..."
                            scope.launch {
                                val result = CloudBuilderEngine.pushAndBuild(owner, repo, token, project)
                                isBuilding = false
                                if (result.first) {
                                    statusColor = successGreen
                                    statusText = result.second
                                    latestRunUrl = "https://github.com/$owner/$repo/actions"
                                } else {
                                    statusColor = Color(0xFFEF4444)
                                    statusText = result.second
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = amberGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (isBuilding) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black, strokeWidth = 2.5.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("جاري الرفع والبناء...", color = Color.Black, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Build, null, tint = Color.Black)
                            Spacer(Modifier.width(8.dp))
                            Text("بناء وتصدير APK الآن", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    if (token.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    statusColor = accentCyan
                                    statusText = "جاري فحص حالة آخر بناء..."
                                    val check = CloudBuilderEngine.checkLatestBuild(owner, repo, token)
                                    statusColor = check.first
                                    statusText = check.second
                                    latestRunUrl = check.third
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تحديث حالة البناء والتحقق من الجاهزية")
                        }
                    }
                }
            }

            statusText?.let { msg ->
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = statusColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("حالة البناء السحابي", color = statusColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Text(msg, color = textPrimary, fontSize = 13.sp, lineHeight = 20.sp)

                        latestRunUrl?.let { url ->
                            Button(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryViolet),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("فتح صفحة تحميل الـ APK الجاهز", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private object CloudBuilderEngine {
    suspend fun pushAndBuild(owner: String, repo: String, token: String, project: FactoryProject): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            try {
                val safeName = project.name.replace("\"", "'")
                val manifestWithLauncher = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="$safeName" android:supportsRtl="true" android:theme="@android:style/Theme.Material.NoActionBar">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
                """.trimIndent()

                val files = mapOf(
                    "gradle.properties" to "org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\nkotlin.code.style=official\nandroid.nonTransitiveRClass=true",
                    "settings.gradle" to "pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }\ndependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }\nrootProject.name = \"GeneratedApp\"\ninclude ':app'",
                    "build.gradle" to "plugins { id 'com.android.application' version '8.5.2' apply false; id 'org.jetbrains.kotlin.android' version '1.9.24' apply false }",
                    "app/build.gradle" to "plugins { id 'com.android.application'; id 'org.jetbrains.kotlin.android' }\nandroid { namespace 'com.generated.app'; compileSdk 34; defaultConfig { applicationId \"com.generated.app\"; minSdk 24; targetSdk 34; versionCode 1; versionName \"1.0\" }; compileOptions { sourceCompatibility JavaVersion.VERSION_17; targetCompatibility JavaVersion.VERSION_17 }; kotlinOptions { jvmTarget = '17' }; buildFeatures { compose true }; composeOptions { kotlinCompilerExtensionVersion '1.5.14' } }\ndependencies { implementation platform('androidx.compose:compose-bom:2024.06.00'); implementation 'androidx.activity:activity-compose:1.9.0'; implementation 'androidx.compose.ui:ui'; implementation 'androidx.compose.material3:material3' }",
                    "app/src/main/AndroidManifest.xml" to manifestWithLauncher,
                    "app/src/main/java/com/generated/app/MainActivity.kt" to project.mainCode,
                    ".github/workflows/build.yml" to "name: Build Exported APK\non:\n  workflow_dispatch:\n  push:\n    branches: [ \"main\" ]\njobs:\n  build:\n    runs-on: ubuntu-latest\n    steps:\n      - uses: actions/checkout@v4\n      - uses: actions/setup-java@v4\n        with:\n          distribution: temurin\n          java-version: '17'\n      - uses: android-actions/setup-android@v4\n      - uses: gradle/actions/setup-gradle@v4\n        with:\n          gradle-version: '8.9'\n      - run: gradle assembleDebug\n      - uses: actions/upload-artifact@v4\n        with:\n          name: Exported-App-APK\n          path: app/build/outputs/apk/debug/app-debug.apk"
                )

                for ((path, content) in files) {
                    val ok = uploadFile(owner, repo, token, path, content)
                    if (!ok.first) return@withContext false to "فشل رفع الملف ($path): ${ok.second}"
                }
                true to "تم رفع مشروع «${project.name}» وتشغيل البناء السحابي بنجاح! انتظر دقيقتين ثم اضغط «تحديث حالة البناء» أو افتح صفحة التحميل بالأسفل."
            } catch (e: Exception) {
                false to "حدث خطأ في الاتصال: ${e.localizedMessage ?: "تأكد من الإنترنت ورمز الأمان"}"
            }
        }

    private fun uploadFile(owner: String, repo: String, token: String, path: String, content: String): Pair<Boolean, String> {
        val apiUrl = "https://api.github.com/repos/$owner/$repo/contents/$path"
        var existingSha: String? = null

        val getConn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
        }
        if (getConn.responseCode == 200) {
            val body = getConn.inputStream.bufferedReader().readText()
            existingSha = JSONObject(body).optString("sha", null)
        }
        getConn.disconnect()

        val encoded = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val payload = JSONObject().apply {
            put("message", "Update $path via APP FACTORY AI")
            put("content", encoded)
            if (!existingSha.isNullOrEmpty()) put("sha", existingSha)
        }

        val putConn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        putConn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val code = putConn.responseCode
        val err = if (code !in 200..299) putConn.errorStream?.bufferedReader()?.readText() ?: "HTTP $code" else ""
        putConn.disconnect()
        return (code in 200..299) to err
    }

    suspend fun checkLatestBuild(owner: String, repo: String, token: String): Triple<Color, String, String> =
        withContext(Dispatchers.IO) {
            val fallbackUrl = "https://github.com/$owner/$repo/actions"
            try {
                val url = "https://api.github.com/repos/$owner/$repo/actions/runs?per_page=1"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Accept", "application/vnd.github+json")
                }
                if (conn.responseCode == 200) {
                    val json = JSONObject(conn.inputStream.bufferedReader().readText())
                    val runs = json.getJSONArray("workflow_runs")
                    if (runs.length() > 0) {
                        val run = runs.getJSONObject(0)
                        val status = run.optString("status")
                        val conclusion = run.optString("conclusion")
                        val htmlUrl = run.optString("html_url", fallbackUrl)
                        conn.disconnect()
                        return@withContext when {
                            status != "completed" -> Triple(Color(0xFF38BDF8), "البناء السحابي جاري الآن على الخادم ⏳... انتظر دقيقة واضغط تحديث مرة أخرى.", htmlUrl)
                            conclusion == "success" -> Triple(Color(0xFF10B981), "اكتمل بناء الـ APK بنجاح ✅! اضغط على الزر بالأسفل لفتح صفحة التحميل وتنزيل التطبيق على هاتفك.", htmlUrl)
                            else -> Triple(Color(0xFFEF4444), "توقف البناء بحالة: $conclusion. افتح الرابط بالأسفل لمراجعة التفاصيل.", htmlUrl)
                        }
                    }
                }
                conn.disconnect()
                Triple(Color(0xFF38BDF8), "لا توجد عمليات بناء مسجلة بعد. اضغط «بناء وتصدير APK الآن» للبدء.", fallbackUrl)
            } catch (e: Exception) {
                Triple(Color(0xFFEF4444), "تعذر التحقق من الحالة: ${e.localizedMessage}", fallbackUrl)
            }
        }
}
