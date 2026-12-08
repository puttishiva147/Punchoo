package com.pullnotify.app

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("pullnotify", MODE_PRIVATE) }
    private val ink = 0xFFF1F5F9.toInt()
    private val muted = 0xFF94A3B8.toInt()
    private val accent = 0xFF3B82F6.toInt()
    private val canvas = 0xFF0B1018.toInt()
    private lateinit var root: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var recentText: TextView
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        SettingsRepository.restore(this) { if (!isFinishing) render() }
    }
    override fun onResume() { super.onResume(); if (::root.isInitialized) refreshStatus() }

    private fun render() {
        val scroll = ScrollView(this).apply { isFillViewport = true; setBackgroundColor(canvas) }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(32))
            setBackgroundColor(canvas)
        }
        scroll.addView(root)
        setContentView(scroll)

        val brand = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = ImageView(this).apply {
            setImageResource(com.pullnotify.app.R.drawable.ic_launcher)
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            background = rounded(0xFF172235.toInt(), 18)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            layoutParams = LinearLayout.LayoutParams(dp(58), dp(58))
            contentDescription = "PUNCHX logo"
        }
        brand.addView(logo)
        val brandWords = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        addText(brandWords, "PUNCHX", 27f, ink, true)
        addText(brandWords, "One app. Assistant + animated notifications.", 13f, muted, false)
        brand.addView(brandWords)
        root.addView(brand)
        addText(root, "Your all-in-one personal interaction layer.", 22f, ink, true, 18)
        addText(root, "PUNCHX combines the floating AssistX controls, quick actions and animated notification characters in one app. Notification text is not saved.", 14f, muted, false)

        val statusCard = card()
        addText(statusCard, "QUICK STATUS", 12f, accent, true)
        statusText = addText(statusCard, "Checking permissions…", 14f, ink, true)
        root.addView(statusCard)

        val actions = card()
        addText(actions, "PUNCHX MODULES", 12f, accent, true)
        actionButton(actions, "Open floating assistant & quick actions") {
            startActivity(Intent().setClassName(this, "com.example.MainActivity"))
        }
        actionButton(actions, "Enable notification access") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }
        actionButton(actions, "Allow animated pop-up cue") {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                Toast.makeText(this, "Pop-up permission is already allowed", Toast.LENGTH_SHORT).show()
            }
        }
        actionButton(actions, "Preview animated cue") {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Allow pop-up permission first", Toast.LENGTH_LONG).show()
            } else CueOverlay.show(this, "PullNotify", "PREVIEW_FORCE")
        }
        root.addView(actions)

        val characterCard = card()
        addText(characterCard, "CHOOSE YOUR CHARACTER", 12f, accent, true)
        addText(characterCard, "Pick the character that grabs the rope and pulls the visual down.", 13f, muted, false)
        val selectedCharacter = prefs.getString("selected_character", "bunny")
        CharacterRegistry.all.forEach { definition ->
            val valid = CharacterAssetLoader.validate(definition)
            val choice = Button(this).apply {
                text = (if (definition.id == selectedCharacter) "✓  " else "○  ") + definition.displayName + "  ·  " + definition.style
                isAllCaps = false
                textSize = 13f
                setTextColor(if (definition.id == selectedCharacter) Color.WHITE else ink)
                background = rounded(if (definition.id == selectedCharacter) accent else 0xFFF0EDF9.toInt(), 14)
                isEnabled = valid
                setOnClickListener {
                    if (CharacterAssetLoader.validate(definition)) {
                        saveString("selected_character", definition.id)
                        render()
                    } else {
                        Toast.makeText(this@MainActivity, "This character's animation assets are unavailable.", Toast.LENGTH_LONG).show()
                    }
                }
            }
            characterCard.addView(choice, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(5); bottomMargin = dp(5) })
        }
        val characterControls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        actionButton(characterControls, "Speed: " + prefs.getString("animation_speed", "normal").orEmpty().replaceFirstChar { it.uppercase() }) {
            val next = when (prefs.getString("animation_speed", "normal")) { "slow" -> "normal"; "normal" -> "fast"; else -> "slow" }
            saveString("animation_speed", next)
            render()
        }
        actionButton(characterControls, "Size: " + prefs.getString("character_size", "medium").orEmpty().replaceFirstChar { it.uppercase() }) {
            val next = when (prefs.getString("character_size", "medium")) { "small" -> "medium"; "medium" -> "large"; else -> "small" }
            saveString("character_size", next)
            render()
        }
        characterCard.addView(characterControls)
        val cycleControls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        actionButton(cycleControls, "Pulls: " + prefs.getInt("pull_cycles", 3)) {
            val next = prefs.getInt("pull_cycles", 3) % 5 + 1
            saveInt("pull_cycles", next)
            render()
        }
        actionButton(cycleControls, "Duration: " + (prefs.getInt("overlay_duration_ms", 5600) / 1000f).let { String.format(java.util.Locale.getDefault(), "%.1fs", it) }) {
            val next = when (prefs.getInt("overlay_duration_ms", 5600)) { 3500 -> 5600; 5600 -> 8000; else -> 3500 }
            saveInt("overlay_duration_ms", next)
            render()
        }
        characterCard.addView(cycleControls)
        root.addView(characterCard)

        val appCard = card()
        addText(appCard, "YOUR APPS", 12f, accent, true)
        addText(appCard, "Choose which apps can trigger a cue.", 13f, muted, false)
        val search = EditText(this).apply {
            hint = "Search installed apps"; textSize = 14f; setSingleLine(true)
            setPadding(dp(12), dp(4), dp(12), dp(4)); background = rounded(0xFF1B2635.toInt(), 12)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { query = s?.toString().orEmpty(); renderAppChecks(appList) }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        appCard.addView(search, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8); bottomMargin = dp(8) })
        (appList.parent as? ViewGroup)?.removeView(appList)
        appCard.addView(appList, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        renderAppChecks(appList)
        val allRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        actionButton(allRow, "Select all") { saveSelection(apps.map { it.first }.toSet()); renderAppChecks(appList) }
        actionButton(allRow, "Clear") { saveSelection(emptySet()); renderAppChecks(appList) }
        appCard.addView(allRow)
        root.addView(appCard)
        addText(root, "RECENT ACTIVITY", 12f, accent, true, 18)
        val recentCard = card()
        recentText = addText(recentCard, "No selected-app notifications yet. Send a notification from a selected app to test it.", 14f, muted, false)
        root.addView(recentCard)

        val settingsCard = card()
        addText(settingsCard, "CUE SETTINGS", 12f, accent, true)
        addToggle(settingsCard, "Animated cue pop-ups", "cues_enabled", true)
        addToggle(settingsCard, "Vibrate on selected notifications", "vibrate_enabled", false)
        addToggle(settingsCard, "Play cue sound", "sound_enabled", false)
        addToggle(settingsCard, "Pause all processing", "paused", false)
        root.addView(settingsCard)
        addText(root, "PRIVACY BY DESIGN", 12f, accent, true, 18)
        addText(root, "Only the app name and time are kept in a short on-device activity list. Notification message content is not read, stored, or sent to a server. Android may restrict pop-ups in the background.", 12f, muted, false)
        refreshStatus()
    }

    private val appList by lazy { LinearLayout(this).apply { orientation = LinearLayout.VERTICAL } }
    private val apps by lazy {
        try {
            packageManager.getInstalledApplications(0)
                .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
                .map { it.packageName to packageManager.getApplicationLabel(it).toString() }
                .distinctBy { it.first }.sortedBy { it.second.lowercase() }
        } catch (_: Exception) { emptyList() }
    }

    private fun renderAppChecks(target: LinearLayout) {
        target.removeAllViews()
        val selected = prefs.getStringSet("selected_apps", emptySet())?.toSet() ?: emptySet()
        val visible = apps.filter { it.second.contains(query, ignoreCase = true) || it.first.contains(query, ignoreCase = true) }.take(100)
        if (visible.isEmpty()) addText(target, "No matching apps.", 13f, muted, false)
        visible.forEach { (pkg, label) ->
            val row = CheckBox(this).apply {
                text = label; textSize = 14f; setTextColor(ink); isChecked = selected.contains(pkg)
                setPadding(dp(2), dp(3), dp(2), dp(3))
                setOnCheckedChangeListener { _, checked ->
                    val current = (prefs.getStringSet("selected_apps", emptySet()) ?: emptySet()).toMutableSet()
                    if (checked) current.add(pkg) else current.remove(pkg)
                    saveSelection(current)
                }
            }
            target.addView(row, LinearLayout.LayoutParams(-1, dp(44)))
        }
        if (apps.size > 100) addText(target, "Showing first 100 matches. Search to find more.", 12f, muted, false)
    }

    private fun saveSelection(values: Set<String>) {
        val selected = values.toSet()
        prefs.edit().putStringSet("selected_apps", selected).apply()
        SettingsRepository.persist(this, "selected_apps", selected)
    }

    private fun saveString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
        SettingsRepository.persist(this, key, value)
    }

    private fun saveInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
        SettingsRepository.persist(this, key, value)
    }

    private fun saveBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
        SettingsRepository.persist(this, key, value)
    }

    private fun addToggle(parent: LinearLayout, label: String, key: String, default: Boolean, invert: Boolean = false) {
        val check = CheckBox(this).apply {
            text = label; textSize = 14f; setTextColor(ink)
            isChecked = if (invert) !prefs.getBoolean(key, default) else prefs.getBoolean(key, default)
            setOnCheckedChangeListener { _, checked -> saveBoolean(key, if (invert) !checked else checked) }
        }
        parent.addView(check, LinearLayout.LayoutParams(-1, dp(44)))
    }

    private fun refreshStatus() {
        if (!::statusText.isInitialized) return
        val listenerEnabled = try {
            val enabled = android.provider.Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
            enabled.contains(packageName)
        } catch (_: Exception) { false }
        val overlayEnabled = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)
        statusText.text = "Notification access: " + (if (listenerEnabled) "ON" else "OFF") +
            "\nAnimated cue permission: " + (if (overlayEnabled) "ON" else "OFF") +
            "\nSelected apps: " + (prefs.getStringSet("selected_apps", emptySet())?.size ?: 0)
        val history = try { JSONArray(prefs.getString("recent_events", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        val lines = mutableListOf<String>()
        for (i in 0 until history.length()) {
            val item = history.optJSONObject(i) ?: continue
            lines.add("• ${item.optString("app")}  ·  ${item.optString("time")}")
        }
        recentText.text = if (lines.isEmpty()) "No selected-app notifications yet. Send a notification from a selected app to test it." else lines.joinToString("\n")
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(14))
        background = rounded(0xFF141C28.toInt(), 20)
        elevation = dp(2).toFloat()
        val lp = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(10); lp.bottomMargin = dp(4); layoutParams = lp
    }

    private fun addText(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean, top: Int = 2): TextView {
        val text = TextView(this).apply {
            this.text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(top), 0, dp(7))
        }
        parent.addView(text)
        return text
    }

    private fun actionButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val horizontal = parent.orientation == LinearLayout.HORIZONTAL
        parent.addView(Button(this).apply {
            text = label; isAllCaps = false; textSize = 14f; setTextColor(-1)
            background = rounded(accent, 14); setOnClickListener { action() }
        }, LinearLayout.LayoutParams(if (horizontal) 0 else -1, dp(48), if (horizontal) 1f else 0f).apply { topMargin = dp(5); bottomMargin = dp(5); if (horizontal) marginEnd = dp(6) })
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
