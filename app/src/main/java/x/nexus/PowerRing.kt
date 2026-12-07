package x.nexus
import android.content.Context
import android.graphics.*
import android.view.View

class PowerRing(context: Context, action: () -> Unit) : View(context) {
  private val p = Paint(Paint.ANTI_ALIAS_FLAG)
  init { setOnClickListener { action() }; isFocusable = true; contentDescription = "Ativar painel flutuante" }
  override fun onDraw(c: Canvas) {
    val x = width / 2f; val y = height / 2f; val r = height * .42f
    p.style = Paint.Style.FILL
    p.shader = RadialGradient(x, y, r, intArrayOf(0xFF2A1260.toInt(), BLACK), null, Shader.TileMode.CLAMP)
    c.drawCircle(x, y, r, p)
    p.style = Paint.Style.STROKE; p.shader = SweepGradient(x, y, intArrayOf(BLUE, PURPLE, RED, BLUE), null)
    for ((width, alpha) in listOf(.18f to 45, .09f to 90, .025f to 255)) {
      p.strokeWidth = r * width; p.alpha = alpha; c.drawCircle(x, y, r * .88f, p)
    }
    p.shader = null; p.color = WHITE; p.strokeWidth = r * .05f; p.strokeCap = Paint.Cap.ROUND
    c.drawArc(x - r * .2f, y - r * .45f, x + r * .2f, y - r * .05f, -55f, 290f, false, p)
    c.drawLine(x, y - r * .53f, x, y - r * .28f, p)
    p.style = Paint.Style.FILL; p.textAlign = Paint.Align.CENTER; p.textSize = r * .16f
    c.drawText("Ativar painel", x, y + r * .25f, p); c.drawText("flutuante", x, y + r * .45f, p)
  }
}
