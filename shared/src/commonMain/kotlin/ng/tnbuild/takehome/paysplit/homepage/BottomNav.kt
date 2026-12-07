package ng.tnbuild.takehome.paysplit.homepage

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography

data class NavItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
)

@Composable
fun BottomNavPill(
    items: List<NavItem>,
    selectedRoute: String,
    onItemSelected: (NavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = rememberAppTypography()

    // The Large Pill (Concave / Pushed-in effect)
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                // Inner shadow simulation for concave look
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = Color.White,
                    spotColor = Color.Black.copy(alpha = 0.1f),
                ).clip(CircleShape)
                .background(
                    // Subtle gradient to simulate glass edge lighting
                    brush =
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = 0.7f),
                                    Color.White.copy(alpha = 0.9f),
                                ),
                        ),
                )
                // Thin border to catch light
                .then(
                    Modifier.border(
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        shape = CircleShape,
                    ),
                ).padding(8.dp), // Inner padding for the items
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isSelected = selectedRoute == item.route

                NavPillItem(
                    item = item,
                    isSelected = isSelected,
                    typography = typography,
                    onClick = { onItemSelected(item) },
                )
            }
        }
    }
}

@Composable
private fun NavPillItem(
    item: NavItem,
    isSelected: Boolean,
    typography: ng.tnbuild.takehome.paysplit.AppTypography,
    onClick: () -> Unit,
) {
    // Animation for smooth color transitions
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) Colors.Blue500 else Colors.Gray400,
        animationSpec = tween(300),
        label = "IconColor",
    )

    // Animation for the Convex bubble effect
    val elevation by animateFloatAsState(
        targetValue = if (isSelected) 8f else 0f,
        animationSpec = tween(300),
        label = "Elevation",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier =
            Modifier
                .clip(RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ).padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // The Selected Pill (Convex / Bulging effect)
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = elevation.dp,
                        shape = CircleShape,
                        ambientColor = Color.White,
                        spotColor = Colors.Blue500.copy(alpha = 0.3f),
                    ).clip(CircleShape)
                    .background(
                        color = if (isSelected) Color.White else Color.Transparent,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = iconColor,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = item.title,
            style =
                typography.NavText.copy(
                    color = iconColor,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                ),
        )
    }
}
