
package com.mcmentor.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.app.AlertDialog

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 14, 18)
    private val panel = Color.rgb(25, 29, 35)
    private val green = Color.rgb(80, 210, 125)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 170, 180)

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

    private var completedLessons = 0
    private var xp = 0

    private val notificationPermissionLauncher =
        registerForActivityResult(
            android.app.ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                NotificationHelper.setEnabled(this, true)

                NotificationHelper.send(
                    this,
                    "MC Mentor",
                    "تم تفعيل الإشعارات بنجاح."
                )
            } else {
                Toast.makeText(
                    this,
                    "لم يتم منح صلاحية الإشعارات",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        setupNotifications()
        showHome()
    }

    private fun setupNotifications() {
        NotificationHelper.createChannel(this)

        if (android.os.Build.VERSION.SDK_INT >= 33) {

            val granted =
                checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(
                    android.Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }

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

        val title = text(
            "MC MENTOR",
            25f,
            green,
            true
        )

        val subtitle = text(
            "MINECRAFT SERVER ACADEMY",
            11f,
            muted
        )

        header.addView(title)
        header.addView(subtitle)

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
            "$completedLessons / ${lessons.size} درس مكتمل"
        )

        addCard(
            "نقاط الخبرة",
            "$xp XP"
        )

        addSpace()

        addSectionTitle("ابدأ التعلم")

        lessons.take(3).forEach { lesson ->
            addLessonCard(lesson)
        }

        addSpace()

        addActionButton("عرض جميع الدروس") {
            showLessons()
        }
    }

    private fun showLessons() {
        createRoot()

        addSectionTitle("جميع الدروس")

        lessons.forEach { lesson ->
            addLessonCard(lesson)
        }
    }

    private fun addLessonCard(name: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            background = rounded(panel, 14)
        }

        val title = text(name, 16f, white, true)

        val description = text(
            "درس تعليمي لإدارة سيرفرات Minecraft",
            12f,
            muted
        )

        val button = Button(this).apply {
            text = "فتح الدرس"
            textSize = 12f
            setTextColor(bg)
            background = rounded(green, 10)

            setOnClickListener {
                showLessonDialog(name)
            }
        }

        card.addView(title)
        card.addView(description)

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
        AlertDialog.Builder(this)
            .setTitle(name)
            .setMessage(
                "هذا نموذج أولي لصفحة الدرس. " +
                "محتوى الدروس التعليمي سيضاف لاحقاً."
            )
            .setPositiveButton("إكمال الدرس") { _, _ ->

                completedLessons++
                xp += 50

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
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun showNotificationSettings() {
        createRoot()

        addSectionTitle("إعدادات الإشعارات")

        addCard(
            "حالة الإشعارات",
            if (NotificationHelper.isEnabled(this))
                "مفعّلة"
            else
                "متوقفة"
        )

        addActionButton("تفعيل الإشعارات") {
            if (android.os.Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(
                    android.Manifest.permission.POST_NOTIFICATIONS
                )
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
            NotificationHelper.send(
                this,
                "MC Mentor",
                "هذا إشعار تجريبي من التطبيق."
            )
        }
    }

    private fun showProfile() {
        createRoot()

        addSectionTitle("حسابي")

        addCard(
            "التقدم",
            "$completedLessons دروس مكتملة"
        )

        addCard(
            "الخبرة",
            "$xp XP"
        )
    }

    private fun addCard(
        title: String,
        description: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = rounded(panel, 14)
        }

        card.addView(text(title, 16f, white, true))
        card.addView(text(description, 13f, muted))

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
