package x.nexus
import android.content.Context
import android.graphics.drawable.*
import android.view.Gravity
import android.widget.*

val PURPLE = 0xFF8B35FF.toInt(); val RED = 0xFFFF294D.toInt(); val BLUE = 0xFF168BFF.toInt()
val BLACK = 0xFF08070D.toInt(); val WHITE = 0xFFF3F2FF.toInt()

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()
fun Context.box(vararg colors: Int, radius: Int = 16, line: Int = 0x558B35FF) =
  GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply { cornerRadius = dp(radius).toFloat(); setStroke(dp(1), line) }
fun LinearLayout.text(s: String, size: Float = 13f) = TextView(context).also {
  it.text = s; it.textSize = size; it.setTextColor(WHITE); it.setPadding(0, context.dp(6), 0, context.dp(4)); addView(it) }
fun Context.chip(s: String, on: Boolean, action: () -> Unit) = TextView(this).apply {
  text = s; setTextColor(WHITE); textSize = 13f; gravity = Gravity.CENTER; setPadding(dp(4), dp(12), dp(4), dp(12))
  background = if (on) box(PURPLE, RED, line = WHITE) else box(0xFF21123A.toInt(), 0xFF120C20.toInt())
  setOnClickListener { action() }
}
fun LinearLayout.grid(names: List<String>, columns: Int, selected: Int, action: (Int) -> Unit) {
  names.chunked(columns).forEachIndexed { r, line ->
    val row = LinearLayout(context)
    line.forEachIndexed { c, name ->
      val i = r * columns + c
      row.addView(context.chip(name, i == selected) { action(i) },
        LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(context.dp(3), context.dp(3), context.dp(3), context.dp(3)) })
    }
    addView(row)
  }
}
fun LinearLayout.slider(name: String, max: Int, start: Int, done: (Int) -> Unit = {}, change: (Int) -> Unit = {}) {
  val label = text("$name   $start")
  addView(SeekBar(context).apply {
    this.max = max
    val back = context.box(0xFF2A2140.toInt(), 0xFF2A2140.toInt()).apply { setSize(0, context.dp(6)) }
    val fill = ClipDrawable(context.box(BLUE, PURPLE, RED, line = 0), Gravity.START, ClipDrawable.HORIZONTAL)
    progressDrawable = LayerDrawable(arrayOf<Drawable>(back, fill)).apply {
      setId(0, android.R.id.background); setId(1, android.R.id.progress) }
    thumb = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(WHITE)
      setStroke(context.dp(4), PURPLE); setSize(context.dp(22), context.dp(22)) }
    splitTrack = false; progress = start
    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
      override fun onProgressChanged(s: SeekBar, p: Int, user: Boolean) { if (user) { label.text = "$name   $p"; change(p) } }
      override fun onStartTrackingTouch(s: SeekBar) {}
      override fun onStopTrackingTouch(s: SeekBar) = done(s.progress)
    })
  }, LinearLayout.LayoutParams(-1, -2))
}
