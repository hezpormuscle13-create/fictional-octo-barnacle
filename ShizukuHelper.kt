package com.bongocat.mobile

import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuHelper {

    fun isReady() = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == 0

    /** Chạy lệnh shell có quyền shell (qua Shizuku nếu có, không thì thường) */
    fun execShell(cmd: String): String {
        return try {
            if (isReady()) Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
            else Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
        }.let { p ->
            val out = BufferedReader(InputStreamReader(p.inputStream)).readText()
            p.waitFor()
            out
        }
    }

    /** Trả về danh sách event device có thể đọc được */
    fun listReadableEventDevices(): List<String> {
        val out = execShell("ls -l /dev/input/ | grep event")
        return out.lines()
            .filter { it.contains("event") }
            .mapNotNull { Regex("event\\d+").find(it)?.value }
            .map { "/dev/input/$it" }
    }

    /** Cấp quyền 666 cho các file event để đọc trực tiếp không cần root */
    fun grantEventPermissions() {
        execShell("chmod 666 /dev/input/event* 2>/dev/null")
    }
}
