package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * Dimensiones calibradas proporcionalmente al diseño compacto de las 11 referencias
 * (pantalla objetivo ~411x914 dp / Samsung Galaxy A31 1080x2400).
 */
object MalvinasStyles {
  val CardShape = RoundedCornerShape(14.dp)
  val InnerCardShape = RoundedCornerShape(10.dp)
  val PillShape = RoundedCornerShape(50)
  val FieldShape = RoundedCornerShape(10.dp)
  val ButtonShape = RoundedCornerShape(50)
  val ActionButtonShape = RoundedCornerShape(10.dp)

  val ScreenHorizontalPadding = 12.dp
  val SectionSpacing = 8.dp
  val DefaultCardPadding = PaddingValues(11.dp)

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
  height: Dp = 1.5.dp,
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
  contentPadding: PaddingValues = MalvinasStyles.DefaultCardPadding,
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

/**
 * Campo compacto de línea única (o multilínea) con borde fino cian/azul marino,
 * evitando el espacio vacío extra que añade OutlinedTextField por defecto.
 */
@Composable
fun MalvinasCompactTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  placeholder: String = "",
  leadingIcon: ImageVector? = null,
  leadingIconTint: Color = ArgCelesteBright,
  trailingContent: (@Composable () -> Unit)? = null,
  showLeadingDivider: Boolean = false,
  readOnly: Boolean = false,
  enabled: Boolean = true,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else 6,
  minHeight: Dp = 39.dp,
  shape: Shape = MalvinasStyles.FieldShape,
  containerColor: Color = Color(0xFF041427),
  focusedBorderColor: Color = ArgCelesteBright,
  unfocusedBorderColor: Color = ArgNightBorder,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  onClickWhenReadOnly: (() -> Unit)? = null,
) {
  var isFocused by remember { mutableStateOf(false) }
  val borderColor = if (isFocused) focusedBorderColor else unfocusedBorderColor
  val borderWidth = if (isFocused) 1.3.dp else 1.dp

  val containerModifier =
    modifier
      .fillMaxWidth()
      .heightIn(min = minHeight)
      .background(if (enabled) containerColor else containerColor.copy(alpha = 0.55f), shape)
      .border(borderWidth, borderColor, shape)
      .let { base ->
        if (readOnly && onClickWhenReadOnly != null) base.clickable(onClick = onClickWhenReadOnly)
        else base
      }
      .padding(horizontal = 10.dp, vertical = if (singleLine) 6.dp else 8.dp)

  Row(
    modifier = containerModifier,
    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = leadingIconTint,
        modifier = Modifier.size(18.dp),
      )
      if (showLeadingDivider) {
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier =
            Modifier.width(1.dp)
              .height(18.dp)
              .background(ArgNightOutlineVariant)
        )
        Spacer(modifier = Modifier.width(8.dp))
      } else {
        Spacer(modifier = Modifier.width(8.dp))
      }
    }

    Box(
      modifier = Modifier.weight(1f),
      contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
    ) {
      if (value.isEmpty() && placeholder.isNotEmpty()) {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
          color = DarkTextSecondary.copy(alpha = 0.85f),
          maxLines = if (singleLine) 1 else 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        enabled = enabled,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        cursorBrush = SolidColor(ArgCelesteBright),
        textStyle =
          LocalTextStyle.current.copy(
            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            color = DarkTextPrimary,
            fontWeight = FontWeight.Medium,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused },
      )
    }

    if (trailingContent != null) {
      Spacer(modifier = Modifier.width(6.dp))
      trailingContent()
    }
  }
}

@Composable
fun MalvinasInlineAddButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  minHeight: Dp = 32.dp,
) {
  Surface(
    onClick = onClick,
    shape = MalvinasStyles.PillShape,
    color = ArgCelesteBright,
    modifier = modifier.heightIn(min = minHeight),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Add,
        contentDescription = null,
        tint = DarkTextOnCyan,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = DarkTextOnCyan,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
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
  horizontalPadding: Dp = 11.dp,
  verticalPadding: Dp = 5.dp,
  minHeight: Dp = 30.dp,
) {
  Surface(
    modifier = modifier.heightIn(min = minHeight),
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
      modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = if (selected) ArgSolGold else ArgCelesteBright,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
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
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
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
  minHeight: Dp = 38.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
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
    contentPadding = contentPadding,
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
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
  minHeight: Dp = 36.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
) {
  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = shape,
    color = if (enabled) ArgSolContainerDark else ArgSolContainerDark.copy(alpha = 0.4f),
    border = BorderStroke(1.dp, ArgSolBorder),
    modifier = modifier.heightIn(min = minHeight),
  ) {
    Row(
      modifier = Modifier.padding(contentPadding),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = Color(0xFFFFF2C2),
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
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
  minHeight: Dp = 36.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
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
    contentPadding = contentPadding,
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(15.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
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
  minHeight: Dp = 36.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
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
    contentPadding = contentPadding,
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(15.dp))
      Spacer(modifier = Modifier.width(5.dp))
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
  minHeight: Dp = 38.dp,
) {
  OutlinedButton(
    onClick = onClick,
    shape = shape,
    border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.85f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralExpense),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    modifier = modifier.heightIn(min = minHeight),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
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
fun MalvinasSectionIconBadge(
  icon: ImageVector,
  tint: Color = ArgCelesteBright,
  containerColor: Color = ArgNightSurfaceVariant,
  size: Dp = 32.dp,
  iconSize: Dp = 17.dp,
  shape: Shape = RoundedCornerShape(9.dp),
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
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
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
        .heightIn(min = 36.dp)
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(10.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(17.dp),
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
          modifier = Modifier.size(16.dp),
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
