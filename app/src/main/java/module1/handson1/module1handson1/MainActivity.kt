package module1.handson1.module1handson1

import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

/**
 * Hands-on 2: Multi-Language Support App (Module 1)
 *
 * Internationalization (i18n) demo:
 * - All text lives in string resources: values/ (English, default),
 *   values-te/ (Telugu), values-hi/ (Hindi) and values-es/ (Spanish).
 * - Android automatically picks the folder matching the device locale.
 * - The in-app switcher saves the chosen language and recreates the
 *   activity so every @string is reloaded in the new language.
 */
class MainActivity : AppCompatActivity() {

    // If the user picked a language in the app, apply it before the UI loads.
    // Otherwise the device locale decides, exactly like the course doc asks.
    override fun attachBaseContext(newBase: Context) {
        val saved = newBase.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        super.attachBaseContext(if (saved == null) newBase else wrapLocale(newBase, saved))
    }

    private fun wrapLocale(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.mainScroll)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        styleHeader()
        styleCards()
        setupLanguageButtons()
        animateEntrance()

        val helloButton = findViewById<Button>(R.id.helloButton)
        helloButton.background = gradient(
            intArrayOf(Color.parseColor("#4F46E5"), Color.parseColor("#9333EA")), 18f
        )
        helloButton.setTextColor(Color.WHITE)
        helloButton.elevation = 10f
        addPressEffect(helloButton)
        helloButton.setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_text), Toast.LENGTH_LONG).show()
        }
    }

    // ---------- Language switching ----------

    private fun setupLanguageButtons() {
        val current = resources.configuration.locales[0].language
        val buttons = mapOf(
            R.id.langEnglish to "en",
            R.id.langTelugu to "te",
            R.id.langHindi to "hi",
            R.id.langSpanish to "es"
        )
        for ((id, code) in buttons) {
            val button = findViewById<Button>(id)
            val selected = code == current
            if (selected) {
                button.background = gradient(
                    intArrayOf(Color.parseColor("#4F46E5"), Color.parseColor("#C026D3")), 16f
                )
                button.setTextColor(Color.WHITE)
                button.elevation = 8f
            } else {
                button.background = rounded(Color.WHITE, 16f, Color.parseColor("#C7D2FE"), 2)
                button.setTextColor(Color.parseColor("#4338CA"))
                button.elevation = 2f
            }
            addPressEffect(button)
            button.setOnClickListener { setLanguage(code) }
        }
    }

    private fun setLanguage(languageCode: String) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, languageCode)
            .apply()
        recreate() // reloads every @string resource in the new language
    }

    // ---------- Styling (same polished style as Hands-on 1) ----------

    private fun styleHeader() {
        val header = findViewById<View>(R.id.header)
        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 6000
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                val start = ArgbEvaluator().evaluate(
                    f, Color.parseColor("#312E81"), Color.parseColor("#7C3AED")
                ) as Int
                val end = ArgbEvaluator().evaluate(
                    f, Color.parseColor("#C026D3"), Color.parseColor("#2563EB")
                ) as Int
                header.background = gradient(intArrayOf(start, end), 32f)
            }
        }
        animator.start()

        findViewById<View>(R.id.orb1).background =
            rounded(Color.argb(64, 255, 255, 255), 999f)
        findViewById<View>(R.id.orb2).background =
            rounded(Color.argb(56, 255, 214, 245), 999f)
        floatView(findViewById(R.id.orb1), 14f, 2600)
        floatView(findViewById(R.id.orb2), -12f, 3200)

        findViewById<TextView>(R.id.chip).background =
            rounded(Color.argb(51, 255, 255, 255), 999f, Color.argb(102, 255, 255, 255), 2)
    }

    private fun styleCards() {
        val cardBg = rounded(Color.WHITE, 28f, Color.parseColor("#E3E8F7"), 2)
        findViewById<View>(R.id.greetingCard).background = cardBg
        findViewById<View>(R.id.featuresCard).background =
            rounded(Color.WHITE, 28f, Color.parseColor("#E3E8F7"), 2)
        findViewById<View>(R.id.quoteCard).background =
            rounded(Color.parseColor("#EEF2FF"), 28f, Color.parseColor("#C7D2FE"), 2)
    }

    private fun animateEntrance() {
        val views = listOf(
            findViewById<View>(R.id.header),
            findViewById<View>(R.id.greetingCard),
            findViewById<View>(R.id.featuresCard),
            findViewById<View>(R.id.quoteCard)
        )
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 60f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(550)
                .setStartDelay(index * 130L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun floatView(view: View, distance: Float, duration: Long) {
        ObjectAnimator.ofFloat(view, "translationY", 0f, distance).apply {
            this.duration = duration
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            start()
        }
    }

    private fun addPressEffect(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN ->
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
            }
            false
        }
    }

    private fun gradient(colors: IntArray, radiusDp: Float): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
            cornerRadius = radiusDp * resources.displayMetrics.density
        }
    }

    private fun rounded(
        color: Int,
        radiusDp: Float,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadius = radiusDp * resources.displayMetrics.density
            if (strokeColor != null && strokeWidthDp > 0) {
                setStroke((strokeWidthDp * resources.displayMetrics.density).toInt(), strokeColor)
            }
        }
    }

    companion object {
        private const val PREFS = "settings"
        private const val KEY_LANGUAGE = "language"
    }
}
