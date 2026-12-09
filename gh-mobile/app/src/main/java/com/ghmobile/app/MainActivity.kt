package com.ghmobile.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.TrafficStats
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(11, 16, 32)
    private val panel = Color.rgb(23, 32, 54)
    private val panelAlt = Color.rgb(30, 43, 69)
    private val white = Color.rgb(245, 248, 255)
    private val muted = Color.rgb(159, 176, 205)
    private val cyan = Color.rgb(101, 216, 242)
    private val green = Color.rgb(91, 220, 166)

    private lateinit var usageText: TextView
    private lateinit var pointsText: TextView
    private lateinit var planText: TextView
    private lateinit var questButton: Button
    private var points = 0
    private var questClaimed = false
    private var selectedPlan = "5 GB Preview"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("gh_mobile", MODE_PRIVATE)
        points = prefs.getInt("points", 0)
        questClaimed = prefs.getBoolean("quest_claimed", false)
        selectedPlan = prefs.getString("selected_plan", "5 GB Preview") ?: "5 GB Preview"

        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(content)
        setContentView(scroll)

        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = text("GH MOBILE", 22f, white, true)
        brand.letterSpacing = 0.08f
        brandRow.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        brandRow.addView(text("●  PROTOTYPE", 11f, green, true))
        content.addView(brandRow)
        content.addView(text("Your mobile data companion", 14f, muted, false).withTop(5))

        val hero = card()
        hero.background = roundRect(panelAlt, 24)
        hero.addView(text("YOUR DATA OVERVIEW", 11f, muted, true))
        hero.addView(text("Demo wallet", 14f, muted, false).withTop(18))
        planText = text(selectedPlan, 30f, white, true).withTop(2) as TextView
        hero.addView(planText)
        hero.addView(text("Preview plan only · not active mobile data", 12f, cyan, false).withTop(4))
        val divider = View(this).apply { setBackgroundColor(Color.rgb(59, 76, 108)) }
        hero.addView(divider, LinearLayout.LayoutParams(-1, dp(1)).apply {
            topMargin = dp(18)
            bottomMargin = dp(14)
        })
        usageText = text("Reading phone usage…", 13f, white, true)
        hero.addView(usageText)
        hero.addView(text("Device-wide mobile traffic since the last reboot", 11f, muted, false).withTop(4))
        hero.addView(button("Refresh phone usage") { refreshUsage() }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(16) })
        content.addView(hero.withTop(22))

        content.addView(sectionTitle("DATA PACKAGES").withTop(24))
        content.addView(text("Choose a package preview. No purchase or data activation occurs here.", 12f, muted, false).withTop(5))
        listOf("1 GB Preview", "5 GB Preview", "10 GB Preview").forEach { plan ->
            val planCard = card()
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(text(plan, 16f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(button(if (selectedPlan == plan) "Selected" else "Select") {
                selectedPlan = plan
                getSharedPreferences("gh_mobile", MODE_PRIVATE).edit().putString("selected_plan", plan).apply()
                planText.text = selectedPlan
                showMessage("Selected $plan preview")
                recreate()
            })
            planCard.addView(row)
            planCard.addView(text("Prototype package · provider connection required", 11f, muted, false).withTop(7))
            content.addView(planCard.withTop(10))
        }

        content.addView(sectionTitle("REWARDS").withTop(24))
        val rewards = card()
        rewards.addView(text("Your GH points", 13f, muted, false))
        pointsText = text("$points points", 25f, white, true).withTop(4) as TextView
        pointsText.text = "$" + points + " points"
        rewards.addView(pointsText)
        rewards.addView(text("Complete a demo quest to earn local prototype points.", 12f, muted, false).withTop(4))
        questButton = button(if (questClaimed) "Quest completed" else "Claim daily demo reward · +25 points") {
            if (!questClaimed) {
                points += 25
                questClaimed = true
                getSharedPreferences("gh_mobile", MODE_PRIVATE).edit()
                    .putInt("points", points)
                    .putBoolean("quest_claimed", true)
                    .apply()
                pointsText.text = "$" + points + " points"
                questButton.text = "Quest completed"
                questButton.isEnabled = false
                questButton.alpha = 0.65f
                showMessage("25 demo points added")
            }
        }
        rewards.addView(questButton, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(14) })
        if (questClaimed) {
            questButton.isEnabled = false
            questButton.alpha = 0.65f
        }
        content.addView(rewards.withTop(10))

        content.addView(sectionTitle("MY eSIM").withTop(24))
        val esim = card()
        esim.addView(text("Not activated", 18f, white, true))
        esim.addView(text("There is no eSIM profile connected to GH Mobile yet. A supported eSIM provider is required for real cellular service.", 12f, muted, false).withTop(7))
        esim.addView(text("No SIM settings are changed by this app.", 11f, cyan, false).withTop(10))
        content.addView(esim.withTop(10))

        content.addView(text("GH Mobile v1.0 · Prototype", 11f, muted, false).apply {
            gravity = Gravity.CENTER
        }.withTop(28))
        content.addView(text("Real mobile data and eSIM activation require a carrier or eSIM provider.", 11f, muted, false).apply {
            gravity = Gravity.CENTER
        }.withTop(5))
        refreshUsage()
    }

    private fun refreshUsage() {
        val rx = TrafficStats.getMobileRxBytes()
        val tx = TrafficStats.getMobileTxBytes()
        usageText.text = if (rx == TrafficStats.UNSUPPORTED.toLong() || tx == TrafficStats.UNSUPPORTED.toLong()) {
            "Mobile traffic stats unavailable on this device"
        } else {
            "Received  " + formatBytes(rx) + "     Sent  " + formatBytes(tx)
        }
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return bytes.toString() + " B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.getDefault(), "%.1f MB", mb)
        return String.format(Locale.getDefault(), "%.2f GB", mb / 1024.0)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = roundRect(panel, 18)
    }

    private fun sectionTitle(value: String) = text(value, 12f, cyan, true).apply {
        letterSpacing = 0.08f
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = true
        }

    private fun button(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        textSize = 12f
        isAllCaps = false
        setTextColor(bg)
        typeface = Typeface.DEFAULT_BOLD
        background = roundRect(cyan, 14)
        minHeight = dp(44)
        setPadding(dp(12), 0, dp(12), 0)
        setOnClickListener { action() }
    }

    private fun roundRect(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun View.withTop(margin: Int): View {
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(margin) }
        return this
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}
