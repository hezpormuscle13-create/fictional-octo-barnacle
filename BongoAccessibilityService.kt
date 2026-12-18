package com.bongocat.mobile

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Đọc key event từ bàn phím ảo/Gboard và làm dự phòng khi Shizuku không khả dụng.
 * Lưu ý: KHÔNG bắt được chuột ảo GG Mouse Pro khi ẩn → cần RawInputReader.
 */
class BongoAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        BongoAccessibilityService.instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        BongoCatService.instance?.flashPawFromAccessibility(event.keyCode % 2 == 0)
        return false
    }

    companion object {
        @Volatile var instance: BongoAccessibilityService? = null
    }
}
