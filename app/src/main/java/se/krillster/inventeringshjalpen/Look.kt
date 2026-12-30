package se.krillster.inventeringshjalpen

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View

/**
 * Inventeringshjälpens utseende – samma familj som Hempanelen (se DESIGN.md):
 * Inter Tight, benvitt/svart, raka hörn, tunna linjer. Egen accent: signalgul tejp.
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

    /** Inter Tight 500, 600 eller 700. */
    fun font(ctx: Context, weight: Int): Typeface = fonts.getOrPut(weight) {
        try { Typeface.createFromAsset(ctx.assets, "fonts/InterTight-$weight.ttf") } catch (e: Exception) { Typeface.DEFAULT_BOLD }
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
