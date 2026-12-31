package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArgCelesteBright
import com.example.ui.theme.ArgNightBg
import com.example.ui.theme.ArgNightBorder
import com.example.ui.theme.ArgNightOutlineVariant
import com.example.ui.theme.ArgNightSurface
import com.example.ui.theme.ArgNightSurfaceElevated
import com.example.ui.theme.ArgNightSurfaceVariant
import com.example.ui.theme.ArgSolBorder
import com.example.ui.theme.ArgSolCardTint
import com.example.ui.theme.ArgSolContainerDark
import com.example.ui.theme.ArgSolGold
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DarkTextOnCyan
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.EmeraldBadgeFill
import com.example.ui.theme.EmeraldButtonFill
import com.example.ui.theme.EmeraldIncome

/**
 * Componentes visuales centralizados para Malvinas Pro Service.
 * Replican el lenguaje visual azul marino profundo, bordes celestes,
 * botones cian, acentos dorados, verde esmeralda y coral.
 */
object MalvinasStyles {
  val CardShape = RoundedCornerShape(18.dp)
  val InnerCardShape = RoundedCornerShape(14.dp)
  val PillShape = RoundedCornerShape(50)
  val FieldShape = RoundedCornerShape(14.dp)
  val ButtonShape = RoundedCornerShape(50)
  val ActionButtonShape = RoundedCornerShape(14.dp)

  @Composable
  fun cardBrush(
    topColor: Color = ArgNightSurfaceElevated,
    bottomColor: Color = ArgNightSurface,
  ): Brush = Brush.verticalGradient(listOf(topColor, bottomColor))

  @Composable
  fun goldCardBrush(): Brush =
    Brush.verticalGradient(
      listOf(
        Color(0xFF47360A),
        Color(0xFF191D28),
      )
    )

  @Composable
  fun textFieldColors(
    containerColor: Color = Color(0xFF041427),
    focusedBorderColor: Color = ArgCelesteBright,
    unfocusedBorderColor: Color = ArgNightBorder,
  ): TextFieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = containerColor,
      unfocusedContainerColor = containerColor,
      disabledContainerColor = containerColor.copy(alpha = 0.55f),
      focusedBorderColor = focusedBorderColor,
      unfocusedBorderColor = unfocusedBorderColor,
      focusedTextColor = DarkTextPrimary,
      unfocusedTextColor = DarkTextPrimary,
      focusedLabelColor = ArgCelesteBright,
      unfocusedLabelColor = DarkTextSecondary,
      focusedPlaceholderColor = DarkTextSecondary.copy(alpha = 0.85f),
      unfocusedPlaceholderColor = DarkTextSecondary.copy(alpha = 0.75f),
      focusedLeadingIconColor = ArgCelesteBright,
      unfocusedLeadingIconColor = ArgCelesteBright.copy(alpha = 0.88f),
      focusedTrailingIconColor = ArgCelesteBright,
      unfocusedTrailingIconColor = DarkTextSecondary,
      cursorColor = ArgCelesteBright,
    )

  @Composable
  fun switchColors() =
    SwitchDefaults.colors(
      checkedThumbColor = Color(0xFF041A2C),
      checkedTrackColor = ArgCelesteBright,
      checkedBorderColor = ArgCelesteBright,
      uncheckedThumbColor = DarkTextSecondary,
      uncheckedTrackColor = Color(0xFF0D233A),
      uncheckedBorderColor = ArgNightBorder,
    )
}

@Composable
fun CyanGlowDivider(
  modifier: Modifier = Modifier,
  height: Dp = 2.dp,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(height)
        .background(
          Brush.horizontalGradient(
            listOf(
              ArgCelesteBright.copy(alpha = 0.25f),
              ArgCelesteBright.copy(alpha = 0.95f),
              Color(0xFF7CF4FF),
              ArgCelesteBright.copy(alpha = 0.95f),
              ArgCelesteBright.copy(alpha = 0.25f),
            )
          )
        )
  )
}

@Composable
fun MalvinasCard(
  modifier: Modifier = Modifier,
  shape: Shape = MalvinasStyles.CardShape,
  borderColor: Color = ArgNightBorder,
  borderWidth: Dp = 1.dp,
  containerColor: Color = ArgNightSurface,
  useGoldTint: Boolean = false,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = shape,
    color = if (useGoldTint) Color.Transparent else containerColor,
    border = BorderStroke(borderWidth, if (useGoldTint) ArgSolBorder.copy(alpha = 0.78f) else borderColor),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .then(
            if (useGoldTint) {
              Modifier.background(
                Brush.linearGradient(
                  listOf(
                    ArgSolCardTint.copy(alpha = 0.95f),
                    ArgNightSurface,
                  )
                )
              )
            } else {
              Modifier
            }
          )
          .padding(contentPadding),
      content = content,
    )
  }
}

