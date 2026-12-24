package com.example.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MaxAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var instance: MaxAccessibilityService? = null

        fun isConnected(): Boolean = instance != null

        fun isEnabledInSettings(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabled.contains(context.packageName)
        }

        fun performBack(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_BACK) ?: false
        fun performHome(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_HOME) ?: false
        fun performRecents(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_RECENTS) ?: false

        fun performLockScreen(): Boolean {
            val svc = instance ?: return false
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                svc.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            } else {
                false
            }
        }

        fun performScroll(down: Boolean = true): Boolean {
            val svc = instance ?: return false
            val metrics = svc.resources.displayMetrics
            val x = metrics.widthPixels * 0.5f
            val startY = if (down) metrics.heightPixels * 0.72f else metrics.heightPixels * 0.28f
            val endY = if (down) metrics.heightPixels * 0.25f else metrics.heightPixels * 0.75f
            val path = Path().apply {
                moveTo(x, startY)
                lineTo(x, endY)
            }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0L, 280L))
                .build()
            return svc.dispatchGesture(gesture, null, null)
        }

        fun readVisibleScreenText(maxItems: Int = 25): String {
            val root = instance?.rootInActiveWindow ?: return ""
            val collected = mutableListOf<String>()
            collectText(root, collected, maxItems)
            return collected.joinToString("\n")
        }

        private fun collectText(node: AccessibilityNodeInfo?, out: MutableList<String>, maxItems: Int) {
            if (node == null || out.size >= maxItems) return
            val label = node.text?.toString()?.trim().takeUnless { it.isNullOrBlank() }
                ?: node.contentDescription?.toString()?.trim().takeUnless { it.isNullOrBlank() }
            if (label != null && label.length >= 2 && out.lastOrNull() != label) {
                out.add(label.take(120))
            }
            for (i in 0 until node.childCount) {
                if (out.size >= maxItems) break
                collectText(node.getChild(i), out, maxItems)
            }
        }
    }
}
