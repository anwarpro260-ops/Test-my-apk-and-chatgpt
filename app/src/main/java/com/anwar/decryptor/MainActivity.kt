package com.anwar.decryptor

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DecryptorScreen { uri -> contentResolver.openInputStream(uri)?.use { input ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                total += n
                require(total <= 64 * 1024 * 1024) { "الملف أكبر من الحد المسموح: 64 MB" }
                out.write(buffer, 0, n)
            }
            out.toByteArray()
        } ?: error("تعذر فتح الملف") } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DecryptorScreen(readFile: suspend (Uri) -> ByteArray) {
    var fileName by remember { mutableStateOf("لم يتم اختيار ملف") }
    var report by remember { mutableStateOf("اختار ملفاً لبدء التحليل المحلي.") }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var inputText by remember { mutableStateOf("") }
    var textResult by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            progress = 0.15f
            scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) { readFile(uri) }
                    fileName = uri.lastPathSegment ?: "ملف مختار"
                    progress = 0.65f
                    report = withContext(Dispatchers.Default) { FileAnalyzer.analyze(bytes) }
                    progress = 1f
                } catch (e: Exception) {
                    report = "تعذر التحليل: ${e.message ?: "خطأ غير معروف"}"
                } finally { busy = false }
            }
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF2457D6))) {
        Scaffold(topBar = {
            TopAppBar(title = { Text("AI DECRYPTOR CORE") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface))
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("مختبر تحليل الملفات — يعمل دون إنترنت", style = MaterialTheme.typography.titleMedium)
                Text("تحليل محلي للملفات التي تملكها أو لديك إذن بفحصها. لا يشغّل الملفات ولا يتجاوز حماية التطبيقات.")
                Button(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !busy,
                    modifier = Modifier.fillMaxWidth()) { Text("اختيار ملف للتحليل") }
                Text(fileName, style = MaterialTheme.typography.bodySmall)
                if (busy) {
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    Text("جارٍ تحليل الملف…")
                }
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تقرير التحليل", style = MaterialTheme.typography.titleMedium)
                        SelectionContainer { Text(report) }
                    }
                }
                HorizontalDivider()
                Text("تحليل نصوص بسيطة", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = inputText, onValueChange = { inputText = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("ألصق Base64 أو Hex أو نصاً") },
                    minLines = 3)
                Button(onClick = { textResult = FileAnalyzer.decodeText(inputText) },
                    modifier = Modifier.fillMaxWidth()) { Text("تحليل / فك الترميز") }
                if (textResult.isNotBlank()) {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text("النتيجة")
                            SelectionContainer { Text(textResult) }
                        }
                    }
                }
                Text("ملاحظة: التشفير الحديث مثل AES لا يمكن فكّه عملياً بلا المفتاح الصحيح. التحليل يميّز الترميز عن التشفير ولا يضمن استرجاع النص الأصلي.")
            }
        }
    }
}