@Composable
fun MalvinasGoldPillChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  selectedContainerColor: Color = ArgSolContainerDark,
  selectedBorderColor: Color = ArgSolBorder,
  selectedContentColor: Color = Color(0xFFFFF4CC),
  unselectedContainerColor: Color = ArgNightBg,
  unselectedBorderColor: Color = ArgNightBorder,
  unselectedContentColor: Color = DarkTextPrimary,
) {
  Surface(
    modifier = modifier.minimumInteractiveComponentSize().heightIn(min = 38.dp),
    shape = MalvinasStyles.PillShape,
    color = if (selected) selectedContainerColor else unselectedContainerColor,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (selected) selectedBorderColor else unselectedBorderColor,
      ),
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = if (selected) ArgSolGold else ArgCelesteBright,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) selectedContentColor else unselectedContentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun MalvinasRoleBadge(
  text: String,
  modifier: Modifier = Modifier,
  containerColor: Color = ArgSolGold,
  contentColor: Color = Color(0xFF1F1600),
  borderColor: Color? = null,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = containerColor,
    border = borderColor?.let { BorderStroke(1.dp, it) },
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = contentColor,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun MalvinasCyanButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  enabled: Boolean = true,
  shape: Shape = MalvinasStyles.PillShape,
  minHeight: Dp = 48.dp,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = shape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = ArgCelesteBright,
        contentColor = DarkTextOnCyan,
        disabledContainerColor = ArgCelesteBright.copy(alpha = 0.35f),
        disabledContentColor = DarkTextOnCyan.copy(alpha = 0.6f),
      ),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun MalvinasGoldButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  enabled: Boolean = true,
  shape: Shape = MalvinasStyles.ActionButtonShape,
  minHeight: Dp = 48.dp,
) {
  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = shape,
    color = if (enabled) ArgSolContainerDark else ArgSolContainerDark.copy(alpha = 0.4f),
    border = BorderStroke(1.dp, ArgSolBorder),
    modifier = modifier.minimumInteractiveComponentSize().heightIn(min = minHeight),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = Color(0xFFFFF2C2),
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFFFF4CC),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun MalvinasWhatsAppButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  enabled: Boolean = true,
  shape: Shape = MalvinasStyles.ActionButtonShape,
  minHeight: Dp = 48.dp,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = shape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = EmeraldButtonFill,
        contentColor = Color.White,
        disabledContainerColor = EmeraldButtonFill.copy(alpha = 0.4f),
        disabledContentColor = Color.White.copy(alpha = 0.6f),
      ),
    border = BorderStroke(1.dp, EmeraldIncome.copy(alpha = 0.65f)),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun MalvinasOutlinedCyanButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  borderColor: Color = ArgCelesteBright.copy(alpha = 0.72f),
  contentColor: Color = ArgCelesteBright,
  enabled: Boolean = true,
  shape: Shape = MalvinasStyles.PillShape,
  minHeight: Dp = 48.dp,
) {
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    shape = shape,
    border = BorderStroke(1.dp, borderColor),
    colors =
      ButtonDefaults.outlinedButtonColors(
        contentColor = contentColor,
        containerColor = Color.Transparent,
      ),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun MalvinasDangerOutlinedButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  shape: Shape = MalvinasStyles.PillShape,
) {
  OutlinedButton(
    onClick = onClick,
    shape = shape,
    border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.85f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralExpense),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun MalvinasSectionIconBadge(
  icon: ImageVector,
  tint: Color = ArgCelesteBright,
  containerColor: Color = ArgNightSurfaceVariant,
  size: Dp = 38.dp,
  iconSize: Dp = 20.dp,
  shape: Shape = RoundedCornerShape(12.dp),
) {
  Surface(
    shape = shape,
    color = containerColor,
    modifier = Modifier.size(size),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(iconSize),
      )
    }
  }
}

@Composable
fun MalvinasActiveDotChip(
  text: String,
  modifier: Modifier = Modifier,
  containerColor: Color = EmeraldBadgeFill,
  contentColor: Color = Color.White,
  borderColor: Color = EmeraldIncome.copy(alpha = 0.65f),
) {
  Surface(
    modifier = modifier,
    shape = CircleShape,
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = contentColor,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun MalvinasQuickActionBanner(
  icon: ImageVector,
  text: String,
  trailingIcon: ImageVector? = null,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = ArgSolContainerDark.copy(alpha = 0.85f),
  borderColor: Color = ArgSolBorder,
  iconTint: Color = Color(0xFFFFEEAA),
  contentColor: Color = Color(0xFFFFF4CC),
) {
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (trailingIcon != null) {
        Icon(
          imageVector = trailingIcon,
          contentDescription = null,
          tint = iconTint.copy(alpha = 0.9f),
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun MalvinasSubtleDivider(modifier: Modifier = Modifier) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(ArgNightOutlineVariant)
  )
}
