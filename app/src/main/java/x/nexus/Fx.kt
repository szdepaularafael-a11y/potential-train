package x.nexus
import android.content.Context
import android.graphics.*
import android.view.View

// s: saturação, cor, tom, escurecer, quente, vinheta, linhas, grão, brilho neon
class Fx(context: Context, private val s: IntArray) : View(context) {
  private val p = Paint()
  private val noise = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).also { b ->
    val r = java.util.Random(1)
    for (x in 0 until 128) for (y in 0 until 128) { val g = r.nextInt(256); b.setPixel(x, y, Color.rgb(g, g, g)) }
  }
  private val tones = intArrayOf(PURPLE, RED, BLUE, 0xFF1FF5DC.toInt())
  private fun a(c: Int, alpha: Int) = (c and 0xFFFFFF) or (alpha.coerceIn(0, 255) shl 24)

  override fun onDraw(c: Canvas) {
    val w = width.toFloat(); val h = height.toFloat(); val tone = tones[s[1]]
    c.drawColor(a(tone, s[2] * 80 / 100))
    c.drawColor(a(0xFF8A00, s[4] * 80 / 100))
    c.drawColor(a(0, s[3] * 180 / 100))
    p.shader = RadialGradient(w / 2, h / 2, h * .62f, intArrayOf(0, 0, a(0, s[5] * 230 / 100)),
      floatArrayOf(0f, .55f, 1f), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, w, h, p)
    val edge = w * .12f; val glow = a(tone, s[8] * 170 / 100)
    for (left in listOf(true, false)) {
      val x = if (left) 0f else w
      val inner = if (left) edge else w - edge
      p.shader = LinearGradient(x, 0f, inner, 0f, glow, a(tone, 0), Shader.TileMode.CLAMP)
      c.drawRect(minOf(x, inner), 0f, maxOf(x, inner), h, p)
    }
    if (s[13] > 0) {
      p.shader = LinearGradient(0f, 0f, w, h, intArrayOf(a(BLUE, s[13] * 90 / 100), 0, 0, a(RED, s[13] * 90 / 100)),
        floatArrayOf(0f, .4f, .6f, 1f), Shader.TileMode.CLAMP)
      c.drawRect(0f, 0f, w, h, p)
    }
    p.shader = null; p.color = Color.BLACK
    val bar = h * s[12] / 800f
    c.drawRect(0f, 0f, w, bar, p); c.drawRect(0f, h - bar, w, h, p)
    p.color = a(0, s[6] * 110 / 100)
    var y = 0f
    if (s[6] > 0) while (y < h) { c.drawRect(0f, y, w, y + 2, p); y += 6 }
    if (s[7] > 0) {
      p.shader = BitmapShader(noise, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT); p.alpha = s[7] * 45 / 100
      c.drawRect(0f, 0f, w, h, p); p.alpha = 255
    }
  }
}
