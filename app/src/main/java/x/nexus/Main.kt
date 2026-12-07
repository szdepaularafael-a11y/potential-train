package x.nexus
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class Main : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setBackgroundColor(BLACK) }
    root.text("PRISMA X", 36f).gravity = Gravity.CENTER
    root.addView(PowerRing(this) { start() }, LinearLayout.LayoutParams(-1, dp(300)))
    root.text("Os controles aparecem no botão flutuante").gravity = Gravity.CENTER
    setContentView(root)
  }
  private fun start() {
    if (!Settings.canDrawOverlays(this)) {
      startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))); return
    }
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
    startForegroundService(Intent(this, Orb::class.java))
    moveTaskToBack(true)
  }
}
