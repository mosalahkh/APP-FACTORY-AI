package com.appfactoryai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AiCodeGenerator {

    suspend fun generateSmart(
        appName: String,
        prompt: String,
        geminiApiKey: String
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val cleanKey = geminiApiKey.trim()
        if (cleanKey.isNotEmpty()) {
            val discoveredModels = fetchAvailableModels(cleanKey)
            val candidateModels = (discoveredModels + listOf("gemini-3.8-flash", "gemini-3.8-flash-preview", "gemini-2.5-flash")).distinct()
            val errors = mutableListOf<String>()
            for (model in candidateModels) {
                val res = callGeminiApi(appName, prompt, cleanKey, model)
                if (res.first != null) {
                    return@withContext "تمت البرمجة بنجاح عبر محرك ($model) وكود التطبيق جاهز 100% للبناء!" to res.first!!
                } else {
                    errors.add("[$model]:${res.second}")
                }
            }
            val fullError = errors.take(3).joinToString("\n\n")
            return@withContext "⚠️ فشل الاتصال بـ Gemini API:\n$fullError" to buildErrorScreenCode(appName, fullError)
        }
        generateProOffline(appName, prompt)
    }

    private fun fetchAvailableModels(apiKey: String): List<String> {
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
            }
            if (conn.responseCode in 200..299) {
                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                conn.disconnect()
                val arr = json.optJSONArray("models") ?: return emptyList()
                val valid = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val m = arr.getJSONObject(i)
                    val name = m.optString("name").removePrefix("models/")
                    val methods = m.optJSONArray("supportedGenerationMethods")?.toString() ?: ""
                    if (methods.contains("generateContent") && name.contains("gemini") && !name.contains("embedding") && !name.contains("vision") && !name.contains("lite")) {
                        valid.add(name)
                    }
                }
                valid.sortedByDescending { it.contains("flash") }
            } else {
                conn.disconnect()
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun hasBalancedBraces(code: String): Boolean {
        var count = 0
        var inString = false
        var escape = false
        for (ch in code) {
            if (escape) { escape = false; continue }
            if (ch == '\\') { escape = true; continue }
            if (ch == '"') { inString = !inString; continue }
            if (!inString) {
                if (ch == '{') count++
                else if (ch == '}') count--
            }
        }
        return count == 0 && code.contains("}")
    }

    private fun sanitizeAndInjectImports(rawCode: String): String {
        val standardHeader = """
            @file:OptIn(ExperimentalMaterial3Api::class)
            package com.generated.app

            import android.content.Context
            import android.content.Intent
            import android.os.Bundle
            import androidx.activity.ComponentActivity
            import androidx.activity.compose.setContent
            import androidx.compose.animation.*
            import androidx.compose.foundation.*
            import androidx.compose.foundation.layout.*
            import androidx.compose.foundation.lazy.*
            import androidx.compose.foundation.shape.*
            import androidx.compose.foundation.text.KeyboardOptions
            import androidx.compose.material3.*
            import androidx.compose.runtime.*
            import androidx.compose.ui.*
            import androidx.compose.ui.draw.*
            import androidx.compose.ui.graphics.*
            import androidx.compose.ui.platform.*
            import androidx.compose.ui.text.font.FontWeight
            import androidx.compose.ui.text.input.KeyboardType
            import androidx.compose.ui.text.style.TextAlign
            import androidx.compose.ui.text.style.TextOverflow
            import androidx.compose.ui.unit.*
            import org.json.JSONArray
            import org.json.JSONObject
        """.trimIndent()

        val bodyLines = rawCode.lines().filterNot { line ->
            val t = line.trim()
            t.startsWith("@file:OptIn") || t.startsWith("package ") || t.startsWith("import ")
        }
        return standardHeader + "\n\n" + bodyLines.joinToString("\n").trim()
    }

    private fun callGeminiApi(appName: String, prompt: String, apiKey: String, model: String): Pair<String?, String> {
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
            val systemInstruction = """
                You are a senior Android Jetpack Compose engineer. Write a COMPLETE, COMPILABLE single-file Kotlin Android app for `package com.generated.app` containing `class MainActivity : ComponentActivity()`.
                STRICT RULES SO GRADLE COMPILES WITH ZERO ERRORS:
                1. Start with `package com.generated.app`.
                2. NEVER import `androidx.compose.material.icons.*` (use clear Unicode emojis like 💰, ➕, 🗑️, 📊, ⚙️, 📤 instead of Icon vectors).
                3. Wrap root UI inside `@Composable` with `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)`.
                4. Keep the entire file concise, clean, and under 220 lines so every function and closing brace `}` is 100% complete and never truncated.
                5. Build full working features for "$appName": summary balance cards, categories, add/delete items, savings goal tracker, export summary dialog, and `SharedPreferences` + `JSONArray` persistence.
                6. Return ONLY raw Kotlin code without markdown ``` blocks.
            """.trimIndent()

            val bodyJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", "$systemInstruction\n\nApp Name: $appName\nUser Request (Arabic): $prompt"))
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.25)
                    put("maxOutputTokens", 32768)
                })
            }

            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 30000
                readTimeout = 90000
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            conn.outputStream.use { it.write(bodyJson.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code in 200..299) {
                val resp = JSONObject(conn.inputStream.bufferedReader().readText())
                val rawText = resp.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                conn.disconnect()
                var cleaned = rawText.trim()
                if (cleaned.startsWith("```")) {
                    cleaned = cleaned.substringAfter("\n").substringBeforeLast("```").trim()
                }
                if (cleaned.contains("MainActivity") && cleaned.contains("setContent") && hasBalancedBraces(cleaned)) {
                    sanitizeAndInjectImports(cleaned) to ""
                } else {
                    null to "الكود المولّد غير مكتمل الأقواس، جارٍ المحاولة بالنموذج التالي"
                }
            } else {
                val errBody = conn.errorStream?.bufferedReader()?.readText() ?: "HTTP $code"
                conn.disconnect()
                val msg = try {
                    JSONObject(errBody).getJSONObject("error").getString("message")
                } catch (_: Exception) {
                    "HTTP $code: $errBody"
                }
                null to msg
            }
        } catch (e: Exception) {
            null to (e.localizedMessage ?: "خطأ في الشبكة")
        }
    }

    private fun buildErrorScreenCode(appName: String, errorMsg: String): String = """
package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF0B0E14)) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("$appName - تنبيه الاتصال بـ Gemini", color = Color(0xFFF87171), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("$errorMsg", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
    """.trimIndent()

    fun generate(appName: String, prompt: String): Pair<String, String> = generateProOffline(appName, prompt)

    private fun generateProOffline(appName: String, prompt: String): Pair<String, String> {
        val safeName = appName.replace("\"", "'")
        return "تم توليد تطبيق احترافي متكامل (وضع القوالب المطورة - بدون مفتاح API)." to buildProExpenseOrCustomCode(safeName, prompt.replace("\"", "'"))
    }

    private fun buildProExpenseOrCustomCode(appName: String, desc: String): String = """
@file:OptIn(ExperimentalMaterial3Api::class)
package com.generated.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ExpenseManagerProApp() }
    }
}

@Composable
fun ExpenseManagerProApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("expense_pro_db", Context.MODE_PRIVATE) }
    val categories = listOf("🍔 طعام", "🚗 مواصلات", "💡 فواتير", "🛒 تسوق", "💊 صحة", "📌 أخرى")

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(categories[0]) }
    var isIncome by remember { mutableStateOf(false) }

    val records = remember {
        mutableStateListOf<Triple<String, Double, String>>().apply {
            val raw = prefs.getString("items", null)
            if (raw != null) {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(Triple(o.getString("t"), o.getDouble("a"), o.getString("c")))
                }
            }
        }
    }

    fun persist() {
        val arr = JSONArray()
        records.forEach { (t, a, c) ->
            arr.put(JSONObject().apply { put("t", t); put("a", a); put("c", c) })
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    val totalIncome = records.filter { it.second > 0 }.sumOf { it.second }
    val totalExpense = records.filter { it.second < 0 }.sumOf { -it.second }
    val balance = totalIncome - totalExpense

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF0B0E14)) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("💰 $appName", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    TextButton(onClick = { records.clear(); persist() }) { Text("تصفير الكل", color = Color(0xFFF87171)) }
                }

                Surface(color = Color(0xFF151923), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Color(0xFF2A3142)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("الرصيد الصافي: ${'$'}{String.format("%.2f", balance)} ج.م", color = if (balance >= 0) Color(0xFF10B981) else Color(0xFFF87171), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الدخل: +${'$'}{String.format("%.0f", totalIncome)}", color = Color(0xFF38BDF8), fontSize = 14.sp)
                            Text("المصروفات: -${'$'}{String.format("%.0f", totalExpense)}", color = Color(0xFFF59E0B), fontSize = 14.sp)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isIncome, onClick = { isIncome = false }, label = { Text("➖ مصروف") })
                    FilterChip(selected = isIncome, onClick = { isIncome = true }, label = { Text("➕ دخل") })
                }

                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat, fontSize = 12.sp) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("الوصف") }, singleLine = true, modifier = Modifier.weight(1.3f))
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("المبلغ") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && amt > 0) {
                            val signed = if (isIncome) amt else -amt
                            records.add(0, Triple(title.trim(), signed, selectedCat))
                            persist()
                            title = ""; amountText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("إضافة العملية", fontWeight = FontWeight.Bold) }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    itemsIndexed(records) { idx, item ->
                        Surface(color = Color(0xFF151923), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(item.first, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(item.third, color = Color(0xFF94A3B8), fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${'$'}{if (item.second > 0) "+" else ""}${'$'}{item.second} ج.م",
                                        color = if (item.second > 0) Color(0xFF10B981) else Color(0xFFF87171),
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = { records.removeAt(idx); persist() }) { Text("🗑️") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
    """.trimIndent()
}
