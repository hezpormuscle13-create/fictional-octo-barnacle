package com.bongocat.mobile

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var statusOverlay: TextView
    private lateinit var statusAccess: TextView
    private lateinit var statusShizuku: TextView
    private lateinit var switchCat: Switch

    private val shizukuListener = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusOverlay  = findViewById(R.id.statusOverlay)
        statusAccess   = findViewById(R.id.statusAccess)
        statusShizuku  = findViewById(R.id.statusShizuku)
        switchCat      = findViewById(R.id.switchCat)

        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
        }
        findViewById<Button>(R.id.btnAccess).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.btnShizuku).setOnClickListener {
            if (Shizuku.isPermanentlyDenied()) {
                Toast.makeText(this, "Mở Shizuku app để cấp quyền", Toast.LENGTH_LONG).show()
            } else {
                Shizuku.requestPermission(0)
            }
        }

        switchCat.setOnCheckedChangeListener { _, on ->
            val i = Intent(this, BongoCatService::class.java)
            if (on) ContextCompat.startForegroundService(this, i)
            else stopService(i)
        }

        Shizuku.addRequestPermissionResultListener(shizukuListener)
    }

    override fun onResume() { super.onResume(); refresh() }
    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(shizukuListener); super.onDestroy()
    }

    private fun refresh() {
        val ov = Settings.canDrawOverlays(this)
        statusOverlay.text = "Overlay: ${if (ov) "✅" else "❌"}"

        val acc = isAccessibilityEnabled()
        statusAccess.text = "Accessibility: ${if (acc) "✅" else "❌"}"

        val sz = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == 0
        statusShizuku.text = "Shizuku: ${if (sz) "✅" else "❌"}"
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = "${packageName}/${BongoAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.split(':').any { it.equals(expected, true) }
    }
}
