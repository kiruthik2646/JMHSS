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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.appColors

enum class BadgeTone {
  NEUTRAL,
  NAVY,
  INFO,
  SUCCESS,
  WARNING,
  ERROR
}

data class PremiumTabItem(
  val title: String,
  val icon: ImageVector,
  val testTag: String? = null,
  val badgeCount: Int = 0
)

@Composable
fun PremiumCard(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  containerColor: Color = MaterialTheme.appColors.cardBackground,
  borderColor: Color = MaterialTheme.appColors.border,
  cornerRadius: Dp = 16.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val cardModifier = if (onClick != null) {
    modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(cornerRadius))
      .clickable(onClick = onClick)
  } else {
    modifier.fillMaxWidth()
  }

  Card(
    modifier = cardModifier,
    shape = RoundedCornerShape(cornerRadius),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
    border = BorderStroke(1.dp, borderColor)
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun PremiumSubCard(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(12.dp),
  containerColor: Color = MaterialTheme.appColors.subCardBackground,
  borderColor: Color = MaterialTheme.appColors.border,
  cornerRadius: Dp = 12.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val shape = RoundedCornerShape(cornerRadius)
  val surfaceMod = if (onClick != null) {
    modifier
      .fillMaxWidth()
      .clip(shape)
      .clickable(onClick = onClick)
  } else {
    modifier.fillMaxWidth()
  }

  Surface(
    modifier = surfaceMod,
    shape = shape,
    color = containerColor,
    border = BorderStroke(1.dp, borderColor)
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  icon: ImageVector? = null,
  trailing: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f)
    ) {
      if (icon != null) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.appColors.secondaryBlueContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
      }
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.appColors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.appColors.textSecondary
          )
        }
      }
    }
    if (trailing != null) {
      Spacer(modifier = Modifier.width(8.dp))
      trailing()
    }
  }
}

@Composable
fun KpiMetricTile(
  label: String,
  value: String,
  subtitle: String? = null,
  icon: ImageVector? = null,
  tone: BadgeTone = BadgeTone.NAVY,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val (accent, badgeBg) = when (tone) {
    BadgeTone.SUCCESS -> colors.success to colors.successContainer
    BadgeTone.WARNING -> colors.warning to colors.warningContainer
    BadgeTone.ERROR -> colors.error to colors.errorContainer
    BadgeTone.INFO -> colors.secondaryBlue to colors.infoContainer
    BadgeTone.NEUTRAL -> colors.textSecondary to colors.subCardBackground
    BadgeTone.NAVY -> MaterialTheme.colorScheme.primary to colors.secondaryBlueContainer
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = colors.cardBackground,
    border = BorderStroke(1.dp, colors.border)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        if (icon != null) {
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(badgeBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
fun StatusBadgePill(
  text: String,
  tone: BadgeTone = BadgeTone.INFO,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val (bg, fg) = when (tone) {
    BadgeTone.SUCCESS -> colors.successContainer to colors.success
    BadgeTone.WARNING -> colors.warningContainer to colors.warning
    BadgeTone.ERROR -> colors.errorContainer to colors.error
    BadgeTone.INFO -> colors.infoContainer to colors.secondaryBlue
    BadgeTone.NAVY -> colors.secondaryBlueContainer to MaterialTheme.colorScheme.primary
    BadgeTone.NEUTRAL -> colors.subCardBackground to colors.textSecondary
  }

  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bg,
    modifier = modifier
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = fg,
          modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun PremiumRoleHeader(
  title: String,
  subtitle: String,
  roleLabel: String? = null,
  icon: ImageVector,
  trailingContent: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val headerBrush = Brush.linearGradient(
    colors = if (colors.isDark) {
      listOf(colors.headerNavy, colors.subCardBackground)
    } else {
      listOf(colors.headerNavy, colors.secondaryBlue)
    }
  )
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = Color.Transparent,
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .background(headerBrush)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          if (!roleLabel.isNullOrBlank()) {
            Text(
              text = roleLabel.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
              ),
              color = colors.headerSubtleText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.headerOnNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.headerSubtleText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
      if (trailingContent != null) {
        Spacer(modifier = Modifier.width(8.dp))
        trailingContent()
      }
    }
  }
}

@Composable
fun PremiumScrollableTabBar(
  tabs: List<PremiumTabItem>,
  selectedIndex: Int,
  onSelectTab: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  Column(modifier = modifier.fillMaxWidth()) {
    ScrollableTabRow(
      selectedTabIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0)),
      containerColor = colors.cardBackground,
      contentColor = MaterialTheme.colorScheme.primary,
      edgePadding = 12.dp,
      divider = {},
      indicator = { tabPositions ->
        val idx = selectedIndex.coerceIn(0, (tabPositions.size - 1).coerceAtLeast(0))
        if (tabPositions.isNotEmpty()) {
          TabRowDefaults.SecondaryIndicator(
            modifier = Modifier.tabIndicatorOffset(tabPositions[idx]),
            height = 2.5.dp,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    ) {
      tabs.forEachIndexed { index, tab ->
        val isSelected = selectedIndex == index
        val fgColor = if (isSelected) MaterialTheme.colorScheme.primary else colors.textSecondary
        Tab(
          selected = isSelected,
          onClick = { onSelectTab(index) },
          modifier = if (tab.testTag != null) Modifier.testTag(tab.testTag) else Modifier,
          selectedContentColor = MaterialTheme.colorScheme.primary,
          unselectedContentColor = colors.textSecondary,
          text = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = tab.title,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontSize = 13.sp,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = fgColor,
                maxLines = 1
              )
              if (tab.badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else colors.secondaryBlue)
                    .padding(horizontal = 6.dp, vertical = 1.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "${tab.badgeCount}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onPrimary
                  )
                }
              }
            }
          }
        )
      }
    }
    HorizontalDivider(thickness = 1.dp, color = colors.border)
  }
}

