package com.roomie.app.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.roomie.app.core.media.RoomiePhotoCatalog
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme

/**
 * Agency-tier Double-Bezel (Doppelrand) card architecture:
 * Outer warm tonal bezel wrapping a crisp inner elevated surface with hairline edge refraction.
 */
@Composable
fun DoubleBezelCard(
  modifier: Modifier = Modifier,
  outerRadius: Dp = 26.dp,
  bezelPadding: Dp = 4.dp,
  innerPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  outerColor: Color = RoomieTheme.extendedColors.bezelOuter,
  innerColor: Color = RoomieTheme.extendedColors.cardCore,
  content: @Composable ColumnScope.() -> Unit,
) {
  val extended = RoomieTheme.extendedColors
  val innerRadius = (outerRadius - bezelPadding).coerceAtLeast(12.dp)
  val interactiveModifier = if (onClick != null) {
    modifier
      .clip(RoundedCornerShape(outerRadius))
      .background(outerColor)
      .roomieBouncyClick(onClick = onClick)
      .padding(bezelPadding)
  } else {
    modifier
      .clip(RoundedCornerShape(outerRadius))
      .background(outerColor)
      .padding(bezelPadding)
  }

  Box(modifier = interactiveModifier) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(innerRadius),
      color = innerColor,
      border = BorderStroke(0.75.dp, extended.hairlineBorder),
      shadowElevation = 1.dp,
    ) {
      Column(
        modifier = Modifier.padding(innerPadding),
        content = content,
      )
    }
  }
}

/**
 * Animated radial compatibility gauge built with Modifier.drawWithCache
 * so draw allocations are cached and sweep animation ticks bypass Composition.
 */
@Composable
fun CompatibilityRingGauge(
  score: Int,
  modifier: Modifier = Modifier,
  size: Dp = 58.dp,
  strokeWidth: Dp = 4.5.dp,
  darkBackdrop: Boolean = false,
  showMatchLabel: Boolean = false,
) {
  val extended = RoomieTheme.extendedColors
  val clamped = score.coerceIn(0, 100)
  val ringColor = when {
    clamped >= 80 -> if (darkBackdrop) Color(0xFF34D399) else extended.emeraldAccent
    clamped >= 60 -> Color(0xFFF59E0B)
    else -> extended.coralAccent
  }
  val trackColor = if (darkBackdrop) {
    Color.White.copy(alpha = 0.20f)
  } else {
    MaterialTheme.colorScheme.surfaceContainerHigh
  }
  val containerFill = if (darkBackdrop) {
    Color(0xCC131211)
  } else {
    MaterialTheme.colorScheme.surfaceContainerLowest
  }
  val textColor = if (darkBackdrop) Color.White else MaterialTheme.colorScheme.onSurface

  val sweepState = animateFloatAsState(
    targetValue = (clamped / 100f) * 360f,
    animationSpec = RoomieMotion.SpatialDefault,
    label = "compatibilitySweep",
  )

  Box(
    modifier = modifier
      .size(size)
      .semantics(mergeDescendants = true) {
        contentDescription = "$clamped percent compatibility match"
      }
      .clip(CircleShape)
      .background(containerFill)
      .drawWithCache {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f + 2.dp.toPx()
        val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
        val topLeft = Offset(inset, inset)
        val trackStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
        val arcStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
        val arcBrush = Brush.sweepGradient(
          colors = listOf(ringColor, ringColor.copy(alpha = 0.85f), ringColor),
        )
        onDrawBehind {
          drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = trackStroke,
          )
          drawArc(
            brush = arcBrush,
            startAngle = -90f,
            sweepAngle = sweepState.value,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = arcStroke,
          )
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$clamped%",
        style = if (size >= 56.dp) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        color = textColor,
        maxLines = 1,
      )
      if (showMatchLabel && size >= 58.dp) {
        Text(
          text = "match",
          fontSize = 9.sp,
          lineHeight = 10.sp,
          fontWeight = FontWeight.SemiBold,
          color = textColor.copy(alpha = 0.78f),
          maxLines = 1,
        )
      }
    }
  }
}

