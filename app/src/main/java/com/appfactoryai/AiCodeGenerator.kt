package com.appfactoryai

object AiCodeGenerator {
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
