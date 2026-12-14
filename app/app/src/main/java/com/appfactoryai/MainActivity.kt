
package com.appfactoryai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF10111B)
private val Panel = Color(0xFF1B1D2B)
private val Purple = Color(0xFF8B6CFF)
private val Muted = Color(0xFFAAAFC2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppFactoryHome() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFactoryHome() {
    var showCreate by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(primary = Purple)
    ) {
        Scaffold(
            containerColor = Ink,
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showCreate = true },
                    containerColor = Purple,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("مشروع جديد") }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Purple,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                Icons.Default.Apps,
                                null,
                                modifier = Modifier.padding(12.dp).size(28.dp),
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "APP FACTORY AI",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "حوّل أفكارك إلى تطبيقات",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = Panel,
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(
                            Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "مصنع التطبيقات بين إيديك",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "أنشئ تطبيقات أندرويد وألعابًا بمساعدة الذكاء الاصطناعي والتصميم المرئي.",
                                color = Muted,
                                lineHeight = 22.sp
                            )
                            Button(
                                onClick = { showCreate = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Purple
                                )
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(8.dp))
                                Text("ابدأ مشروعك الأول")
                            }
                        }
                    }
                }

                item {
                    Text(
                        "أدوات الاستوديو",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    ToolCard(
                        Icons.Default.Palette,
                        "المصمم المرئي",
                        "صمّم الشاشات بالسحب والإفلات"
                    )
                }

                item {
                    ToolCard(
                        Icons.Default.Code,
                        "محرر الأكواد",
                        "تحكم في ملفات مشروعك البرمجية"
                    )
                }

                item {
                    ToolCard(
                        Icons.Default.Gamepad,
                        "استوديو الألعاب",
                        "ابدأ في بناء ألعاب 2D و3D"
                    )
                }

                item {
                    Surface(
                        color = Panel,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "مشروعاتي",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "لا توجد مشروعات بعد. أنشئ مشروعك الأول للبدء.",
                                color = Muted
                            )
                        }
                    }
                }
            }
        }

        if (showCreate) {
            AlertDialog(
                onDismissRequest = { showCreate = false },
                title = { Text("إنشاء مشروع جديد") },
                text = {
                    OutlinedTextField(
                        value = projectName,
                        onValueChange = { projectName = it },
                        label = { Text("اسم المشروع") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCreate = false
                            projectName = ""
                        }
                    ) {
                        Text("حسنًا")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreate = false }) {
                        Text("إلغاء")
                    }
                }
            )
        }
    }
}

@Composable
private fun ToolCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        color = Panel,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Text("قريبًا", color = Purple, fontSize = 11.sp)
        }
    }
}
