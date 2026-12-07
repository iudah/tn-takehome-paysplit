package ng.tnbuild.takehome.paysplit

import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun currentDateLabel(): String =
    SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date())
