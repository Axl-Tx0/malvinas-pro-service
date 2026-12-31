package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgSolGold

@Composable
fun AlbicelesteRibbonStripe(
  modifier: Modifier = Modifier,
  height: Dp = 3.dp,
  showSunBadge: Boolean = true,
) {
  val effectiveHeight = height.coerceAtMost(3.dp)
  Canvas(modifier = modifier.fillMaxWidth().height(effectiveHeight)) {
    drawRect(
      brush =
        Brush.horizontalGradient(
          colors =
            listOf(
              ArgCelesteBright.copy(alpha = 0.18f),
              ArgCelesteBright.copy(alpha = 0.85f),
              Color(0xFF7CF4FF),
              ArgCelesteBright.copy(alpha = 0.85f),
              ArgCelesteBright.copy(alpha = 0.18f),
            )
        )
    )
    if (showSunBadge) {
      val center = Offset(size.width / 2f, size.height / 2f)
      drawCircle(
        color = ArgSolGold,
        radius = (size.height * 0.45f).coerceAtLeast(2.2f),
        center = center,
      )
    }
  }
}