/**
 * High-contrast dark frosted glass badge designed to sit cleanly over real photography.
 */
@Composable
fun GlassPillBadge(
  text: String,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  containerColor: Color = Color(0xB8141210),
  contentColor: Color = Color.White,
  borderColor: Color = Color.White.copy(alpha = 0.18f),
) {
  Surface(
    modifier = modifier.semantics(mergeDescendants = true) {},
    color = containerColor,
    contentColor = contentColor,
    shape = CircleShape,
    border = BorderStroke(0.75.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          modifier = Modifier.size(13.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Compact editorial top header replacing stock Material TopAppBar.
 */
@Composable
fun RoomieEditorialHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  leading: (@Composable () -> Unit)? = null,
  actions: (@Composable RowScope.() -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 18.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (leading != null) {
        leading()
      }
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    if (actions != null) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = actions,
      )
    }
  }
}

/**
 * Circular tactile utility button (48dp touch target, 42dp visual surface) for editorial headers.
 */
@Composable
fun RoomieCircleIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  active: Boolean = false,
  badgeDot: Boolean = false,
) {
  val extended = RoomieTheme.extendedColors
  val container = if (active) MaterialTheme.colorScheme.primary else extended.cardCore
  val tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

  Box(
    modifier = modifier
      .size(44.dp)
      .clip(CircleShape)
      .background(container)
      .border(0.75.dp, if (active) Color.Transparent else extended.hairlineBorder, CircleShape)
      .roomieBouncyClick(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
    if (badgeDot) {
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(9.dp)
          .size(8.dp)
          .clip(CircleShape)
          .background(extended.coralAccentBright),
      )
    }
  }
}

/**
 * Data descriptor for Floating Island Nav items.
 */
data class FloatingNavItem(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val badgeCount: Int = 0,
)

/**
 * Flagship Floating Dark Obsidian Island Bottom Navigation Bar.
 * Floats cleanly above gesture insets with spring-animated selection, crisp labels,
 * unread match counter dot, and subtle haptic feedback.
 */
