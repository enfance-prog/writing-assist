package com.enfance.mushroomai.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.enfance.mushroomai.R

@Composable
fun EnfanceScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EnfanceColors.Secondary50),
    ) {
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            EnfanceColors.Secondary200.copy(alpha = 0.45f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 80.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            EnfanceColors.Primary200.copy(alpha = 0.35f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        content()
    }
}

@Composable
fun EnfanceHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    applyTopWindowInsets: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val topInsetModifier = if (applyTopWindowInsets) {
        Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
    } else {
        Modifier
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(topInsetModifier),
        color = EnfanceColors.SurfaceGlass,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.ic_enfance_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = EnfanceColors.Primary600,
                )
            }
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(
                        text = actionLabel,
                        color = EnfanceColors.Sage,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun EnfanceGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = EnfanceColors.SurfaceGlass,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, EnfanceColors.BeigeBorder.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content,
        )
    }
}

@Composable
fun EnfancePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = EnfanceColors.Primary500,
            contentColor = EnfanceColors.Background,
            disabledContainerColor = EnfanceColors.Primary200,
            disabledContentColor = EnfanceColors.TextMuted,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp,
        ),
        content = content,
    )
}

@Composable
fun EnfanceSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = PillShape,
        border = BorderStroke(1.dp, EnfanceColors.Primary500),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = EnfanceColors.Primary500,
            disabledContentColor = EnfanceColors.TextMuted,
        ),
        content = content,
    )
}

@Composable
fun EnfanceOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = PillShape,
        border = BorderStroke(1.dp, EnfanceColors.Sage),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = EnfanceColors.Sage,
            disabledContentColor = EnfanceColors.TextMuted,
        ),
        content = content,
    )
}

@Composable
fun EnfanceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    minLines: Int = 1,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label,
        placeholder = placeholder,
        minLines = minLines,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EnfanceColors.Primary500,
            unfocusedBorderColor = EnfanceColors.BeigeBorder,
            focusedContainerColor = EnfanceColors.Background,
            unfocusedContainerColor = EnfanceColors.SurfaceGlass,
            cursorColor = EnfanceColors.Primary500,
            focusedTextColor = EnfanceColors.WarmBrown,
            unfocusedTextColor = EnfanceColors.WarmBrown,
        ),
    )
}

@Composable
fun EnfanceSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = EnfanceColors.Sage,
    )
}

@Composable
fun EnfancePresetChip(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        enabled = enabled,
        shape = PillShape,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = EnfanceColors.Secondary100,
            labelColor = EnfanceColors.Sage,
            disabledContainerColor = EnfanceColors.Secondary100.copy(alpha = 0.5f),
            disabledLabelColor = EnfanceColors.TextMuted,
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = EnfanceColors.BeigeBorder.copy(alpha = 0.5f),
        ),
    )
}

@Composable
fun EnfanceFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = PillShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = EnfanceColors.Primary100,
            selectedLabelColor = EnfanceColors.Primary700,
            containerColor = EnfanceColors.Background,
            labelColor = EnfanceColors.Sage,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = EnfanceColors.BeigeBorder,
            selectedBorderColor = EnfanceColors.Primary500,
        ),
    )
}

@Composable
fun EnfanceDivider() {
    HorizontalDivider(color = EnfanceColors.Border)
}

@Composable
fun EnfanceProgressBar(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
) {
    if (progress != null) {
        LinearProgressIndicator(
            modifier = modifier.fillMaxWidth(),
            progress = progress,
            color = EnfanceColors.Primary500,
            trackColor = EnfanceColors.Primary100,
        )
    } else {
        LinearProgressIndicator(
            modifier = modifier.fillMaxWidth(),
            color = EnfanceColors.Primary500,
            trackColor = EnfanceColors.Primary100,
        )
    }
}

@Composable
fun EnfanceLoadingIndicator(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        modifier = modifier,
        color = EnfanceColors.Primary500,
        trackColor = EnfanceColors.Primary100,
    )
}
