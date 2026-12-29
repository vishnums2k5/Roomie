package com.roomie.app.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.domain.model.CompatibilityPillar
import com.roomie.app.domain.model.CompatibilityResult

@Composable
fun CompatibilityBreakdownCard(
  result: CompatibilityResult,
  modifier: Modifier = Modifier,
  title: String = "Compatibility Breakdown",
) {
  val extended = RoomieTheme.extendedColors

  DoubleBezelCard(
    modifier = modifier.fillMaxWidth(),
    outerRadius = 26.dp,
    bezelPadding = 4.dp,
    innerPadding = PaddingValues(18.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "5 weighted lifestyle pillars — transparent, zero black box",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      CompatibilityRingGauge(
        score = result.score,
        size = 60.dp,
        strokeWidth = 5.dp,
        showMatchLabel = true,
      )
    }

    if (result.pillars.isNotEmpty()) {
      Spacer(modifier = Modifier.height(16.dp))
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        result.pillars.forEach { pillar ->
          PillarScoreBar(pillar = pillar)
        }
      }
    }

    if (result.greatMatches.isNotEmpty() || result.discussPoints.isNotEmpty() || result.headsUpPoints.isNotEmpty()) {
      Spacer(modifier = Modifier.height(16.dp))
      HorizontalDivider(color = extended.hairlineBorder)
      Spacer(modifier = Modifier.height(14.dp))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      if (result.greatMatches.isNotEmpty()) {
        BreakdownSection(
          heading = "Great Matches",
          items = result.greatMatches,
          icon = Icons.Rounded.CheckCircle,
          tint = extended.onMatchHighContainer,
          container = extended.matchHighContainer.copy(alpha = 0.55f),
        )
      }
      if (result.discussPoints.isNotEmpty()) {
        BreakdownSection(
          heading = "Good to Discuss",
          items = result.discussPoints,
          icon = Icons.Rounded.Info,
          tint = extended.onMatchMediumContainer,
          container = extended.matchMediumContainer.copy(alpha = 0.55f),
        )
      }
      if (result.headsUpPoints.isNotEmpty()) {
        BreakdownSection(
          heading = "Heads Up",
          items = result.headsUpPoints,
          icon = Icons.Rounded.WarningAmber,
          tint = extended.onMatchLowContainer,
          container = extended.matchLowContainer.copy(alpha = 0.55f),
        )
      }
    }
  }
}

@Composable
private fun PillarScoreBar(pillar: CompatibilityPillar) {
  val extended = RoomieTheme.extendedColors
  val clamped = pillar.score.coerceIn(0, 100)
  val barColor = when {
    clamped >= 80 -> extended.emeraldAccent
    clamped >= 60 -> Color(0xFFD97706)
    else -> extended.coralAccent
  }
  val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val progressState = animateFloatAsState(
    targetValue = clamped / 100f,
    animationSpec = RoomieMotion.SpatialDefault,
    label = "pillarProgress",
  )

  Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = pillar.label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "$clamped%",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = barColor,
      )
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .drawWithCache {
          val radius = CornerRadius(size.height / 2f, size.height / 2f)
          onDrawBehind {
            drawRoundRect(
              color = trackColor,
              size = size,
              cornerRadius = radius,
            )
            val fillWidth = (size.width * progressState.value).coerceAtLeast(size.height)
            drawRoundRect(
              color = barColor,
              size = Size(fillWidth, size.height),
              cornerRadius = radius,
            )
          }
        },
    )
  }
}

@Composable
private fun BreakdownSection(
  heading: String,
  items: List<String>,
  icon: ImageVector,
  tint: Color,
  container: Color,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(container)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = heading,
      style = MaterialTheme.typography.labelMedium,
      color = tint,
      fontWeight = FontWeight.Bold,
    )
    items.forEach { text ->
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tint,
          modifier = Modifier
            .padding(top = 2.dp)
            .size(15.dp),
        )
        Text(
          text = text,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}
