package com.m8droid.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

object AppHeaderLayout {
    /** Keeps the title and icons below the status bar and camera cutout. */
    const val reservesTopCutoutSpace = true
    const val contentHeightDp = 44
    const val showsInlineSaveButton = false
    const val horizontalPaddingDp = 12
    const val actionGapDp = 12
    const val iconHitSizeDp = 32
}

private val headerInsetSides: WindowInsetsSides =
    if (AppHeaderLayout.reservesTopCutoutSpace) {
        WindowInsetsSides.Horizontal + WindowInsetsSides.Top
    } else {
        WindowInsetsSides.Horizontal
    }

@Composable
fun AppHeaderBar(
    subtitle: String,
    onLoad: () -> Unit,
    onSave: (() -> Unit)? = null,
    dirty: Boolean = false,
    onSettings: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    onAcademy: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Background first, so the panel colour runs up behind the status bar.
            .background(AppTheme.BgPanel)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(headerInsetSides))
            .height(AppHeaderLayout.contentHeightDp.dp)
            .testTag(LayoutTestTags.HEADER_CONTENT)
            .padding(horizontal = AppHeaderLayout.horizontalPaddingDp.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Title group — clean wordmark with optional context subtitle
        Text(
            text = "M8",
            color = AppTheme.AccentGreen,
            fontSize = AppTheme.FontTitle,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
        )
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.width(AppTheme.SpaceMd))
            Box(
                modifier = Modifier
                    .height(16.dp)
                    .width(1.dp)
                    .background(AppTheme.BorderHi),
            )
            Spacer(Modifier.width(AppTheme.SpaceMd))
            Text(
                text = subtitle,
                color = AppTheme.TextDim,
                fontSize = AppTheme.FontBody,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.weight(1f))

        // Action icons — evenly spaced
        HeaderIconButton(description = "Files", onClick = onLoad, tint = AppTheme.TextNormal) { c ->
            AppLoadIcon(tint = c, size = 20.dp)
        }
        Spacer(Modifier.width(AppHeaderLayout.actionGapDp.dp))
        HeaderIconButton(description = "Settings", onClick = onSettings, tint = AppTheme.TextNormal) { c ->
            AppSystemIcon(tint = c, size = 20.dp)
        }
        Spacer(Modifier.width(AppHeaderLayout.actionGapDp.dp))
        HeaderIconButton(description = "Help", onClick = onHelp, tint = AppTheme.TextNormal) { c ->
            AppHelpIcon(tint = c, size = 20.dp)
        }
        if (onAcademy != null) {
            Spacer(Modifier.width(AppHeaderLayout.actionGapDp.dp))
            HeaderIconButton(description = "Academy", onClick = onAcademy, tint = AppTheme.AccentMagenta) { c ->
                Text(
                    text = "♟",
                    color = c,
                    fontSize = AppTheme.FontHeading,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
        if (onClose != null) {
            Spacer(Modifier.width(AppHeaderLayout.actionGapDp.dp))
            HeaderIconButton(description = "Close", onClick = onClose, tint = AppTheme.TextDim) { c ->
                Text(
                    text = "✕",
                    color = c,
                    fontSize = AppTheme.FontHeading,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

@Composable
private fun HeaderIconButton(
    description: String,
    onClick: () -> Unit,
    tint: Color,
    content: @Composable (Color) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(AppHeaderLayout.iconHitSizeDp.dp)
            .clip(RoundedCornerShape(AppTheme.CornerSm))
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        content(tint)
    }
}