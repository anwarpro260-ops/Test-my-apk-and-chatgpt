package com.anwar.decryptor

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Base64
import java.util.zip.ZipInputStream
import kotlin.math.ln

object FileAnalyzer {
    private data class Signature(val name: String, val bytes: ByteArray)
    private val signatures = listOf(
        Signature("ZIP / APK / JAR", byteArrayOf(0x50,0x4b,0x03,0x04)),
        Signature("ELF / SO executable", byteArrayOf(0x7f,0x45,0x4c,0x46)),
        Signature("GZIP", byteArrayOf(0x1f,0x8b.toByte())),
        Signature("PNG", byteArrayOf(0x89.toByte(),0x50,0x4e,0x47,0x0d,0x0a,0x1a,0x0a)),
        Signature("PDF", "%PDF-".toByteArray()),
        Signature("XZ", byteArrayOf(0xfd.toByte(),0x37,0x7a,0x58,0x5a,0x00)),
        Signature("Zstandard", byteArrayOf(0x28,0xb5.toByte(),0x2f,0xfd.toByte()))
    )

    fun analyze(data: ByteArray): String {
        if (data.isEmpty()) return "الملف فارغ."
        val out = StringBuilder()
        out.append("الحجم: ${data.size} bytes\n")
        out.append("Entropy: ${"%.3f".format(entropy(data))} / 8 bits per byte\n")
        out.append("Chi-square (uniform bytes): ${"%.2f".format(chiSquareUniform(data))}\\n")
        out.append("Index of coincidence: ${"%.5f".format(indexOfCoincidence(data))}\\n")
        out.append("Serial correlation: ${"%.4f".format(serialCorrelation(data))}\\n")
        val sig = signatures.firstOrNull { startsWith(data, it.bytes) }
        out.append("التوقيع: ${sig?.name ?: "غير معروف"}\n")
        out.append("التفسير: ")
        out.append(when {
            sig?.name?.startsWith("ZIP") == true -> "حاوية ZIP؛ قد تكون APK أو JAR."
            sig?.name?.startsWith("ELF") == true -> elfSummary(data)
            sig != null -> "توقيع ملف معروف؛ يلزم فحص البنية للتأكيد."
            entropy(data) > 7.7 -> "بيانات عالية العشوائية: قد تكون مضغوطة أو مشفرة؛ لا يمكن الجزم من الإنتروبيا وحدها."
            else -> "بيانات غير محددة؛ يمكن فحص النصوص والبنية يدوياً."
        }).append("\n")
        if (sig?.name?.startsWith("ZIP") == true) out.append(zipSummary(data))
        val utf = runCatching { data.toString(Charsets.UTF_8) }.getOrNull()
        if (utf != null && utf.count { it == '\uFFFD' } < utf.length / 20.coerceAtLeast(1)) {
            out.append("\nنص UTF-8 محتمل: نعم")
        }
        return out.toString()
    }

    fun decodeText(value: String): String {
        val s = value.trim()
        if (s.isEmpty()) return "أدخل نصاً أولاً."
        val compact = s.replace("\\s".toRegex(), "")
        if (compact.matches(Regex("(?i)([0-9a-f]{2})+"))) {
            val bytes = compact.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            return "تم التعرف على Hex. المحتوى:\n" + bytes.toString(Charsets.UTF_8)
        }
        val b64 = runCatching { Base64.getMimeDecoder().decode(s) }.getOrNull()
        if (b64 != null && b64.isNotEmpty()) return "تم التعرف على Base64. المحتوى:\n" + b64.toString(Charsets.UTF_8)
        return "لم يتم التعرف على Base64 أو Hex. قد يكون نصاً عادياً أو تشفيراً؛ يلزم معرفة الخوارزمية/المفتاح."
    }

    private fun entropy(data: ByteArray): Double {
        val counts = IntArray(256)
        data.forEach { counts[it.toInt() and 255]++ }
        val n = data.size.toDouble()
        return counts.filter { it > 0 }.sumOf { c ->
            val p = c / n
            -p * (ln(p) / ln(2.0))
        }
    }

    private fun chiSquareUniform(data: ByteArray): Double {
        val counts = IntArray(256)
        data.forEach { counts[it.toInt() and 255]++ }
        val expected = data.size / 256.0
        return counts.sumOf { (it - expected) * (it - expected) / expected }
    }

    private fun indexOfCoincidence(data: ByteArray): Double {
        if (data.size < 2) return 0.0
        val counts = LongArray(256)
        data.forEach { counts[it.toInt() and 255]++ }
        val n = data.size.toDouble()
        return counts.sumOf { it.toDouble() * (it - 1).coerceAtLeast(0) } / (n * (n - 1))
    }

    private fun serialCorrelation(data: ByteArray): Double {
        if (data.size < 3) return 0.0
        val mean = data.map { (it.toInt() and 255).toDouble() }.average()
        var numerator = 0.0
        var left = 0.0
        var right = 0.0
        for (i in 0 until data.lastIndex) {
            val a = (data[i].toInt() and 255) - mean
            val b = (data[i + 1].toInt() and 255) - mean
            numerator += a * b
            left += a * a
            right += b * b
        }
        val denominator = kotlin.math.sqrt(left * right)
        return if (denominator == 0.0) 0.0 else numerator / denominator
    }

    private fun startsWith(data: ByteArray, magic: ByteArray): Boolean =
        data.size >= magic.size && magic.indices.all { data[it] == magic[it] }

    private fun elfSummary(data: ByteArray): String {
        if (data.size < 16) return "توقيع ELF موجود لكن الرأس أقصر من الحد الأدنى."
        val cls = data[4].toInt() and 255
        val endian = data[5].toInt() and 255
        val order = if (endian == 2) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
        if (cls !in 1..2 || endian !in 1..2) return "رأس ELF غير صالح أو غير مدعوم."
        val b = ByteBuffer.wrap(data).order(order)
        val machine = if (data.size >= 20) b.getShort(18).toInt() and 0xffff else -1
        return "رأس ELF: ${if (cls == 2) "64-bit" else "32-bit"}، ${if (endian == 2) "Big endian" else "Little endian"}، machine=$machine. لم يتم تشغيل الملف."
    }

    private fun zipSummary(data: ByteArray): String {
        val names = mutableListOf<String>()
        var total = 0L
        return try {
            ZipInputStream(data.inputStream()).use { zip ->
                var e = zip.nextEntry
                var truncated = false
                while (e != null && names.size < 80 && total < 32L * 1024 * 1024) {
                    names += e.name.take(180)
                    val buf = ByteArray(8192)
                    var entryBytes = 0L
                    while (total < 32L * 1024 * 1024 && entryBytes < 4L * 1024 * 1024) {
                        val n = zip.read(buf)
                        if (n <= 0) break
                        total += n
                        entryBytes += n
                    }
                    if (entryBytes >= 4L * 1024 * 1024 || total >= 32L * 1024 * 1024) {
                        truncated = true
                        break
                    }
                    e = zip.nextEntry
                }
                if (e != null) truncated = true
                val suffix = if (truncated) "\nتم إيقاف الفحص عند حد الأمان." else ""
                "\nمحتويات ZIP (حد أقصى 80 مدخلاً، 4MB لكل مدخل، و32MB إجمالاً):\n" + names.joinToString("\n") { "• $it" } + suffix
            }
        } catch (_: Exception) {
            "\nتعذر قراءة محتويات ZIP بأمان؛ قد تكون تالفة أو تستخدم ضغطاً غير مدعوم."
        }
    }
}
