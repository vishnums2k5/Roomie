package com.roomie.app.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.roomie.app.core.theme.RoomieTheme
import kotlin.math.abs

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
        horizontal = if (compact) 10.dp else 12.dp,
        vertical = if (compact) 4.dp else 6.dp,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = null,
        modifier = Modifier.size(if (compact) 13.dp else 15.dp),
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
) {
  val extended = RoomieTheme.extendedColors
  Surface(
    modifier = modifier.semantics(mergeDescendants = true) {},
    color = extended.verifiedContainer,
    contentColor = extended.onVerifiedContainer,
    shape = CircleShape,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = null,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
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
    border = if (emphasized) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
    modifier = modifier.heightIn(min = 50.dp),
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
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
      fontWeight = FontWeight.SemiBold,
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
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 28.dp, vertical = 36.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer,
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      shape = CircleShape,
      modifier = Modifier.size(68.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          modifier = Modifier.size(32.dp),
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

/**
 * Renders either a real image URI (local gallery photo / remote URL via Coil)
 * or a crisp curated architectural/portrait gradient card for seeded demo profiles and rooms.
 */
@Composable
fun RoomiePhoto(
  uri: String?,
  label: String,
  modifier: Modifier = Modifier,
  isRoom: Boolean = false,
  cornerRadius: Dp = 0.dp,
) {
  val clipModifier = if (cornerRadius > 0.dp) modifier.clip(RoundedCornerShape(cornerRadius)) else modifier
  val isExternalOrFile = !uri.isNullOrBlank() &&
    (uri.startsWith("content://") || uri.startsWith("file://") || uri.startsWith("http://") || uri.startsWith("https://") || uri.startsWith("/"))

  if (isExternalOrFile) {
    AsyncImage(
      model = uri,
      contentDescription = label,
      contentScale = ContentScale.Crop,
      modifier = clipModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
    )
  } else {
    val paletteKey = uri ?: label
    val palettes = if (isRoom) RoomPalettes else AvatarPalettes
    val (c1, c2, accent) = palettes[abs(paletteKey.hashCode()) % palettes.size]
    val initials = label
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "R" }

    BoxWithConstraints(
      modifier = clipModifier.background(Brush.linearGradient(listOf(c1, c2))),
      contentAlignment = Alignment.Center,
    ) {
      val minSide = minOf(maxWidth, maxHeight)
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (isRoom) {
          drawRoundRect(
            color = accent.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.08f, h * 0.14f),
            size = Size(w * 0.38f, h * 0.42f),
            cornerRadius = CornerRadius(18f, 18f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = w * 0.26f,
            center = Offset(w * 0.82f, h * 0.22f),
          )
          drawRoundRect(
            color = Color.Black.copy(alpha = 0.14f),
            topLeft = Offset(0f, h * 0.72f),
            size = Size(w, h * 0.28f),
            cornerRadius = CornerRadius(0f, 0f),
          )
        } else {
          drawCircle(
            color = accent.copy(alpha = 0.26f),
            radius = w * 0.38f,
            center = Offset(w * 0.85f, h * 0.16f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.12f),
            radius = w * 0.30f,
            center = Offset(w * 0.14f, h * 0.78f),
          )
        }
      }

      if (isRoom) {
        val badgeSize = (minSide * 0.34f).coerceIn(32.dp, 64.dp)
        Surface(
          color = Color.White.copy(alpha = 0.18f),
          shape = CircleShape,
          modifier = Modifier.size(badgeSize),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (abs(paletteKey.hashCode()) % 2 == 0) Icons.Rounded.Apartment else Icons.Rounded.Bed,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(badgeSize * 0.52f),
            )
          }
        }
      } else {
        val badgeSize = (minSide * 0.62f).coerceIn(28.dp, 92.dp)
        val fontSize = (badgeSize.value * 0.36f).coerceIn(12f, 32f).sp
        Surface(
          color = Color.White.copy(alpha = 0.22f),
          shape = CircleShape,
          modifier = Modifier.size(badgeSize),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = initials,
              fontSize = fontSize,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

private val AvatarPalettes = listOf(
  Triple(Color(0xFFC94A32), Color(0xFF7D2315), Color(0xFFFFC4B5)),
  Triple(Color(0xFF0F6B5B), Color(0xFF083B33), Color(0xFF8BE2CF)),
  Triple(Color(0xFF5D4670), Color(0xFF2D1E3B), Color(0xFFE3C4F9)),
  Triple(Color(0xFFB36B1C), Color(0xFF633709), Color(0xFFFFDFB0)),
  Triple(Color(0xFF1F5D7A), Color(0xFF0E3245), Color(0xFF9CDDFC)),
  Triple(Color(0xFF7C3F58), Color(0xFF431C2D), Color(0xFFFFC2D8)),
  Triple(Color(0xFF3E6B48), Color(0xFF1D3A24), Color(0xFFB8E8C2)),
)

private val RoomPalettes = listOf(
  Triple(Color(0xFF254D46), Color(0xFF142B27), Color(0xFFA3E2D5)),
  Triple(Color(0xFF6B3E2E), Color(0xFF361D14), Color(0xFFFFCEBD)),
  Triple(Color(0xFF28435E), Color(0xFF142333), Color(0xFFAAD3F7)),
  Triple(Color(0xFF4A4260), Color(0xFF252033), Color(0xFFD8CEFA)),
  Triple(Color(0xFF5E4E2D), Color(0xFF302613), Color(0xFFF5DFAC)),
)
