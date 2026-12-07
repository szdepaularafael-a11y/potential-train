package x.nexus
import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.provider.Settings
import android.view.*
import android.widget.*

class Orb : Service() {
  private lateinit var wm: WindowManager
  private var orb: View? = null
  private var fx: Fx? = null
  private var panel: View? = null
  private var tab = 0
  private val s = IntArray(14)
  private var original = false
  private val prefs by lazy { getSharedPreferences("prisma", MODE_PRIVATE) }
  // sat,tom,força,escuro,calor,vinheta,crt,grão,neon | contraste,ganho,temperatura,barras,prisma
  private fun profile(vararg v: Int) = v
  private val profiles = linkedMapOf(
    "Normal" to profile(100,0,0,0,0,0,0,0,0, 100,100,50,0,0),
    "Cinema IMAX" to profile(130,0,0,5,0,55,0,10,0, 118,100,58,70,0),
    "Anime vivo" to profile(172,0,0,0,0,10,0,0,15, 112,106,46,0,12),
    "Gamer" to profile(160,2,0,0,0,20,0,0,40, 122,104,45,0,0),
    "Neon prisma" to profile(190,0,12,0,0,30,0,0,70, 116,102,42,0,55),
    "Rubi" to profile(150,1,20,0,0,45,0,0,30, 120,100,72,30,0),
    "Oceano" to profile(155,3,12,0,0,25,0,0,35, 110,102,22,0,20),
    "Noite" to profile(88,0,0,30,35,20,0,0,0, 94,90,78,0,0),
    "Retrô CRT" to profile(125,0,0,5,10,50,65,40,0, 115,100,62,25,0),
    "Ultra cor" to profile(200,0,0,0,0,0,0,0,0, 125,104,50,0,0),
    "Preto e branco" to profile(0,0,0,0,0,50,0,30,0, 130,100,50,40,0),
    "HDR look" to profile(145,0,0,0,0,20,0,0,10, 135,108,50,0,0))

  override fun onBind(i: Intent?) = null
  private fun params(w: Int, h: Int, extra: Int = 0) = WindowManager.LayoutParams(w, h,
    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or extra, PixelFormat.TRANSLUCENT)

