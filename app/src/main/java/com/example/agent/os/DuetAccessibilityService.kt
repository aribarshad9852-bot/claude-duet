package com.example.agent.os

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Opt-in Power-User Accessibility Screen Pilot.
 * Disabled by default. Only reads active window content or executes taps/text input
 * when explicitly triggered by the user from a Screen Pilot confirmation card.
 * Includes an instant global kill-switch (`isPaused`).
 */
class DuetAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isConnected.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != packageName) {
            _activePackage.value = pkg
        }
    }

    override fun onInterrupt() {
        _isPaused.value = true
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) instance = null
        _isConnected.value = false
    }

    fun captureScreenSummary(): Pair<String, String> {
        val root = rootInActiveWindow ?: return (_activePackage.value.ifBlank { "Unknown app" } to "No accessible window content.")
        val pkg = root.packageName?.toString().orEmpty().ifBlank { "Active app" }
        val lines = mutableListOf<String>()
        collectLabels(root, lines, maxItems = 24)
        return pkg to lines.distinct().joinToString(" · ").take(1200)
    }

    fun performClickByLabel(targetLabel: String): Boolean {
        if (_isPaused.value || targetLabel.isBlank()) return false
        val root = rootInActiveWindow ?: return false
        val node = findNodeByLabel(root, targetLabel.lowercase()) ?: return false
        val clickable = generateSequence(node) { it.parent }
            .firstOrNull { it.isClickable }
        return clickable?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
    }

    fun performTypeText(targetHint: String, text: String): Boolean {
        if (_isPaused.value) return false
        val root = rootInActiveWindow ?: return false
        val node = findEditableNode(root, targetHint.lowercase()) ?: return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    private fun collectLabels(node: AccessibilityNodeInfo?, out: MutableList<String>, maxItems: Int) {
        if (node == null || out.size >= maxItems) return
        val label = (node.text?.toString() ?: node.contentDescription?.toString()).orEmpty().trim()
        if (label.length in 2..80 && node.isVisibleToUser) {
            out.add(if (node.isClickable) "[$label]" else label)
        }
        for (i in 0 until node.childCount) {
            if (out.size >= maxItems) break
            collectLabels(node.getChild(i), out, maxItems)
        }
    }

    private fun findNodeByLabel(node: AccessibilityNodeInfo?, query: String): AccessibilityNodeInfo? {
        if (node == null) return null
        val text = node.text?.toString()?.lowercase().orEmpty()
        val desc = node.contentDescription?.toString()?.lowercase().orEmpty()
        if (text.contains(query) || desc.contains(query)) return node
        for (i in 0 until node.childCount) {
            val found = findNodeByLabel(node.getChild(i), query)
            if (found != null) return found
        }
        return null
    }

    private fun findEditableNode(node: AccessibilityNodeInfo?, query: String): AccessibilityNodeInfo? {
        if (node == null) return null
        val matchesHint = query.isBlank() ||
            node.hintText?.toString()?.lowercase()?.contains(query) == true ||
            node.text?.toString()?.lowercase()?.contains(query) == true ||
            node.contentDescription?.toString()?.lowercase()?.contains(query) == true
        if (node.isEditable && matchesHint) return node
        for (i in 0 until node.childCount) {
            val found = findEditableNode(node.getChild(i), query)
            if (found != null) return found
        }
        return null
    }

    companion object {
        @Volatile
        var instance: DuetAccessibilityService? = null
            private set

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _isPaused = MutableStateFlow(false)
        val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

        private val _activePackage = MutableStateFlow("")
        val activePackage: StateFlow<String> = _activePackage.asStateFlow()

        fun setPaused(paused: Boolean) {
            _isPaused.value = paused
        }
    }
}
