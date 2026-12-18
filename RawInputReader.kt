package com.bongocat.mobile

import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import kotlin.concurrent.thread

/**
 * Đọc trực tiếp /dev/input/event* → KHÔNG bị ảnh hưởng bởi app foreground.
 * Bắt được:
 *   - Chuột ảo của GG Mouse Pro 3 (kể cả khi ẩn cursor)
 *   - Chuột/Bàn phím OTG qua hub USB
 *   - Bàn phím onscreen (một số keyboard có thể không xuất hiện event, khi đó dùng Accessibility)
 */
class RawInputReader(
    private val onKey: (Int) -> Unit,
    private val onMouseMove: (dx: Int, dy: Int) -> Unit,
    private val onMouseClick: (left: Boolean) -> Unit
) {
    private var running = false
    private val threads = mutableListOf<Thread>()

    // Linux input event codes
    companion object {
        const val EV_KEY = 1
        const val EV_REL = 2
        const val REL_X = 0
        const val REL_Y = 1
        const val BTN_LEFT  = 272
        const val BTN_RIGHT = 273
    }

    fun start() {
        if (running) return
        running = true
        ShizukuHelper.grantEventPermissions()
        ShizukuHelper.listReadableEventDevices().forEach { path ->
            val f = File(path)
            if (f.canRead()) {
                val t = thread(name = "raw-$path", isDaemon = true) { readLoop(f) }
                threads.add(t)
            }
        }
        // Fallback: thử đọc mà không kiểm tra canRead (Shizuku shell chmod có thể chậm)
        if (threads.isEmpty()) {
            for (i in 0..15) {
                val f = File("/dev/input/event$i")
                if (f.exists()) {
                    val t = thread(name = "raw-event$i", isDaemon = true) { readLoop(f) }
                    threads.add(t)
                }
            }
        }
    }

    fun stop() {
        running = false
        threads.forEach { it.interrupt() }
        threads.clear()
    }

    private fun readLoop(file: File) {
        var ins: InputStream? = null
        try {
            ins = FileInputStream(file)
            val buf = ByteArray(24) // struct input_event trên 64-bit: 24 bytes
            while (running) {
                val n = ins.read(buf)
                if (n < 24) continue
                // struct input_event { timeval(16), type(2), code(2), value(4) }
                val type  = ((buf[16].toInt() and 0xFF) or ((buf[17].toInt() and 0xFF) shl 8))
                val code  = ((buf[18].toInt() and 0xFF) or ((buf[19].toInt() and 0xFF) shl 8))
                val value = ((buf[20].toInt() and 0xFF)) or
                            ((buf[21].toInt() and 0xFF) shl 8) or
                            ((buf[22].toInt() and 0xFF) shl 16) or
                            ((buf[23].toInt() and 0xFF) shl 24)

                when (type) {
                    EV_KEY -> {
                        if (code == BTN_LEFT)       { onMouseClick(true);  onKey(code) }
                        else if (code == BTN_RIGHT) { onMouseClick(false); onKey(code) }
                        else if (value == 1)        onKey(code) // bàn phím
                    }
                    EV_REL -> {
                        if (code == REL_X) onMouseMove(value, 0)
                        else if (code == REL_Y) onMouseMove(0, value)
                    }
                }
            }
        } catch (_: Throwable) {
        } finally {
            try { ins?.close() } catch (_: Throwable) {}
        }
    }
}
