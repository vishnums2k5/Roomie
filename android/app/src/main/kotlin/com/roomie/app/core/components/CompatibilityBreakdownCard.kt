package com.roomie.app.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.domain.model.CompatibilityResult

@Composable
fun CompatibilityBreakdownCard(
  result: CompatibilityResult,
  modifier: Modifier = Modifier,
  title: String = "Transparent Compatibility Breakdown",
) {
  val extended = RoomieTheme.extendedColors

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(title, style = MaterialTheme.typography.titleMedium)
          Text(
            text = "Computed from 5 weighted lifestyle pillars — no black box",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        CompatibilityPill(score = result.score)
      }

      if (result.greatMatches.isNotEmpty()) {
        BreakdownSection(
          heading = "Great Matches",
          items = result.greatMatches,
          icon = Icons.Rounded.CheckCircle,
          tint = extended.onMatchHighContainer,
        )
      }
      if (result.discussPoints.isNotEmpty()) {
        BreakdownSection(
          heading = "Good to Discuss",
          items = result.discussPoints,
          icon = Icons.Rounded.Info,
          tint = extended.onMatchMediumContainer,
        )
      }
      if (result.headsUpPoints.isNotEmpty()) {
        BreakdownSection(
          heading = "Heads Up",
          items = result.headsUpPoints,
          icon = Icons.Rounded.WarningAmber,
          tint = extended.onMatchLowContainer,
        )
      }
    }
  }
}

@Composable
private fun BreakdownSection(
  heading: String,
  items: List<String>,
  icon: ImageVector,
  tint: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
            .size(16.dp),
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
