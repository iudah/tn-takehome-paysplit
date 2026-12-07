package ng.tnbuild.takehome.paysplit

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun currentDateLabel(): String =
    NSDateFormatter().apply {
        dateFormat = "EEEE, MMM d, yyyy"
    }.stringFromDate(NSDate())
