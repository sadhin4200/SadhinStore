package com.sadhin.store

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.EditText
import android.text.Editable
import android.text.TextWatcher
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

data class StoreApp(
    val name: String, val tagline: String, val iconRes: Int,
    val downloadUrl: String, val colors: IntArray
)

/** Sadhin Build — professional, animation-rich app store with QR installs. */
class MainActivity : Activity() {
    private var tab = 1
    private var admin = false
    private val prefs by lazy { getSharedPreferences("sadhin_build", MODE_PRIVATE) }
    private val apps: List<StoreApp> get() {
        val custom = prefs.getString("custom_apps", "") ?: ""
        val removed = (prefs.getString("removed_apps", "") ?: "").split("|").toSet()
        val list = defaultApps.filter { it.name !in removed }.toMutableList()
        custom.split("\n").filter { it.isNotBlank() }.forEach { line ->
            val parts = line.split("|")
            if (parts.size >= 3) list.add(StoreApp(parts[0], parts[1], R.drawable.ic_apps,
                parts[2], intArrayOf(0xFF0A84FF.toInt(), 0xFF5E5CE6.toInt())))
        }
        return list
    }
    private var dark = false
    private lateinit var content: LinearLayout
    private lateinit var navBar: LinearLayout
    private lateinit var outerLayout: LinearLayout

