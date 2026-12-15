package com.appfactoryai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LivePreviewScreen(
    project: FactoryProject,
    onBack: () -> Unit,
    onOpenCodeEditor: () -> Unit
) {
    val bgDeep = Color(0xFF0B0D14)
    val surfaceCard = Color(0xFF151823)
    val borderSubtle = Color(0xFF2A2F45)
    val primaryViolet = Color(0xFF8B6CFF)
    val accentCyan = Color(0xFF38BDF8)
    val successGreen = Color(0xFF10B981)
    val textPrimary = Color(0xFFF8FAFC)
    val textSecondary = Color(0xFF94A3B8)

    var resetKey by remember { mutableStateOf(0) }
    val code = project.mainCode

    val detectedType = remember(code) {
        when {
            code.contains("تسبيح") || code.contains("سبحان الله") -> "azkar"
            code.contains("الرقم الأول") || code.contains("النتيجة:") -> "calculator"
            code.contains("ساعة ذكية") || code.contains("السلة:") -> "store"
            else -> "custom"
        }
    }

    Scaffold(
        containerColor = bgDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceCard,
                    titleContentColor = textPrimary
                ),
                title = {
                    Column {
                        Text("المعاينة الحية (Live Preview)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(project.name, fontSize = 12.sp, color = accentCyan)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع", tint = textPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { resetKey++ }) {
                        Icon(Icons.Default.Refresh, "إعادة تشغيل المعاينة", tint = accentCyan)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PhoneAndroid, null, tint = successGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("محاكي التشغيل الفوري", color = successGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onOpenCodeEditor) {
                    Icon(Icons.Default.Code, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("عرض الكود", fontSize = 12.sp)
                }
            }

            Surface(
                color = Color(0xFF10131C),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(3.dp, borderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF181C28))
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF334155))
                        )
                    }

                    key(resetKey, project.id, detectedType) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp)
                        ) {
                            when (detectedType) {
                                "azkar" -> PreviewAzkarApp(project.name, primaryViolet, accentCyan, textPrimary, textSecondary)
                                "calculator" -> PreviewCalculatorApp(project.name, primaryViolet, accentCyan, textPrimary)
                                "store" -> PreviewStoreApp(project.name, primaryViolet, successGreen, textPrimary, textSecondary)
                                else -> PreviewCustomApp(project.name, code, primaryViolet, textPrimary, textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewAzkarApp(appName: String, primary: Color, accent: Color, textPrimary: Color, textSecondary: Color) {
    var count by remember { mutableStateOf(0) }
    val azkar = listOf("سبحان الله", "الحمد لله", "الله أكبر", "أستغفر الله العظيم")
    var index by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(appName, color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text(azkar[index], color = textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("$count", color = primary, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
        Text("تسبيحة", color = textSecondary, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { count++ },
            colors = ButtonDefaults.buttonColors(containerColor = primary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("تسبيح +1", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { count = 0; index = (index + 1) % azkar.size },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("الذكر التالي (تصفير)", color = textPrimary)
        }
    }
}

@Composable
private fun PreviewCalculatorApp(appName: String, primary: Color, accent: Color, textPrimary: Color) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(appName, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("الرقم الأول") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = b, onValueChange = { b = it }, label = { Text("الرقم الثاني") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { result = ((a.toDoubleOrNull() ?: 0.0) + (b.toDoubleOrNull() ?: 0.0)).toString() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = primary)) { Text("+") }
            Button(onClick = { result = ((a.toDoubleOrNull() ?: 0.0) - (b.toDoubleOrNull() ?: 0.0)).toString() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = primary)) { Text("-") }
            Button(onClick = { result = ((a.toDoubleOrNull() ?: 0.0) * (b.toDoubleOrNull() ?: 0.0)).toString() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = primary)) { Text("×") }
        }
        Surface(color = Color(0xFF181C28), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text("النتيجة: $result", color = textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun PreviewStoreApp(appName: String, primary: Color, green: Color, textPrimary: Color, textSecondary: Color) {
    var cartCount by remember { mutableStateOf(0) }
    val products = listOf(
        "ساعة ذكية برو" to "1,200 ج.م",
        "سماعة لاسلكية" to "650 ج.م",
        "حقيبة ظهر عصرية" to "480 ج.م"
    )

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(appName, color = textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Surface(color = green.copy(alpha = 0.2f), shape = CircleShape) {
                Text("السلة: $cartCount", color = green, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
            }
        }
        products.forEach { (title, price) ->
            Surface(color = Color(0xFF181C28), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(title, color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(price, color = textSecondary, fontSize = 12.sp)
                    }
                    Button(onClick = { cartCount++ }, colors = ButtonDefaults.buttonColors(containerColor = primary), shape = RoundedCornerShape(10.dp)) {
                        Text("أضف", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewCustomApp(appName: String, code: String, primary: Color, textPrimary: Color, textSecondary: Color) {
    var input by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("التطبيق جاهز للتشغيل") }
    val descLine = remember(code) {
        code.lines().find { it.contains("الوصف:") }?.substringAfter("الوصف:")?.substringBefore("\"")?.trim() ?: "واجهة تطبيق تفاعلية مخصصة"
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(appName, color = textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(descLine, color = textSecondary, fontSize = 13.sp)
        OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("أدخل البيانات هنا") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { status = if (input.isNotBlank()) "تم تنفيذ: $input" else "تم تشغيل الإجراء بنجاح" },
            colors = ButtonDefaults.buttonColors(containerColor = primary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("تشغيل الإجراء", fontWeight = FontWeight.Bold)
        }
        Surface(color = Color(0xFF181C28), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(status, color = textPrimary, fontSize = 15.sp, modifier = Modifier.padding(14.dp))
        }
    }
}
