package ng.tnbuild.takehome.paysplit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.dm_sans_regular
import paysplit.shared.generated.resources.inter_medium
import paysplit.shared.generated.resources.inter_regular

@Composable
fun InterFontFamily() =
    FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
    )

@Composable
fun DmSansFontFamily() =
    FontFamily(
        Font(Res.font.dm_sans_regular, FontWeight.Normal),
    )

//  Line height helpers
// "leading-trim: NONE"
private val NoTrim =
    LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )

// "leading-trim: CAP_HEIGHT"
private val CapHeightTrim =
    LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    )

@Immutable
class AppTypography(
    val LargeButton: TextStyle,
    val SmallButton: TextStyle,
    val NavText: TextStyle,
    val CardTitle: TextStyle,
    val CardSubtitle: TextStyle,
    val NotificationText: TextStyle,
    val NotificationTitle: TextStyle,
)

//  Text styles
@Composable
fun rememberAppTypography(): AppTypography {
    val Inter = InterFontFamily()
    val DmSans = DmSansFontFamily()

    return remember {
        AppTypography(
            LargeButton =
                TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                    fontSize = 16.sp,
                    lineHeight = 16.sp, // 100%
                    letterSpacing = 0.em, // 0%
                    textAlign = TextAlign.Center,
                    lineHeightStyle = NoTrim,
                ),
            SmallButton =
                TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 14.sp, // 100%
                    letterSpacing = 0.em,
                    textAlign = TextAlign.Center,
                    lineHeightStyle = NoTrim,
                ),
            NavText =
                TextStyle(
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 12.sp, // 100%
                    letterSpacing = 0.em,
                    lineHeightStyle = NoTrim,
                ),
            CardTitle =
                TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 14.sp, // 100%
                    letterSpacing = 0.em,
                    lineHeightStyle = NoTrim,
                ),
            CardSubtitle =
                TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 12.sp, // 100%
                    letterSpacing = 0.em,
                    lineHeightStyle = NoTrim,
                ),
            NotificationText =
                TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    lineHeight = 27.sp, // explicit px value
                    letterSpacing = 0.em,
                    lineHeightStyle = NoTrim,
                ),
            NotificationTitle =
                TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 14.sp, // 100%
                    letterSpacing = 0.em,
                    lineHeightStyle = CapHeightTrim,
                ),
        )
    }
}