    private val defaultApps = listOf(
        StoreApp("GestureControl", "Hands-free phone control with hand gestures", R.drawable.ic_hand,
            "https://github.com/sadhin4200/Guester-control-liquid/releases/download/latest/GestureControl.apk",
            intArrayOf(0xFF0EA5E9.toInt(), 0xFF6366F1.toInt())),
        StoreApp("Karbar", "Seller & delivery marketing app", R.drawable.ic_cart,
            "https://github.com/sadhin4200/Karbar/releases/download/latest/Karbar.apk",
            intArrayOf(0xFF0B3D91.toInt(), 0xFFFF9E00.toInt())),
        StoreApp("MemeKeys", "Every alphabet, its own meme sound", R.drawable.ic_keys,
            "https://github.com/sadhin4200/MemeKeys/releases/download/latest/MemeKeys.apk",
            intArrayOf(0xFF7C3AED.toInt(), 0xFFDB2777.toInt())),
        StoreApp("Sadhin Build", "This store itself — share it with anyone", R.drawable.ic_hammer,
            "https://github.com/sadhin4200/SadhinStore/releases/download/latest/SadhinStore.apk",
            intArrayOf(0xFF0F766E.toInt(), 0xFF38BDF8.toInt()))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        outerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                colors = intArrayOf(0xFFDCE9FF.toInt(), 0xFFEEF3FF.toInt(), 0xFFFFE9D2.toInt(), 0xFFE2F0FF.toInt())
                orientation = GradientDrawable.Orientation.TL_BR
            }
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(30), dp(22), dp(24))
        }
        scroll.addView(content); outerLayout.addView(scroll)
        navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(dp(14), dp(10), dp(14), dp(14))
            background = GradientDrawable().apply { colors = intArrayOf(0x4DFFFFFF.toInt(), 0x1AFFFFFF.toInt()); orientation = GradientDrawable.Orientation.TL_BR; setStroke(dp(2), 0xB3FFFFFF.toInt()) }
        }
        outerLayout.addView(navBar)
        val frame = android.widget.FrameLayout(this)
        frame.addView(outerLayout)
        frame.addView(splashView())
        setContentView(frame)
        render()
    }

    private fun splashView(): View {
        val splash = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setBackgroundColor(0xFFF2F6FF.toInt())
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT)
        }
        val hammer = ImageView(this).apply {
            setImageResource(R.drawable.logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply { cornerRadius = dp(36).toFloat() }
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(dp(170), dp(170))
            pivotX = dp(40).toFloat(); pivotY = dp(140).toFloat()
            rotation = -38f; alpha = 0f; translationY = -dp(50).toFloat()
        }
        val ring = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL; setStroke(dp(3), 0xFF38BDF8.toInt())
                setColor(Color.TRANSPARENT)
            }
            layoutParams = LinearLayout.LayoutParams(dp(90), dp(90))
            scaleX = 0.2f; scaleY = 0.2f; alpha = 0f
        }
        val name = label("Sadhin Build", 36f, true, 0xFF0F172A.toInt()).apply {
            alpha = 0f; translationY = dp(30).toFloat(); letterSpacing = 0.35f
        }
        val sub = label("Apps by MD SADIQUL ISLAM", 15f, false, 0xFF7DD3FC.toInt()).apply {
            alpha = 0f; translationY = dp(20).toFloat()
        }
        splash.addView(hammer); splash.addView(ring); splash.addView(name); splash.addView(sub)
        hammer.animate().alpha(1f).rotation(10f).translationY(0f).setDuration(650)
            .setInterpolator(OvershootInterpolator(1.6f)).withEndAction {
                hammer.animate().rotation(0f).scaleX(1.08f).scaleY(1.08f).setDuration(220)
                    .withEndAction {
                        hammer.animate().scaleX(1f).scaleY(1f).setDuration(200).start()
                    }.start()
                ring.alpha = 1f
                ring.animate().scaleX(2.4f).scaleY(2.4f).alpha(0f).setDuration(750).start()
                name.animate().alpha(1f).translationY(0f).setStartDelay(150).setDuration(800)
                    .setInterpolator(DecelerateInterpolator()).start()
                ObjectAnimator.ofFloat(name, "letterSpacing", 0.35f, 0.02f).apply {
                    duration = 800; startDelay = 150; start()
                }
                sub.animate().alpha(1f).translationY(0f).setStartDelay(450).setDuration(700).start()
            }.start()
        splash.postDelayed({
            splash.animate().alpha(0f).setDuration(550).withEndAction {
                (splash.parent as? android.view.ViewGroup)?.removeView(splash)
            }.start()
        }, 2400)
        return splash
    }

    private fun render() {
        content.removeAllViews(); navBar.removeAllViews()
        outerLayout.background = GradientDrawable().apply {
            colors = if (dark) intArrayOf(0xFF0B1030.toInt(), 0xFF2A0A4A.toInt(), 0xFF003A4A.toInt())
                     else intArrayOf(0xFFFF7AC8.toInt(), 0xFFFF9E4F.toInt(), 0xFFFF4F4F.toInt(), 0xFFB44FFF.toInt())
            orientation = GradientDrawable.Orientation.TL_BR
        }
        navBar.background = GradientDrawable().apply {
            cornerRadius = dp(36).toFloat()
            setColor(if (dark) 0x661E293B.toInt() else 0x59FFFFFF.toInt())
            setStroke(dp(1), if (dark) 0x66FFFFFF.toInt() else 0xFFFFFFFF.toInt())
        }
        when (tab) {
            0 -> gamesPage(); 2 -> searchPage(); 3 -> youPage(); else -> appsPage()
        }
        val items = listOf(R.drawable.ic_games to "Games", R.drawable.ic_apps to "Apps",
            R.drawable.ic_search to "Search", R.drawable.ic_you to "You")
        items.forEachIndexed { i, (icon, name) ->
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setPadding(dp(6), dp(6), dp(6), dp(6)); isClickable = true
                if (i == tab) background = GradientDrawable().apply {
                    cornerRadius = dp(24).toFloat(); setColor(0xFF0A84FF.toInt()) }
                setOnClickListener { pressBounce(this); tab = i; render() }
            }
            cell.addView(ImageView(this).apply {
                setImageResource(icon)
                setColorFilter(if (i == tab) Color.WHITE else 0xE6FFFFFF.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(30), dp(30))
            })
            navBar.addView(cell)
        }
    }

    private fun header(titleText: String, sub: String) {
        val toggle = label(if (dark) "Light" else "Dark", 14f, true,
            Color.WHITE).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat()
                setColor(if (dark) 0xB8334A6B.toInt() else 0xB8FFFFFF.toInt())
                setStroke(dp(1), 0xFFFFFFFF.toInt())
            }
            setPadding(dp(18), dp(9), dp(18), dp(9)); isClickable = true
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.gravity = Gravity.END; layoutParams = lp
            setOnClickListener { dark = !dark; render() }
        }
        content.addView(toggle); animateIn(toggle, 0)
        val title = label(titleText, 26f, true, Color.WHITE)
        val subtitle = label(sub, 14f, false, 0xFF7DD3FC.toInt())
        content.addView(title); content.addView(subtitle)
        animateIn(title, 0); animateIn(subtitle, 120); pulse(title)
    }

    private fun appsPage() {
        header("Sadhin Build", "Featured apps by MD SADIQUL ISLAM")
        val hint = label("Tap an app — QR code & install link will show", 13f, false, 0xFF94A3B8.toInt())
        content.addView(hint); animateIn(hint, 240)
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("Top charts", "New", "Featured").forEach { c ->
            chips.addView(label(c, 14f, true, Color.WHITE).apply {
                background = GradientDrawable().apply { cornerRadius = dp(22).toFloat(); colors = intArrayOf(0x4DFFFFFF.toInt(), 0x1AFFFFFF.toInt()); orientation = GradientDrawable.Orientation.TL_BR; setStroke(dp(2), 0xB3FFFFFF.toInt()) }
                setPadding(dp(16), dp(10), dp(16), dp(10))
                val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                lp.setMargins(dp(5), dp(12), dp(5), dp(6)); layoutParams = lp
            })
        }
        content.addView(chips); animateIn(chips, 300)
        val suggested = label("Suggested for You", 20f, true, Color.WHITE).apply {
            gravity = Gravity.START; setPadding(dp(4), dp(14), 0, dp(4)) }
        content.addView(suggested); animateIn(suggested, 320)
        apps.chunked(2).forEachIndexed { r, pair ->
            val gridRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { app ->
                val cell = appCell(app)
                cell.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                gridRow.addView(cell)
            }
            if (pair.size == 1) gridRow.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
            content.addView(gridRow); animateIn(gridRow, 350L + r * 180L)
        }
    }

    private fun gamesPage() {
        header("Games", "Games by MD SADIQUL ISLAM")
        val empty = label("No games yet.\nNew games will appear here soon.", 17f, false, 0xE6FFFFFF.toInt())
        content.addView(empty); animateIn(empty, 250)
    }

    private fun searchPage() {
        header("Search", "Find apps in Sadhin Build")
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val input = EditText(this).apply {
            hint = "Search apps..."; setTextColor(Color.WHITE); setHintTextColor(0xFF94A3B8.toInt())
            textSize = 17f; setPadding(dp(20), dp(16), dp(20), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat(); colors = intArrayOf(0x4DFFFFFF.toInt(), 0x1AFFFFFF.toInt()); orientation = GradientDrawable.Orientation.TL_BR; setStroke(dp(2), 0xB3FFFFFF.toInt()) }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, dp(16), 0, dp(10)); layoutParams = lp
        }
        fun show(q: String) {
            results.removeAllViews()
            val found = apps.filter { it.name.contains(q, true) || it.tagline.contains(q, true) }
            if (found.isEmpty()) results.addView(
                label("No app found", 16f, false, 0xE6FFFFFF.toInt()))
            found.forEachIndexed { i, app ->
                val row = appRow(app); results.addView(row); animateIn(row, i * 120L)
            }
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(e: Editable?) { show(e?.toString() ?: "") }
            override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
            override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
        })
        content.addView(input); animateIn(input, 200)
        content.addView(results); show("")
    }

    private fun youPage() {
        header("About Me", "MD SADIQUL ISLAM")
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(28))
            background = GradientDrawable().apply {
                cornerRadius = dp(32).toFloat()
                setColor(if (dark) 0x661E293B.toInt() else 0x59FFFFFF.toInt())
                setStroke(dp(1), 0xFFFFFFFF.toInt())
            }
            elevation = 0f
        }
        val photo = ImageView(this).apply {
            setImageResource(R.drawable.about)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL }
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(dp(140), dp(140))
        }
        box.addView(photo); 
        box.addView(label("MD SADIQUL ISLAM", 24f, true,
            Color.WHITE))
        box.addView(label("App Developer & Builder", 15f, true, 0xFF0A84FF.toInt()))
        box.addView(label(
            "I build practical Android apps with clean design, fast performance " +
            "and smooth Liquid Glass animation. Sadhin Build is my own app store — " +
            "every app here is made by me, installable by scanning a QR code.",
            15f, false, if (dark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()))
        box.addView(label("Email: mdsadikul0islam@gmail.com", 15f, false, 0xFF0A84FF.toInt()))
        box.addView(label("GitHub: github.com/sadhin4200", 15f, false, 0xFF0A84FF.toInt()))
        box.addView(label("Address: Gaibandha, Bangladesh", 15f, false,
            if (dark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()))
        val adminBtn = Button(this).apply {
            text = if (admin) "Admin Panel (Logged In)" else "Admin Login"
            textSize = 15f; typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(26).toFloat(); setColor(0xFF0A84FF.toInt()) }
            setPadding(dp(28), dp(13), dp(28), dp(13))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, dp(18), 0, 0); layoutParams = lp
            setOnClickListener { if (admin) adminPanel() else adminLogin() }
        }
        box.addView(adminBtn)
        content.addView(box); animateIn(box, 250)
    }

    private fun inputField(hintText: String, password: Boolean = false) = EditText(this).apply {
        hint = hintText; textSize = 16f
        if (password) inputType = android.text.InputType.TYPE_CLASS_TEXT or
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        setPadding(dp(18), dp(14), dp(18), dp(14))
        background = GradientDrawable().apply {
            cornerRadius = dp(20).toFloat(); setColor(0xE6FFFFFF.toInt()) }
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.setMargins(dp(20), dp(8), dp(20), dp(8)); layoutParams = lp
    }

    private fun adminLogin() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(16), 0, dp(8)) }
        val user = inputField("Username"); val pass = inputField("Password", true)
        box.addView(user); box.addView(pass)
        android.app.AlertDialog.Builder(this).setTitle("Admin Login").setView(box)
            .setPositiveButton("Login") { _, _ ->
                val savedUser = prefs.getString("admin_user", "sadhin")
                val savedPass = prefs.getString("admin_pass", "sadhin123")
                if (user.text.toString() == savedUser && pass.text.toString() == savedPass) {
                    admin = true; render(); adminPanel()
                } else android.widget.Toast.makeText(this, "Wrong username or password",
                    android.widget.Toast.LENGTH_LONG).show()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun adminPanel() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(12), 0, dp(8)) }
        val name = inputField("App name"); val desc = inputField("Description")
        val link = inputField("Download link (APK URL)")
        box.addView(name); box.addView(desc); box.addView(link)
        apps.forEach { app ->
            box.addView(Button(this).apply {
                text = "Remove: ${app.name}"; textSize = 14f
                setOnClickListener {
                    val custom = prefs.getString("custom_apps", "") ?: ""
                    if (custom.lines().any { it.startsWith(app.name + "|") }) {
                        prefs.edit().putString("custom_apps",
                            custom.lines().filter { !it.startsWith(app.name + "|") }
                                .joinToString("\n")).apply()
                    } else {
                        val removed = prefs.getString("removed_apps", "") ?: ""
                        prefs.edit().putString("removed_apps",
                            if (removed.isEmpty()) app.name else "$removed|${app.name}").apply()
                    }
                    render()
                    android.widget.Toast.makeText(this@MainActivity,
                        "${app.name} removed", android.widget.Toast.LENGTH_SHORT).show()
                }
            })
        }
        android.app.AlertDialog.Builder(this).setTitle("Admin Panel").setView(box)
            .setPositiveButton("Add App") { _, _ ->
                if (name.text.isNotBlank() && link.text.isNotBlank()) {
                    val custom = prefs.getString("custom_apps", "") ?: ""
                    val entry = "${name.text}|${desc.text}|${link.text}"
                    prefs.edit().putString("custom_apps",
                        if (custom.isEmpty()) entry else "$custom\n$entry").apply()
                    tab = 1; render()
                }
            }.setNegativeButton("Close", null).show()
    }

    private fun appCell(app: StoreApp): View {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(14), dp(16), dp(14), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat(); colors = intArrayOf(0x4DFFFFFF.toInt(), 0x1AFFFFFF.toInt()); orientation = GradientDrawable.Orientation.TL_BR; setStroke(dp(2), 0xB3FFFFFF.toInt()) }
            elevation = 0f; isClickable = true
            setOnClickListener { pressBounce(this); showDetail(app) }
        }
        val icon = ImageView(this).apply {
            setImageResource(app.iconRes); setColorFilter(Color.WHITE)
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat(); colors = app.colors
                orientation = GradientDrawable.Orientation.TL_BR }
            layoutParams = LinearLayout.LayoutParams(dp(84), dp(84))
        }
        cell.addView(icon); 
        cell.addView(label(app.name, 17f, true, Color.WHITE))
        cell.addView(label(app.tagline, 12f, false, 0xE6FFFFFF.toInt()))
        val outer = LinearLayout(this).apply { setPadding(dp(6), dp(6), dp(6), dp(6)) }
        outer.addView(cell)
        cell.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        return outer
    }

    private fun appRow(app: StoreApp): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat(); colors = intArrayOf(0x4DFFFFFF.toInt(), 0x1AFFFFFF.toInt()); orientation = GradientDrawable.Orientation.TL_BR; setStroke(dp(2), 0xB3FFFFFF.toInt())
            }
            elevation = 0f
            val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(0, dp(8), 0, dp(8)); layoutParams = p
            isClickable = true
            setOnClickListener { pressBounce(this); showDetail(app) }
        }
        val icon = ImageView(this).apply {
            setImageResource(app.iconRes); setColorFilter(Color.WHITE)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat(); colors = app.colors
                orientation = GradientDrawable.Orientation.TL_BR
            }
            layoutParams = LinearLayout.LayoutParams(dp(68), dp(68))
        }
        row.addView(icon); 
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(dp(14), 0, dp(8), 0)
        }
        texts.addView(label(app.name, 18f, true, 0xFF0F172A.toInt()).apply { gravity = Gravity.START })
        texts.addView(label(app.tagline, 13f, false, 0xE6FFFFFF.toInt()).apply { gravity = Gravity.START })
        texts.addView(label("5.0 ★  ·  Free", 12f, true, 0xFFFACC15.toInt()).apply { gravity = Gravity.START })
        row.addView(texts)
        row.addView(label("Install", 14f, true, 0xFF0B0B0F.toInt()).apply {
            background = GradientDrawable().apply { cornerRadius = dp(20).toFloat(); setColor(0xFFA8E6CF.toInt()) }
            setPadding(dp(16), dp(9), dp(16), dp(9))
        })
        return row
    }

    private fun showDetail(app: StoreApp) {
        val card = appCard(app)
        val dialog = android.app.AlertDialog.Builder(this).setView(card).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        card.alpha = 0f; card.scaleX = 0.85f; card.scaleY = 0.85f; card.translationY = dp(60).toFloat()
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
            .setDuration(550).setInterpolator(OvershootInterpolator(1.4f)).start()
    }

    private fun appCard(app: StoreApp): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                colors = app.colors
                orientation = GradientDrawable.Orientation.TL_BR
                setStroke(dp(1), 0x66FFFFFF.toInt())
            }
            elevation = 0f
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(0, dp(14), 0, dp(14)); layoutParams = p
        }
        val icon = ImageView(this).apply {
            setImageResource(app.iconRes); setColorFilter(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
        }
        card.addView(icon); 
        card.addView(label(app.name, 28f, true, Color.WHITE))
        card.addView(label(app.tagline, 15f, false, 0xFFE0F2FE.toInt()))

        val qr = ImageView(this).apply {
            setImageBitmap(qrBitmap(app.downloadUrl, dp(210)))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat(); setColor(Color.WHITE)
            }
            setPadding(dp(12), dp(12), dp(12), dp(12))
            val p = LinearLayout.LayoutParams(dp(234), dp(234))
            p.setMargins(0, dp(16), 0, dp(16)); layoutParams = p
        }
        card.addView(qr); floaty(qr)

        val install = Button(this).apply {
            text = "Install ${app.name}"
            textSize = 17f; typeface = Typeface.create("sans-serif", Typeface.BOLD); setTextColor(0xFF0F172A.toInt())
            background = GradientDrawable().apply {
                cornerRadius = dp(30).toFloat(); setColor(Color.WHITE)
            }
            setPadding(dp(30), dp(14), dp(30), dp(14))
            setOnClickListener {
                pressBounce(this)
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.downloadUrl)))
            }
        }
        card.addView(install)
        val share = Button(this).apply {
            text = "Share QR Link"
            textSize = 14f; setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat(); setColor(0x33FFFFFF.toInt())
                setStroke(dp(1), 0x88FFFFFF.toInt())
            }
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(0, dp(10), 0, 0); layoutParams = p
            setOnClickListener {
                pressBounce(this)
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT,
                        "Install ${app.name} by MD SADIQUL ISLAM:\n${app.downloadUrl}")
                }
                startActivity(Intent.createChooser(send, "Share ${app.name}"))
            }
        }
        card.addView(share)
        return card
    }

    private fun qrBitmap(text: String, size: Int): Bitmap {
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) for (y in 0 until size) {
            bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
        return bitmap
    }

    // ---- Animations: smooth, everywhere ----
    private fun animateIn(view: View, delay: Long) {
        view.alpha = 0f; view.translationY = dp(70).toFloat()
        view.scaleX = 0.92f; view.scaleY = 0.92f
        view.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setStartDelay(delay).setDuration(750)
            .setInterpolator(OvershootInterpolator(1.1f)).start()
    }

    private fun bounce(view: View) {
        ObjectAnimator.ofFloat(view, "translationY", 0f, -dp(3).toFloat(), 0f).apply {
            duration = 1600; repeatCount = ValueAnimator.INFINITE
            interpolator = DecelerateInterpolator(); start()
        }
    }

    private fun floaty(view: View) {
        ObjectAnimator.ofFloat(view, "rotation", -1.2f, 1.2f).apply {
            duration = 2600; repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE; start()
        }
    }

    private fun pulse(view: View) {
        ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.04f, 1f).apply {
            duration = 2200; repeatCount = ValueAnimator.INFINITE; start()
        }
        ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.04f, 1f).apply {
            duration = 2200; repeatCount = ValueAnimator.INFINITE; start()
        }
    }

    private fun pressBounce(view: View) {
        // Jelly: squash, then springy wobble back
        view.animate().scaleX(0.94f).scaleY(0.90f).setDuration(110).withEndAction {
            view.animate().scaleX(1.04f).scaleY(1.06f).setDuration(180)
                .setInterpolator(OvershootInterpolator(3.5f)).withEndAction {
                    view.animate().scaleX(0.99f).scaleY(0.99f).setDuration(140)
                        .setInterpolator(OvershootInterpolator(2.5f)).withEndAction {
                            view.animate().scaleX(1f).scaleY(1f).setDuration(160)
                                .setInterpolator(OvershootInterpolator(2f)).start()
                        }.start()
                }.start()
        }.start()
    }

    private fun label(text: String, size: Float, bold: Boolean, color: Int) = TextView(this).apply {
        this.text = text; textSize = size; gravity = Gravity.CENTER; setTextColor(color)
        typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD)
                   else Typeface.create("sans-serif", Typeface.NORMAL)
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
