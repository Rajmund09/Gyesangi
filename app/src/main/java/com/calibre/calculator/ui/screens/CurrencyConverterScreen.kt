package com.calibre.calculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calibre.calculator.domain.currency.CurrencyInfo
import com.calibre.calculator.domain.currency.CurrencyRepository
import com.calibre.calculator.ui.components.CalculatorButton
import com.calibre.calculator.ui.components.CalculatorKeyStyle
import com.calibre.calculator.ui.theme.CalibreTheme
import com.calibre.calculator.ui.theme.DisplayFontFamily
import com.calibre.calculator.ui.theme.MonoFontFamily

@Composable
fun CurrencyConverterScreen(
    fromCode: String,
    toCode: String,
    input: String,
    result: String,
    onBack: () -> Unit,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onSwap: () -> Unit,
    onSelectFrom: (String) -> Unit,
    onSelectTo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalibreTheme.colors
    val from = CurrencyRepository.byCode(fromCode)
    val to = CurrencyRepository.byCode(toCode)
    var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "‹",
                    style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 26.sp),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Exchange rate",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = colors.textPrimary
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                    .clickable(onClick = onSwap)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                    Text(
                        text = "⇅ Swap",
                        style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = colors.numberKey
                    )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Source Currency Row
        CurrencyRowCard(
            currency = from,
            value = input,
            isPrimary = true,
            onPickCurrency = { pickingForFrom = true }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Target Currency Row
        CurrencyRowCard(
            currency = to,
            value = result,
            isPrimary = false,
            onPickCurrency = { pickingForFrom = false }
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Reference rates · offline snapshot",
            style = TextStyle(fontFamily = MonoFontFamily, fontSize = 11.sp),
            color = colors.textTertiary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        // Dedicated keypad with '00' and tall '=' button
        val keySpacing = 10.dp
        val keyHeight = 62.dp

        Column(verticalArrangement = Arrangement.spacedBy(keySpacing)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                CalculatorButton("AC", CalculatorKeyStyle.UTILITY, onClear, Modifier.weight(1f))
                CalculatorButton("⌫", CalculatorKeyStyle.UTILITY, onDelete, Modifier.weight(1f))
                CalculatorButton("⇅", CalculatorKeyStyle.OPERATOR, onSwap, Modifier.weight(1f))
                CalculatorButton("00", CalculatorKeyStyle.UTILITY, { onDigit("00") }, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                Column(
                    modifier = Modifier.weight(3f),
                    verticalArrangement = Arrangement.spacedBy(keySpacing)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(keyHeight),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        CalculatorButton("7", CalculatorKeyStyle.NUMBER, { onDigit("7") }, Modifier.weight(1f))
                        CalculatorButton("8", CalculatorKeyStyle.NUMBER, { onDigit("8") }, Modifier.weight(1f))
                        CalculatorButton("9", CalculatorKeyStyle.NUMBER, { onDigit("9") }, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(keyHeight),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        CalculatorButton("4", CalculatorKeyStyle.NUMBER, { onDigit("4") }, Modifier.weight(1f))
                        CalculatorButton("5", CalculatorKeyStyle.NUMBER, { onDigit("5") }, Modifier.weight(1f))
                        CalculatorButton("6", CalculatorKeyStyle.NUMBER, { onDigit("6") }, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(keyHeight),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        CalculatorButton("1", CalculatorKeyStyle.NUMBER, { onDigit("1") }, Modifier.weight(1f))
                        CalculatorButton("2", CalculatorKeyStyle.NUMBER, { onDigit("2") }, Modifier.weight(1f))
                        CalculatorButton("3", CalculatorKeyStyle.NUMBER, { onDigit("3") }, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(keyHeight),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        CalculatorButton("00", CalculatorKeyStyle.NUMBER, { onDigit("00") }, Modifier.weight(1f))
                        CalculatorButton("0", CalculatorKeyStyle.NUMBER, { onDigit("0") }, Modifier.weight(1f))
                        CalculatorButton(".", CalculatorKeyStyle.NUMBER, { onDigit(".") }, Modifier.weight(1f))
                    }
                }

                CalculatorButton(
                    label = "=",
                    keyStyle = CalculatorKeyStyle.EQUALS,
                    onClick = onBack,
                    modifier = Modifier
                        .weight(1f)
                        .height(keyHeight * 4 + keySpacing * 3)
                )
            }
        }
    }

    pickingForFrom?.let { forFrom ->
        AlertDialog(
            onDismissRequest = { pickingForFrom = null },
            containerColor = colors.surface,
            title = {
                Text(
                    text = if (forFrom) "Convert from" else "Convert to",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(CurrencyRepository.currencies) { currency ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (forFrom) onSelectFrom(currency.code) else onSelectTo(currency.code)
                                    pickingForFrom = null
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(currency.name, color = colors.textPrimary, fontSize = 15.sp)
                                Text(currency.code, color = colors.textSecondary, fontSize = 12.sp)
                            }
                            Text(
                                currency.symbol,
                                color = colors.numberKey,
                                fontFamily = MonoFontFamily,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingForFrom = null }) {
                    Text("Close", color = colors.numberKey)
                }
            }
        )
    }
}

@Composable
private fun CurrencyRowCard(
    currency: CurrencyInfo,
    value: String,
    isPrimary: Boolean,
    onPickCurrency: () -> Unit
) {
    val colors = CalibreTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, if (isPrimary) colors.numberKey.copy(alpha = 0.55f) else colors.hairline, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPickCurrency),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = currency.name,
                    style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Medium),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currency.code,
                    style = TextStyle(fontFamily = MonoFontFamily, fontSize = 13.sp),
                    color = colors.textSecondary
                )
            }
            Text(
                text = "›",
                style = TextStyle(fontFamily = DisplayFontFamily, fontSize = 20.sp),
                color = colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${currency.symbol} $value",
            style = TextStyle(
                fontFamily = MonoFontFamily,
                fontSize = if (isPrimary) 34.sp else 30.sp,
                fontWeight = FontWeight.Light,
                fontFeatureSettings = "tnum"
            ),
            color = if (isPrimary) colors.textPrimary else colors.numberKey,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
