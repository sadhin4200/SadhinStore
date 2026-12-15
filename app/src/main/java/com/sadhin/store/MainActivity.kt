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
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

data class StoreApp(
    val name: String, val tagline: String, val emoji: String,
    val downloadUrl: String, val colors: IntArray
)

/** Sadhin Build — professional, animation-rich app store with QR installs. */
class MainActivity : Activity() {

    private val apps = listOf(
        StoreApp("GestureControl", "Hands-free phone control with hand gestures", "✋",
            "https://github.com/sadhin4200/Guester-control-liquid/releases/download/latest/GestureControl.apk",
            intArrayOf(0xFF0EA5E9.toInt(), 0xFF6366F1.toInt())),
        StoreApp("Karbar", "Seller & delivery marketing app", "🛒",
            "https://github.com/sadhin4200/Karbar/releases/download/latest/Karbar.apk",
            intArrayOf(0xFF0B3D91.toInt(), 0xFFFF9E00.toInt())),
        StoreApp("MemeKeys", "Every alphabet, its own meme sound", "🎹",
            "https://github.com/sadhin4200/MemeKeys/releases/download/latest/MemeKeys.apk",
            intArrayOf(0xFF7C3AED.toInt(), 0xFFDB2777.toInt())),
        StoreApp("Sadhin Build", "This store itself — share it with anyone", "🏪",
            "https://github.com/sadhin4200/SadhinStore/releases/download/latest/SadhinStore.apk",
            intArrayOf(0xFF0F766E.toInt(), 0xFF38BDF8.toInt()))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply {
            background = GradientDrawable().apply {
                colors = intArrayOf(0xFF0B0B0F.toInt(), 0xFF121218.toInt(), 0xFF0B0B0F.toInt())
                orientation = GradientDrawable.Orientation.TL_BR
            }
            isFillViewport = true
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(30), dp(22), dp(30))
        }
        scroll.addView(root)

        val title = label("🔨  Sadhin Build", 30f, true, Color.WHITE)
        val subtitle = label("Featured apps by MD SADIQUL ISLAM", 15f, false, 0xFF7DD3FC.toInt())
        val hint = label("Tap an app — QR code & install link will show", 13f, false, 0xFF94A3B8.toInt())
        root.addView(title); root.addView(subtitle); root.addView(hint)
        animateIn(title, 0); animateIn(subtitle, 120); animateIn(hint, 240)
        pulse(title)

        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("📊 Top charts", "🆕 New", "⭐ Featured").forEach { c ->
            chips.addView(label(c, 14f, true, Color.WHITE).apply {
                background = GradientDrawable().apply { cornerRadius = dp(22).toFloat(); setColor(0xFF23232B.toInt()) }
                setPadding(dp(16), dp(10), dp(16), dp(10))
                val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                lp.setMargins(dp(5), dp(12), dp(5), dp(6)); layoutParams = lp
            })
        }
        root.addView(chips); animateIn(chips, 300)
        val suggested = label("Suggested for You", 22f, true, Color.WHITE).apply { gravity = Gravity.START; setPadding(dp(4), dp(14), 0, dp(4)) }
        root.addView(suggested); animateIn(suggested, 320)
        apps.forEachIndexed { index, app ->
            val row = appRow(app)
            root.addView(row)
            animateIn(row, 350L + index * 150L)
        }
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("🎮\nGames", "▦\nApps", "🔍\nSearch", "👤\nYou").forEachIndexed { i, n ->
            nav.addView(label(n, 13f, i == 1, if (i == 1) 0xFF7DD3FC.toInt() else 0xFFB8B8C4.toInt()).apply {
                if (i == 1) background = GradientDrawable().apply { cornerRadius = dp(24).toFloat(); setColor(0xFF123A5C.toInt()) }
                setPadding(dp(18), dp(8), dp(18), dp(8))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
        }
        root.addView(nav); animateIn(nav, 1100)
        val footer = label("Gaibandha Govt. College · Degree 2nd Year", 13f, false, 0xFF64748B.toInt())
        root.addView(footer); animateIn(footer, 1200)
        setContentView(scroll)
    }

    private fun appRow(app: StoreApp): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat(); setColor(0xFF17171F.toInt())
            }
            elevation = dp(10).toFloat()
            val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(0, dp(8), 0, dp(8)); layoutParams = p
            isClickable = true
            setOnClickListener { pressBounce(this); showDetail(app) }
        }
        val icon = label(app.emoji, 34f, false, Color.WHITE).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat(); colors = app.colors
                orientation = GradientDrawable.Orientation.TL_BR
            }
            layoutParams = LinearLayout.LayoutParams(dp(68), dp(68))
        }
        row.addView(icon); bounce(icon)
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(dp(14), 0, dp(8), 0)
        }
        texts.addView(label(app.name, 21f, true, Color.WHITE).apply { gravity = Gravity.START })
        texts.addView(label(app.tagline, 13f, false, 0xFFB8B8C4.toInt()).apply { gravity = Gravity.START })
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
            elevation = dp(12).toFloat()
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            p.setMargins(0, dp(14), 0, dp(14)); layoutParams = p
        }
        val emoji = label(app.emoji, 44f, false, Color.WHITE)
        card.addView(emoji); bounce(emoji)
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
            text = "⬇  Install ${app.name}"
            textSize = 17f; typeface = Typeface.DEFAULT_BOLD; setTextColor(0xFF0F172A.toInt())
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
        ObjectAnimator.ofFloat(view, "translationY", 0f, -dp(10).toFloat(), 0f).apply {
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
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(260)
                .setInterpolator(OvershootInterpolator(2.2f)).start()
        }.start()
    }

    private fun label(text: String, size: Float, bold: Boolean, color: Int) = TextView(this).apply {
        this.text = text; textSize = size; gravity = Gravity.CENTER; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
