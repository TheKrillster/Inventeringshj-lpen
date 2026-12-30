package se.krillster.inventeringshjalpen

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ReplacementSpan
import android.view.View

/**
 * Inventeringshjälpens utseende – samma familj som Hempanelen (se DESIGN.md):
 * Outfit, benvitt/svart, raka hörn, tunna linjer. Egen accent: signalgul tejp.
 */
object Look {
    class Pal(
        val dark: Boolean,
        val bg: Int,      // botten
        val fg: Int,      // text, siffror, linjer
        val dim: Int,     // dämpad text
        val rule: Int,    // tunna avdelare
        val acc: Int,     // tejpgul
        val ink: Int,     // text på tejp
        val stage: Int,   // ytan runt fotot
    )

    val LIGHT = Pal(false, 0xFFECE7DA.toInt(), 0xFF171412.toInt(), 0xFF5E584E.toInt(), 0x59171412,
        0xFFF6C400.toInt(), 0xFF121010.toInt(), 0xFFD9D3C4.toInt())
    val DARK = Pal(true, 0xFF0B0A09.toInt(), 0xFFF1EBDE.toInt(), 0xFF9A9285.toInt(), 0x59F1EBDE,
        0xFFFFD000.toInt(), 0xFF121010.toInt(), 0xFF000000.toInt())

    var pal: Pal = LIGHT
        private set

    /** "light", "dark" eller "system" (som telefonen). */
    fun resolve(ctx: Context): Pal {
        val dark = when (Store.getTheme(ctx)) {
            "light" -> false
            "dark" -> true
            else -> (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        }
        pal = if (dark) DARK else LIGHT
        return pal
    }

    private val fonts = HashMap<Int, Typeface>()

    /** Outfit 500, 600 eller 700. */
    fun font(ctx: Context, weight: Int): Typeface = fonts.getOrPut(weight) {
        try { Typeface.createFromAsset(ctx.assets, "fonts/Outfit-$weight.ttf") } catch (e: Exception) { Typeface.DEFAULT_BOLD }
    }

    /** Stora rubriker: lite luftigare än Outfits egna mellanrum. */
    const val BIG_TRACK = -0.035f
    const val BIG_WORD = 0.05f

    private val digitFix = HashMap<Typeface, Array<FloatArray>>()

    /**
     * Gör alla siffror exakt lika höga som "1" (som rakaSiffror() i Hempanelen).
     * Runda siffror ritas annars lite över och under raka. För varje siffra:
     * skala k = h1 / (över + under), flytta upp med under * k, med baslinjen som ankare.
     */
    fun raka(s: CharSequence, tf: Typeface): CharSequence {
        val fix = digitFix.getOrPut(tf) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = 1000f }
            val r = Rect()
            p.getTextBounds("1", 0, 1, r)
            val h = -r.top.toFloat()
            Array(10) { i ->
                p.getTextBounds("$i", 0, 1, r)
                val up = -r.top.toFloat(); val down = r.bottom.toFloat()
                val k = if (h > 0 && up + down > 0) h / (up + down) else 1f
                floatArrayOf(k, down / 1000f)
            }
        }
        val out = SpannableString(s)
        for (i in s.indices) {
            val c = s[i]
            if (c in '0'..'9') {
                val f = fix[c - '0']
                if (f[0] in 0.8f..1.2f) out.setSpan(RakSiffra(f[0], f[1]), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return out
    }

    private class RakSiffra(val k: Float, val downEm: Float) : ReplacementSpan() {
        override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
            if (fm != null) paint.getFontMetricsInt(fm)
            return Math.round(paint.measureText(text, start, end))
        }
        override fun draw(c: Canvas, text: CharSequence, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
            c.save()
            c.translate(x, y - downEm * paint.textSize * k)
            c.scale(1f, k)
            c.drawText(text, start, end, 0f, 0f, paint)
            c.restore()
        }
    }

    /**
     * Ritar en tejpbit med siffra (samma som på fotot).
     * found = appen hittade (gul tejp, mörk siffra); annars tillagd av dig (mörk tejp, gul kant och siffra).
     */
    fun drawTag(c: Canvas, cx: Float, cy: Float, label: String, found: Boolean, textSize: Float,
                fill: Paint, stroke: Paint, text: Paint, typeface: Typeface) {
        text.typeface = typeface
        text.textSize = textSize
        text.textAlign = Paint.Align.CENTER
        val w = text.measureText(label) + textSize * 0.55f
        val h = textSize * 1.28f
        val l = cx - w / 2; val t = cy - h / 2; val r = cx + w / 2; val b = cy + h / 2
        fill.style = Paint.Style.FILL
        stroke.style = Paint.Style.STROKE
        if (found) {
            fill.color = pal.acc; c.drawRect(l, t, r, b, fill)
            stroke.color = pal.ink; stroke.strokeWidth = textSize * 0.09f; c.drawRect(l, t, r, b, stroke)
            text.color = pal.ink
        } else {
            fill.color = pal.ink; c.drawRect(l, t, r, b, fill)
            stroke.color = pal.acc; stroke.strokeWidth = textSize * 0.16f; c.drawRect(l, t, r, b, stroke)
            text.color = pal.acc
        }
        c.drawText(label, cx, cy - (text.ascent() + text.descent()) / 2, text)
    }
}

/** Liten tejpbit som förklaring ("642 hittade", "8 tillagda av dig"). */
class TagSample(ctx: Context, private val found: Boolean, private val label: String) : View(ctx) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tf = Look.font(ctx, 700)
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        Look.drawTag(c, width / 2f, height / 2f, label, found, height / 1.6f, fill, stroke, text, tf)
    }
}
