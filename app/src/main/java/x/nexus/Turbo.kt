package x.nexus
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import rikka.shizuku.Shizuku
import java.util.Locale

// Saturação da tela inteira via Shizuku (permissão de shell)
object Turbo {
  private fun f(v: Float) = String.format(Locale.US, "%.3f", v)

  // saturação (1022) e matriz de cor 4x4 (1015): alteram os pixels da tela inteira
  fun apply(c: Context, s: IntArray) {
    val k = s[9] / 100f; val g = s[10] / 100f; val warm = (s[11] - 50) / 250f
    val t = f((1 - k) / 2)
    run(c, listOf("1022", "f", f(s[0] / 100f)))
    if (s[9] == 100 && s[10] == 100 && s[11] == 50) run(c, listOf("1015", "i32", "0"))
    else {
      val m = listOf(k * g * (1 + warm), 0f, 0f, 0f,  0f, k * g, 0f, 0f,  0f, 0f, k * g * (1 - warm), 0f)
      run(c, listOf("1015", "i32", "1") + (m.map { f(it) } + listOf(t, t, t, "1.000")).flatMap { listOf("f", it) })
    }
  }

  private fun run(c: Context, args: List<String>) {
    fun say(s: String) = Toast.makeText(c, s, Toast.LENGTH_LONG).show()
    try {
      if (!Shizuku.pingBinder()) return say("Abra o Shizuku e inicie o serviço")
      if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
        Shizuku.requestPermission(7); return say("Autorize e tente de novo")
      }
      val m = Shizuku::class.java.getDeclaredMethod("newProcess",
        Array<String>::class.java, Array<String>::class.java, String::class.java)
      m.isAccessible = true
      val proc = m.invoke(null, (listOf("service", "call", "SurfaceFlinger") + args).toTypedArray(), null, null) as Process
      Thread {
        val out = (proc.inputStream.bufferedReader().readText() + proc.errorStream.bufferedReader().readText()).trim()
        proc.waitFor()
        android.os.Handler(c.mainLooper).post { if (out.contains("Error") || out.contains("ffffff")) say("O sistema recusou: $out") }
      }.start()
    } catch (e: Exception) { say("Falhou: ${e.cause?.message ?: e.message}") }
  }
}