  override fun onCreate() {
    super.onCreate()
    getSystemService(NotificationManager::class.java)
      .createNotificationChannel(NotificationChannel("orb", "Botão flutuante", NotificationManager.IMPORTANCE_LOW))
    startForeground(1, Notification.Builder(this, "orb").setSmallIcon(R.drawable.icon).setContentTitle("PRISMA X ativo")
      .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, Main::class.java), PendingIntent.FLAG_IMMUTABLE)).build())
    if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
    wm = getSystemService(WindowManager::class.java)
    for (i in s.indices) s[i] = prefs.getInt("s$i", profiles["Normal"]!![i])
    fx = Fx(this, s).also {
      wm.addView(it, params(-1, -1, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS).apply { alpha = 0.8f })
    }
    addOrb()
  }

  private fun addOrb() {
    val v = ImageView(this).apply {
      setImageResource(R.drawable.icon); background = box(BLACK, BLACK, radius = 40); clipToOutline = true
      elevation = dp(8).toFloat() }
    val p = params(dp(58), dp(58)).apply { gravity = Gravity.TOP or Gravity.START; x = dp(8); y = dp(160) }
    var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
    v.setOnTouchListener { _, e ->
      when (e.action) {
        MotionEvent.ACTION_DOWN -> { dx = e.rawX; dy = e.rawY; sx = p.x; sy = p.y; moved = false }
        MotionEvent.ACTION_MOVE -> {
          val x = (e.rawX - dx).toInt(); val y = (e.rawY - dy).toInt()
          if (Math.abs(x) + Math.abs(y) > dp(8)) moved = true
          if (moved) { p.x = sx + x; p.y = sy + y; wm.updateViewLayout(v, p) }
        }
        MotionEvent.ACTION_UP -> if (!moved) { if (panel == null) open() else close() }
      }
      true
    }
    orb = v; wm.addView(v, p)
  }

  private fun save() {
    val e = prefs.edit(); s.indices.forEach { e.putInt("s$it", s[it]) }; e.apply(); fx?.invalidate()
  }
  private fun use(v: IntArray) {
    if (v.size != s.size) return
    v.copyInto(s); original = false; fx?.visibility = View.VISIBLE; save(); Turbo.apply(this, s); open()
  }
  private fun close() { panel?.let { wm.removeView(it) }; panel = null }

  private fun open() {
    close()
    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(16))
      background = box(0xF51D0F33.toInt(), 0xF508070D.toInt(), radius = 26, line = PURPLE) }
    body.text("PRISMA X", 22f)
    body.addView(View(this).apply { background = box(BLUE, PURPLE, RED, line = 0) }, LinearLayout.LayoutParams(-1, dp(3)))
    body.grid(listOf("Perfis", "Imagem", "Efeitos", "Tela"), 4, tab) { tab = it; open() }
    fun fxSlider(name: String, i: Int) = body.slider(name, 100, s[i]) { s[i] = it; save() }
    when (tab) {
      0 -> {
        body.grid(profiles.keys.toList(), 2, -1) { n -> use(profiles.values.elementAt(n)) }
        body.grid(listOf("Salvar o meu", "Usar o meu"), 2, -1) { n ->
          if (n == 0) { prefs.edit().putString("mine", s.joinToString(",")).apply()
            Toast.makeText(this, "Perfil salvo", Toast.LENGTH_SHORT).show() }
          else prefs.getString("mine", null)?.let { m -> use(m.split(",").map { it.toInt() }.toIntArray()) }
        }
      }
      1 -> {
        body.text("Muda os pixels de verdade. Precisa do Shizuku.")
        fun real(name: String, i: Int, max: Int) = body.slider(name, max, s[i], { s[i] = it; save(); Turbo.apply(this, s) })
        real("Saturação", 0, 200); real("Contraste", 9, 150); real("Ganho de luz", 10, 130); real("Temperatura", 11, 100)
      }
      2 -> {
        body.grid(listOf("Roxo", "Rubi", "Azul", "Ciano"), 4, s[1]) { s[1] = it; save(); open() }
        fxSlider("Força do tom", 2); fxSlider("Calor", 4); fxSlider("Vinheta", 5); fxSlider("Barras de cinema", 12)
        fxSlider("Luz prisma", 13); fxSlider("Neon nas bordas", 8); fxSlider("Linhas CRT", 6); fxSlider("Grão de filme", 7)
      }
      else -> {
        fxSlider("Escurecer", 3)
        if (Settings.System.canWrite(this)) body.slider("Brilho do aparelho", 255,
          Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)) {
          Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0)
          Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, it.coerceAtLeast(5))
        } else body.grid(listOf("Permitir controle de brilho"), 1, -1) {
          close(); startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
      }
    }
    body.grid(listOf(if (original) "Voltar filtros" else "Ver original"), 1, -1) {
      original = !original
      fx?.visibility = if (original) View.INVISIBLE else View.VISIBLE
      Turbo.apply(this, if (original) profiles["Normal"]!! else s); open()
    }
    body.grid(listOf("Recolher", "Desligar tudo"), 2, -1) {
      if (it == 0) close() else { profiles["Normal"]!!.copyInto(s); save(); Turbo.apply(this, s); stopSelf() }
    }
    val scroll = ScrollView(this).apply { addView(body) }
    val height = minOf(dp(520), resources.displayMetrics.heightPixels - dp(80))
    panel = scroll; wm.addView(scroll, params(dp(320), height))
  }

  override fun onDestroy() {
    listOfNotNull<View>(panel, orb, fx).forEach { wm.removeView(it) }
    super.onDestroy()
  }
}