@Composable
fun PremiumFixedTabBar(
  tabs: List<PremiumTabItem>,
  selectedIndex: Int,
  onSelectTab: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  Column(modifier = modifier.fillMaxWidth()) {
    TabRow(
      selectedTabIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0)),
      containerColor = colors.cardBackground,
      contentColor = MaterialTheme.colorScheme.primary,
      divider = {},
      indicator = { tabPositions ->
        val idx = selectedIndex.coerceIn(0, (tabPositions.size - 1).coerceAtLeast(0))
        if (tabPositions.isNotEmpty()) {
          TabRowDefaults.SecondaryIndicator(
            modifier = Modifier.tabIndicatorOffset(tabPositions[idx]),
            height = 2.5.dp,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    ) {
      tabs.forEachIndexed { index, tab ->
        val isSelected = selectedIndex == index
        val fgColor = if (isSelected) MaterialTheme.colorScheme.primary else colors.textSecondary
        Tab(
          selected = isSelected,
          onClick = { onSelectTab(index) },
          modifier = if (tab.testTag != null) Modifier.testTag(tab.testTag) else Modifier,
          text = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = tab.title,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontSize = 13.sp,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        )
      }
    }
    HorizontalDivider(thickness = 1.dp, color = colors.border)
  }
}

@Composable
fun PremiumChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val bg = if (selected) MaterialTheme.colorScheme.primary else colors.cardBackground
  val fg = if (selected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary
  val border = if (selected) MaterialTheme.colorScheme.primary else colors.border

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = fg,
          modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        ),
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun PremiumPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  containerColor: Color = MaterialTheme.colorScheme.primary
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = containerColor,
      contentColor = MaterialTheme.colorScheme.onPrimary
    ),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    modifier = modifier.defaultMinSize(minHeight = 48.dp)
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun PremiumSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  contentColor: Color = MaterialTheme.colorScheme.primary,
  borderColor: Color = MaterialTheme.appColors.border
) {
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, borderColor),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    modifier = modifier.defaultMinSize(minHeight = 48.dp)
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(17.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  description: String,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  PremiumCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(colors.subCardBackground),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.textSecondary,
          modifier = Modifier.size(24.dp)
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = colors.textPrimary,
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun premiumOutlinedTextFieldColors(): TextFieldColors {
  val colors = MaterialTheme.appColors
  return OutlinedTextFieldDefaults.colors(
    focusedBorderColor = colors.secondaryBlue,
    unfocusedBorderColor = colors.border,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = colors.textSecondary,
    cursorColor = colors.secondaryBlue,
    focusedTextColor = colors.textPrimary,
    unfocusedTextColor = colors.textPrimary,
    focusedContainerColor = colors.cardBackground,
    unfocusedContainerColor = colors.cardBackground,
    errorBorderColor = colors.error,
    errorLabelColor = colors.error
  )
}

@Composable
fun DialogHeader(
  title: String,
  subtitle: String? = null,
  icon: ImageVector,
  onClose: (() -> Unit)? = null,
  closeIcon: ImageVector? = null
) {
  val colors = MaterialTheme.appColors
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f)
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(colors.secondaryBlueContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = colors.textPrimary
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
          )
        }
      }
    }
    if (onClose != null && closeIcon != null) {
      androidx.compose.material3.IconButton(onClick = onClose) {
        Icon(closeIcon, contentDescription = "Close", tint = colors.textSecondary)
      }
    }
  }
}