@Composable
fun RoomieFloatingNavBar(
  items: List<FloatingNavItem>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RoomieTheme.extendedColors

  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 14.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(
          elevation = 16.dp,
          shape = RoundedCornerShape(28.dp),
          ambientColor = Color.Black.copy(alpha = 0.28f),
          spotColor = Color.Black.copy(alpha = 0.28f),
        ),
      shape = RoundedCornerShape(28.dp),
      color = extended.navIslandBg,
      border = BorderStroke(1.dp, extended.navIslandBorder),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEachIndexed { index, item ->
          val isSelected = index == selectedIndex
          val pillBg by animateColorAsState(
            targetValue = if (isSelected) extended.navIslandActivePill else Color.Transparent,
            animationSpec = RoomieMotion.spatialFastSpec(),
            label = "navPillBg",
          )
          val contentTint by animateColorAsState(
            targetValue = if (isSelected) extended.navIslandActiveContent else extended.navIslandInactiveContent,
            animationSpec = RoomieMotion.spatialFastSpec(),
            label = "navTint",
          )
          val iconScaleState = animateFloatAsState(
            targetValue = if (isSelected) 1.08f else 1f,
            animationSpec = RoomieMotion.SpatialFast,
            label = "navIconScale",
          )

          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 50.dp)
              .clip(RoundedCornerShape(22.dp))
              .background(pillBg)
              .semantics(mergeDescendants = true) {
                selected = isSelected
                contentDescription = item.label
              }
              .roomieBouncyClick(
                pressedScale = 0.93f,
                role = Role.Tab,
                showRipple = false,
                onClick = { onSelect(index) },
              )
              .padding(vertical = 6.dp, horizontal = 2.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                  imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = null,
                  tint = if (isSelected) extended.coralAccentBright else contentTint,
                  modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                      val s = iconScaleState.value
                      scaleX = s
                      scaleY = s
                    },
                )
                if (item.badgeCount > 0) {
                  Box(
                    modifier = Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(extended.coralAccentBright)
                      .border(1.dp, extended.navIslandBg, CircleShape),
                  )
                }
              }
              Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun CompatibilityPill(
  score: Int,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val extended = RoomieTheme.extendedColors
  val (container, content) = when {
    score >= 80 -> extended.matchHighContainer to extended.onMatchHighContainer
    score >= 60 -> extended.matchMediumContainer to extended.onMatchMediumContainer
    else -> extended.matchLowContainer to extended.onMatchLowContainer
  }

  Surface(
    modifier = modifier.semantics(mergeDescendants = true) {},
    color = container,
    contentColor = content,
    shape = CircleShape,
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = if (compact) 9.dp else 12.dp,
        vertical = if (compact) 4.dp else 6.dp,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = null,
        modifier = Modifier.size(if (compact) 12.dp else 14.dp),
      )
      Text(
        text = if (compact) "$score%" else "$score% Match",
        style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun VerificationBadge(
  label: String,
  modifier: Modifier = Modifier,
  onDarkPhoto: Boolean = false,
) {
  val extended = RoomieTheme.extendedColors
  Surface(
    modifier = modifier.semantics(mergeDescendants = true) {},
    color = if (onDarkPhoto) Color(0xCC0C3B59) else extended.verifiedContainer,
    contentColor = if (onDarkPhoto) Color(0xFFBAE6FD) else extended.onVerifiedContainer,
    shape = CircleShape,
    border = if (onDarkPhoto) BorderStroke(0.75.dp, Color(0x667DD3FC)) else null,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = null,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun LifestyleTagChip(
  label: String,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  emphasized: Boolean = false,
) {
  Surface(
    modifier = modifier,
    color = if (emphasized) {
      MaterialTheme.colorScheme.secondaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceContainerLow
    },
    contentColor = if (emphasized) {
      MaterialTheme.colorScheme.onSecondaryContainer
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    },
    shape = RoundedCornerShape(10.dp),
    border = if (emphasized) null else BorderStroke(0.75.dp, RoomieTheme.extendedColors.hairlineBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun RoomiePrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.heightIn(min = 52.dp),
    shape = RoundedCornerShape(16.dp),
    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
    ),
    elevation = ButtonDefaults.buttonElevation(
      defaultElevation = 2.dp,
      pressedElevation = 0.dp,
    ),
  ) {
    if (leadingIcon != null) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun RoomieSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    if (trailing != null) {
      Spacer(modifier = Modifier.width(12.dp))
      trailing()
    }
  }
}

@Composable
fun RoomieEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null,
) {
  DoubleBezelCard(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 20.dp),
    innerPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = CircleShape,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(30.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (action != null) {
        Spacer(modifier = Modifier.height(20.dp))
        action()
      }
    }
  }
}

/**
 * Zero-delay hardware-accelerated photography renderer backed by Coil 3 AsyncImage.
 * Zero BoxWithConstraints subcomposition overhead; decodes bundled WebP drawables off-main-thread
 * with automatic ImageDecoder target downsampling and memory caching.
 */
@Composable
fun RoomiePhoto(
  uri: String?,
  label: String,
  modifier: Modifier = Modifier,
  isRoom: Boolean = false,
  cornerRadius: Dp = 0.dp,
) {
  val context = LocalContext.current
  val clipModifier = if (cornerRadius > 0.dp) modifier.clip(RoundedCornerShape(cornerRadius)) else modifier
  val dataModel: Any = if (RoomiePhotoCatalog.isExternalUri(uri)) {
    uri!!
  } else {
    RoomiePhotoCatalog.resolveBundledDrawable(uri, label, isRoom) ?: RoomiePhotoCatalog.heroLivingRes
  }

  AsyncImage(
    model = ImageRequest.Builder(context)
      .data(dataModel)
      .crossfade(false)
      .build(),
    contentDescription = label,
    contentScale = ContentScale.Crop,
    modifier = clipModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
  )
}
