package com.calibre.calculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calibre.calculator.data.preferences.AppDesignStyle
import com.calibre.calculator.data.preferences.ButtonSoundStyle
import com.calibre.calculator.ui.components.ButtonSoundPlayer
import com.calibre.calculator.ui.theme.CalcFontStyle
import com.calibre.calculator.ui.theme.CalibreTheme
import com.calibre.calculator.ui.theme.DisplayFontFamily
import com.calibre.calculator.ui.theme.MonoFontFamily
import com.calibre.calculator.ui.theme.toFontFamily

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    designStyle: AppDesignStyle,
    buttonSoundsEnabled: Boolean,
    buttonSoundStyle: ButtonSoundStyle,
    fontStyle: CalcFontStyle,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectDesignStyle: (AppDesignStyle) -> Unit,
    onToggleSounds: () -> Unit,
    onSelectSoundStyle: (ButtonSoundStyle) -> Unit,
    onSelectFontStyle: (CalcFontStyle) -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalibreTheme.colors
    val view = LocalView.current
    var showLicenses by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header bar with crisp back action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBack)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 26.sp),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
                color = colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- SECTION 1: APPEARANCE ---
        SectionLabel("APPEARANCE")
        Spacer(modifier = Modifier.height(8.dp))
        SettingsCard {
            SettingsToggleRow(
                title = "Dark theme",
                subtitle = if (designStyle == AppDesignStyle.RETRO_3D) {
                    "Dark chassis with warm cream LCD"
                } else {
                    "Obsidian matte editorial mode"
                },
                checked = isDarkTheme,
                onCheckedChange = { onToggleTheme() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SubSectionLabel("Calculator style")
        Spacer(modifier = Modifier.height(6.dp))
        SettingsCard {
            AppDesignStyle.entries.forEachIndexed { index, style ->
                val isSelected = style == designStyle
                OptionRow(
                    title = style.label,
                    subtitle = style.description,
                    selected = isSelected,
                    onClick = { onSelectDesignStyle(style) }
                )
                if (index < AppDesignStyle.entries.lastIndex) {
                    CardDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SubSectionLabel("Font style")
        Spacer(modifier = Modifier.height(6.dp))
        SettingsCard {
            CalcFontStyle.entries.forEachIndexed { index, option ->
                val isSelected = option == fontStyle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFontStyle(option) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.label,
                            style = TextStyle(
                                fontFamily = DisplayFontFamily,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) colors.accent else colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = option.preview,
                            style = TextStyle(
                                fontFamily = option.toFontFamily(),
                                fontSize = 13.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary
                        )
                    }
                    RadioDot(selected = isSelected)
                }
                if (index < CalcFontStyle.entries.lastIndex) {
                    CardDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // --- SECTION 2: SOUND & HAPTICS ---
        SectionLabel("SOUND & HAPTICS")
        Spacer(modifier = Modifier.height(8.dp))
        SettingsCard {
            SettingsToggleRow(
                title = "Button sounds",
                subtitle = "Plays via media volume on every tap",
                checked = buttonSoundsEnabled,
                onCheckedChange = { onToggleSounds() }
            )
            CardDivider()
            SettingsToggleRow(
                title = "Haptic feedback",
                subtitle = "Subtle tactile vibration on keypress",
                checked = hapticsEnabled,
                onCheckedChange = { onToggleHaptics() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SubSectionLabel("Sound profile (tap to preview)")
        Spacer(modifier = Modifier.height(6.dp))
        SettingsCard {
            ButtonSoundStyle.entries.forEachIndexed { index, style ->
                val isSelected = style == buttonSoundStyle
                OptionRow(
                    title = style.label,
                    subtitle = style.description,
                    selected = isSelected,
                    onClick = {
                        onSelectSoundStyle(style)
                        ButtonSoundPlayer.play(view, style)
                    }
                )
                if (index < ButtonSoundStyle.entries.lastIndex) {
                    CardDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // --- SECTION 3: ABOUT ---
        SectionLabel("ABOUT")
        Spacer(modifier = Modifier.height(8.dp))
        SettingsCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Version",
                    style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 15.sp),
                    color = colors.textPrimary
                )
                Text(
                    text = "1.0.0",
                    style = TextStyle(fontFamily = MonoFontFamily, fontSize = 13.sp),
                    color = colors.textSecondary
                )
            }
            CardDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLicenses = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Open-Source Software Statement",
                    style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 15.sp),
                    color = colors.textPrimary
                )
                Text(
                    text = "›",
                    style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 20.sp),
                    color = colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            containerColor = colors.surface,
            title = { Text("Open-Source Software Statement", color = colors.textPrimary) },
            text = {
                Text(
                    text = "Calibre uses Kotlin, Jetpack Compose, AndroidX Lifecycle, and Jetpack DataStore under Apache License 2.0. Typography uses Orbitron, Chakra Petch, DM Mono, Space Grotesk, and Inter via Google Fonts.",
                    color = colors.textSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) {
                    Text("Close", color = colors.accent)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val colors = CalibreTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.hairline, RoundedCornerShape(16.dp))
    ) {
        content()
    }
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        color = CalibreTheme.colors.hairline,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = CalibreTheme.colors.accent,
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}

@Composable
private fun SubSectionLabel(text: String) {
    Text(
        text = text,
        style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium),
        color = CalibreTheme.colors.textSecondary,
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}

@Composable
private fun OptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = CalibreTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = DisplayFontFamily,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (selected) colors.accent else colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 12.sp),
                color = colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        RadioDot(selected = selected)
    }
}

@Composable
private fun RadioDot(selected: Boolean) {
    val colors = CalibreTheme.colors
    Box(
        modifier = Modifier
            .height(20.dp)
            .width(20.dp)
            .clip(RoundedCornerShape(50))
            .border(
                width = 2.dp,
                color = if (selected) colors.accent else colors.textSecondary.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .height(10.dp)
                    .width(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.accent)
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = CalibreTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 15.sp),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 12.sp),
                color = colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.background,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.background,
                uncheckedBorderColor = colors.hairline
            )
        )
    }
}
