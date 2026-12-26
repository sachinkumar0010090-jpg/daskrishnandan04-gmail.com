package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PortalRole
import com.example.data.formatNpr
import com.example.ui.theme.OnRailMuted
import com.example.ui.theme.OnRailText
import com.example.ui.theme.RailAccentGold
import com.example.ui.theme.RailNavy
import com.example.ui.theme.RailNavyContainer
import com.example.ui.theme.StXavierThemeExtras
import com.example.ui.theme.TabularNumberStyle

/**
 * Custom Canvas academic crest matching the St. Xavier Smart adaptive launcher icon.
 */
@Composable
fun StXavierCrest(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    lightBackground: Boolean = false,
) {
    val shieldOuter = if (lightBackground) RailNavy else Color.White
    val shieldInner = if (lightBackground) RailNavyContainer else RailNavy
    val goldAccent = RailAccentGold

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(if (lightBackground) MaterialTheme.colorScheme.secondaryContainer else Color.White.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            val w = this.size.width
            val h = this.size.height

            val outerShield = Path().apply {
                moveTo(w * 0.5f, h * 0.06f)
                lineTo(w * 0.88f, h * 0.20f)
                lineTo(w * 0.88f, h * 0.52f)
                cubicTo(w * 0.88f, h * 0.76f, w * 0.70f, h * 0.89f, w * 0.5f, h * 0.96f)
                cubicTo(w * 0.30f, h * 0.89f, w * 0.12f, h * 0.76f, w * 0.12f, h * 0.52f)
                lineTo(w * 0.12f, h * 0.20f)
                close()
            }
            drawPath(outerShield, color = shieldOuter)

            val innerShield = Path().apply {
                moveTo(w * 0.5f, h * 0.15f)
                lineTo(w * 0.79f, h * 0.26f)
                lineTo(w * 0.79f, h * 0.51f)
                cubicTo(w * 0.79f, h * 0.70f, w * 0.65f, h * 0.81f, w * 0.5f, h * 0.87f)
                cubicTo(w * 0.35f, h * 0.81f, w * 0.21f, h * 0.70f, w * 0.21f, h * 0.51f)
                lineTo(w * 0.21f, h * 0.26f)
                close()
            }
            drawPath(innerShield, color = shieldInner)

            // Gold mortarboard cap diamond
            val cap = Path().apply {
                moveTo(w * 0.5f, h * 0.33f)
                lineTo(w * 0.74f, h * 0.44f)
                lineTo(w * 0.5f, h * 0.55f)
                lineTo(w * 0.26f, h * 0.44f)
                close()
            }
            drawPath(cap, color = goldAccent)

            // Cap base band
            val band = Path().apply {
                moveTo(w * 0.35f, h * 0.50f)
                lineTo(w * 0.35f, h * 0.61f)
                cubicTo(w * 0.43f, h * 0.66f, w * 0.57f, h * 0.66f, w * 0.65f, h * 0.61f)
                lineTo(w * 0.65f, h * 0.50f)
                lineTo(w * 0.5f, h * 0.57f)
                close()
            }
            drawPath(band, color = Color.White)

            // Tassel cord and tip
            drawLine(
                color = goldAccent,
                start = Offset(w * 0.71f, h * 0.45f),
                end = Offset(w * 0.71f, h * 0.61f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = goldAccent,
                radius = w * 0.045f,
                center = Offset(w * 0.71f, h * 0.64f),
            )
            // Subtle bottom highlight arc
            drawArc(
                color = goldAccent.copy(alpha = 0.75f),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.64f),
                size = Size(w * 0.32f, h * 0.14f),
                style = Stroke(width = w * 0.03f, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier,
) {
    val extras = StXavierThemeExtras.colors
    val (bg, fg, dot) = when (status.lowercase()) {
        "paid" -> Triple(extras.successContainer, extras.onSuccessContainer, extras.success)
        "partial" -> Triple(extras.warningContainer, extras.onWarningContainer, extras.warning)
        "overdue" -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            MaterialTheme.colorScheme.error,
        )
        else -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            MaterialTheme.colorScheme.secondary,
        )
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun NprAmountText(
    amountNpr: Long,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = 15.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    includePrefix: Boolean = true,
) {
    Text(
        text = formatNpr(amountNpr, includePrefix = includePrefix),
        modifier = modifier,
        style = TabularNumberStyle.copy(
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = color,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun InitialsAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun SessionPillBadge(
    month: String,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
) {
    val bg = if (darkSurface) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.tertiaryContainer
    val fg = if (darkSurface) OnRailText else MaterialTheme.colorScheme.onTertiaryContainer
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = if (darkSurface) BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(RailAccentGold)
            )
            Text(
                text = "BS 2081 • $month",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun PortalRoleSelector(
    activeRole: PortalRole,
    onRoleSelected: (PortalRole) -> Unit,
    modifier: Modifier = Modifier,
    onDarkRail: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    val bg = if (onDarkRail) RailNavyContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val borderColor = if (onDarkRail) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outlineVariant
    val labelColor = if (onDarkRail) OnRailMuted else MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = if (onDarkRail) OnRailText else MaterialTheme.colorScheme.onSurface

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("portal_role_selector")
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = true },
            color = bg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, borderColor),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Active Portal View",
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = activeRole.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = valueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Switch portal role",
                    tint = valueColor,
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            PortalRole.entries.forEach { role ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = role.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (role == activeRole) FontWeight.Bold else FontWeight.Medium,
                            )
                            Text(
                                text = role.staffTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onRoleSelected(role)
                    },
                    modifier = Modifier.testTag("role_option_${role.wireValue}"),
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.School,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String = "empty_state_action",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onActionClick,
                    modifier = Modifier.testTag(actionTestTag),
                ) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(actionLabel)
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }
    }
}
