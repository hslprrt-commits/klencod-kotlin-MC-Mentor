
package com.mcmentor.app

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private val bg = Color.rgb(12, 14, 18)
    private val panel = Color.rgb(25, 29, 35)
    private val green = Color.rgb(80, 210, 125)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 170, 180)

    private val prefsName = "mc_mentor_progress"
    private val keyXp = "xp"
    private val keyCompleted = "completed_lessons"

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private val lessons = listOf(
        "Minecraft Server Basics",
        "Understanding Plugins",
        "Server Configuration",
        "Permissions System",
        "World Management",
        "Server Security",
        "Performance Optimization",
        "Advanced Administration"
    )

    private val completedLessons = mutableSetOf<String>()

    private var xp = 0

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                NotificationHelper.setEnabled(this, true)

                Toast.makeText(
                    this,
                    "تم تفعيل الإشعارات",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "لم يتم منح صلاحية الإشعارات",
                    Toast.LENGTH_SHORT
                ).show()
            }

            showNotificationSettings()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        loadProgress()

        NotificationHelper.createChannel(this)

        showHome()
    }

    // =========================
    // Progress Storage
    // =========================

    private fun loadProgress() {

        val prefs = getSharedPreferences(
            prefsName,
            MODE_PRIVATE
        )

        xp = prefs.getInt(keyXp, 0)

        completedLessons.clear()

        completedLessons.addAll(
            prefs.getStringSet(
                keyCompleted,
                emptySet()
            ) ?: emptySet()
        )
    }

    private fun saveProgress() {

        getSharedPreferences(
            prefsName,
            MODE_PRIVATE
        ).edit()
            .putInt(keyXp, xp)
            .putStringSet(
                keyCompleted,
                completedLessons.toSet()
            )
            .apply()
    }

    private fun completeLesson(name: String) {

        if (completedLessons.contains(name)) {

            Toast.makeText(
                this,
                "لقد أكملت هذا الدرس سابقاً",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        completedLessons.add(name)
        xp += 50

        saveProgress()

        NotificationHelper.send(
            this,
            "أحسنت! تم إكمال الدرس",
            "لقد أكملت درس: $name",
            2002
        )

        Toast.makeText(
            this,
            "+50 XP",
            Toast.LENGTH_SHORT
        ).show()

        showHome()
    }

    // =========================
    // Main Layout
    // =========================

    private fun createRoot() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        setContentView(root)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 18)
        }

        header.addView(
            text("MC MENTOR", 25f, green, true)
        )

        header.addView(
            text(
                "MINECRAFT SERVER ACADEMY",
                11f,
                muted
            )
        )

        root.addView(header)

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 10, 16, 20)
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        createNavigation()
    }

    // =========================
    // Navigation
    // =========================

    private fun createNavigation() {

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 10)
            setBackgroundColor(panel)
        }

        addNavButton(nav, "الرئيسية") {
            showHome()
        }

        addNavButton(nav, "الدروس") {
            showLessons()
        }

        addNavButton(nav, "الإشعارات") {
            showNotificationSettings()
        }

        addNavButton(nav, "حسابي") {
            showProfile()
        }

        root.addView(nav)
    }

    private fun addNavButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 11f
            setTextColor(white)
            setBackgroundColor(Color.TRANSPARENT)

            setOnClickListener {
                action()
            }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )
    }

    // =========================
    // Home
    // =========================

    private fun showHome() {

        createRoot()

        content.addView(
            text(
                "مرحباً بك في MC Mentor",
                23f,
                white,
                true
            )
        )

        content.addView(
            text(
                "تعلم إدارة سيرفرات Minecraft خطوة بخطوة.",
                14f,
                muted
            )
        )

        addSpace()

        addCard(
            "مستوى تقدمك",
            "${completedLessons.size} / ${lessons.size} درس مكتمل"
        )

        addCard(
            "نقاط الخبرة",
            "$xp XP"
        )

        addCard(
            "الدروس المتبقية",
            "${(lessons.size - completedLessons.size).coerceAtLeast(0)} درس"
        )

        addSpace()

        addSectionTitle("ابدأ التعلم")

        lessons.take(3).forEach {
            addLessonCard(it)
        }

        addSpace()

        addActionButton("عرض جميع الدروس") {
            showLessons()
        }
    }

    // =========================
    // Lessons
    // =========================

    private fun showLessons() {

        createRoot()

        addSectionTitle("جميع الدروس")

        lessons.forEach {
            addLessonCard(it)
        }
    }

    private fun addLessonCard(name: String) {

        val isCompleted = completedLessons.contains(name)

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            background = rounded(panel, 14)
        }

        card.addView(
            text(
                name,
                16f,
                white,
                true
            )
        )

        card.addView(
            text(
                if (isCompleted)
                    "تم إكمال هذا الدرس"
                else
                    "درس تعليمي لإدارة سيرفرات Minecraft",
                12f,
                if (isCompleted) green else muted
            )
        )

        val button = Button(this).apply {

            text = if (isCompleted) {
                "تم الإكمال"
            } else {
                "فتح الدرس"
            }

            textSize = 12f
            setTextColor(bg)
            background = rounded(green, 10)

            setOnClickListener {
                showLessonDialog(name)
            }
        }

        card.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 10
            }
        )

        content.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }
        )
    }

    private fun showLessonDialog(name: String) {

        val completed = completedLessons.contains(name)

        AlertDialog.Builder(this)
            .setTitle(name)
            .setMessage(
                if (completed) {
                    "لقد أكملت هذا الدرس سابقاً."
                } else {
                    "هذا نموذج أولي لصفحة الدرس. " +
                    "المحتوى التعليمي التفصيلي سيضاف لاحقاً."
                }
            )
            .setPositiveButton(
                if (completed) "إغلاق" else "إكمال الدرس"
            ) { dialog, _ ->

                if (!completed) {
                    completeLesson(name)
                }

                dialog.dismiss()
            }
            .setNegativeButton(
                if (completed) "رجوع" else "إغلاق",
                null
            )
            .show()
    }

    // =========================
    // Notifications
    // =========================

    private fun hasNotificationPermission(): Boolean {

        return if (Build.VERSION.SDK_INT >= 33) {

            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        } else {
            true
        }
    }

    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            NotificationHelper.setEnabled(this, true)
            showNotificationSettings()
        }
    }

    private fun showNotificationSettings() {

        createRoot()

        addSectionTitle("إعدادات الإشعارات")

        val enabled = NotificationHelper.isEnabled(this)
        val permissionGranted = hasNotificationPermission()

        addCard(
            "حالة الإشعارات",
            when {
                !permissionGranted ->
                    "تحتاج إلى منح صلاحية الإشعارات"

                enabled ->
                    "مفعّلة"

                else ->
                    "متوقفة"
            }
        )

        addActionButton("تفعيل الإشعارات") {

            if (!hasNotificationPermission()) {
                requestNotificationPermission()
            } else {
                NotificationHelper.setEnabled(this, true)
                showNotificationSettings()
            }
        }

        addActionButton("إيقاف الإشعارات") {

            NotificationHelper.setEnabled(this, false)
            showNotificationSettings()
        }

        addActionButton("إرسال إشعار تجريبي") {

            if (!hasNotificationPermission()) {

                requestNotificationPermission()

            } else if (!NotificationHelper.isEnabled(this)) {

                Toast.makeText(
                    this,
                    "فعّل الإشعارات أولاً",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                NotificationHelper.send(
                    this,
                    "MC Mentor",
                    "هذا إشعار تجريبي من التطبيق."
                )
            }
        }
    }

    // =========================
    // Profile
    // =========================

    private fun showProfile() {

        createRoot()

        addSectionTitle("حسابي")

        addCard(
            "التقدم",
            "${completedLessons.size} دروس مكتملة"
        )

        addCard(
            "الخبرة",
            "$xp XP"
        )

        addCard(
            "إنجازاتك",
            "${completedLessons.size} من ${lessons.size}"
        )
    }

    // =========================
    // UI Helpers
    // =========================

    private fun addCard(
        title: String,
        description: String
    ) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = rounded(panel, 14)
        }

        card.addView(
            text(title, 16f, white, true)
        )

        card.addView(
            text(description, 13f, muted)
        )

        content.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }
        )
    }

    private fun addSectionTitle(title: String) {

        content.addView(
            text(title, 21f, white, true)
        )

        addSpace()
    }

    private fun addActionButton(
        label: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 13f
            setTextColor(bg)
            background = rounded(green, 10)

            setOnClickListener {
                action()
            }
        }

        content.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 10
            }
        )
    }

    private fun addSpace() {

        content.addView(
            View(this),
            LinearLayout.LayoutParams(
                1,
                14
            )
        )
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {

        return TextView(this).apply {

            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            setPadding(0, 5, 0, 5)
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }
}
