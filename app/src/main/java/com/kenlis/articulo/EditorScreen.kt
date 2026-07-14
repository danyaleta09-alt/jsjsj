package com.kenlis.articulo

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.StrikethroughS
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kenlis.articulo.ui.theme.AppColors
import com.kenlis.articulo.ui.theme.LocalAppColors

private enum class EditorPopup { NONE, LINK, TABLE, COLOR, MORE }

private val PopEase = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private fun popEnter(): EnterTransition =
    fadeIn(tween(180)) + scaleIn(initialScale = 0.85f, animationSpec = tween(260, easing = PopEase))
private fun popExit(): ExitTransition =
    fadeOut(tween(140)) + scaleOut(targetScale = 0.9f, animationSpec = tween(160))

private val CODE_FENCE = "\u0060\u0060\u0060"

private val SAMPLE_BODY = "Дедлайны долгое время были для меня источником постоянной тревоги. " +
    "Каждый раз, когда приближалась дата сдачи, я чувствовал, как **внутреннее напряжение** растёт.\n\n" +
    "Но однажды я понял простую вещь: дедлайн — это не враг, а *инструмент*. " +
    "Он помогает отсечь лишнее и сфокусироваться на главном.\n\n" +
    "Попробуйте относиться к срокам как к __союзникам__ — и работа станет заметно спокойнее."

private fun wrap(v: TextFieldValue, pre: String, post: String): TextFieldValue {
    val s = v.selection.min
    val e = v.selection.max
    val t = v.text
    val out = t.substring(0, s) + pre + t.substring(s, e) + post + t.substring(e)
    return TextFieldValue(out, TextRange(s + pre.length, e + pre.length))
}

private fun insert(v: TextFieldValue, block: String): TextFieldValue {
    val pos = v.selection.max
    val out = v.text.substring(0, pos) + block + v.text.substring(pos)
    return TextFieldValue(out, TextRange(pos + block.length))
}

private fun tableBlock(cols: Int, rows: Int): String {
    val sb = StringBuilder("\n")
    for (r in 0 until rows + 1) {
        sb.append("|")
        for (i in 0 until cols) {
            if (r == 1) sb.append(" --- |") else sb.append("      |")
        }
        sb.append("\n")
    }
    return sb.toString()
}

@Composable
fun EditorScreen(onBack: () -> Unit) {
    val c = LocalAppColors.current
    val ctx = LocalContext.current
    var title by remember { mutableStateOf("Как я перестал бояться дедлайнов") }
    var body by remember { mutableStateOf(TextFieldValue(SAMPLE_BODY)) }
    var popup by remember { mutableStateOf(EditorPopup.NONE) }

    fun toggle(p: EditorPopup) {
        popup = if (popup == p) EditorPopup.NONE else p
    }

    Box(Modifier.fillMaxSize().background(c.bg)) {

        RubberColumn(Modifier.fillMaxSize()) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(84.dp))
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                textStyle = TextStyle(color = c.text, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold),
                cursorBrush = SolidColor(c.accent),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(16.dp))
            BasicTextField(
                value = body,
                onValueChange = { body = it },
                textStyle = TextStyle(color = c.text, fontSize = 17.sp, lineHeight = 27.sp),
                cursorBrush = SolidColor(c.accent),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                    .defaultMinSize(minHeight = 200.dp)
            )
            Spacer(Modifier.height(340.dp))
        }

        // ===== Верхние островки: назад и опубликовать (раздельные) =====
        Row(
            Modifier.fillMaxWidth().statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp)
                    .shadow(10.dp, RoundedCornerShape(17.dp))
                    .clip(RoundedCornerShape(17.dp))
                    .background(c.island)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = c.text, modifier = Modifier.size(22.dp))
            }

            Row(
                Modifier.height(46.dp)
                    .shadow(10.dp, RoundedCornerShape(17.dp))
                    .clip(RoundedCornerShape(17.dp))
                    .background(c.accent)
                    .clickable { Toast.makeText(ctx, "Статья опубликована", Toast.LENGTH_SHORT).show() }
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, null, tint = Color.White, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text("Опубликовать", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ===== Умная панель-островок: едет вместе с клавиатурой (imePadding) =====
        Column(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 14.dp)
        ) {
            AnimatedVisibility(popup == EditorPopup.LINK, enter = popEnter(), exit = popExit()) {
                TailPanel(bias = 0.12f) {
                    LinkPanel(onApply = { url ->
                        body = wrap(body, "[", "](" + url + ")")
                        popup = EditorPopup.NONE
                    })
                }
            }
            AnimatedVisibility(popup == EditorPopup.TABLE, enter = popEnter(), exit = popExit()) {
                TailPanel(bias = 0.37f) {
                    TablePanel(onPick = { cols, rows ->
                        body = insert(body, tableBlock(cols, rows))
                        popup = EditorPopup.NONE
                    })
                }
            }
            AnimatedVisibility(popup == EditorPopup.COLOR, enter = popEnter(), exit = popExit()) {
                TailPanel(bias = 0.62f) {
                    ColorPanel(onPick = { hex ->
                        body = wrap(body, "{color=" + hex + "}", "{/color}")
                        popup = EditorPopup.NONE
                    })
                }
            }
            AnimatedVisibility(popup == EditorPopup.MORE, enter = popEnter(), exit = popExit()) {
                TailPanel(bias = 0.88f) {
                    MorePanel(onInsert = { block ->
                        body = insert(body, block)
                        popup = EditorPopup.NONE
                    })
                }
            }

            Row(
                Modifier.fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.island)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolButton(Icons.Rounded.FormatBold, c.text) { body = wrap(body, "**", "**") }
                ToolButton(Icons.Rounded.FormatItalic, c.text) { body = wrap(body, "*", "*") }
                ToolButton(Icons.Rounded.FormatUnderlined, c.text) { body = wrap(body, "__", "__") }
                ToolButton(Icons.Rounded.StrikethroughS, c.text) { body = wrap(body, "~~", "~~") }
                Sep(c)
                ToolButton(Icons.Rounded.Link, if (popup == EditorPopup.LINK) c.accent else c.text) { toggle(EditorPopup.LINK) }
                ToolButton(Icons.Rounded.GridOn, if (popup == EditorPopup.TABLE) c.accent else c.text) { toggle(EditorPopup.TABLE) }
                ToolButton(Icons.Rounded.Palette, if (popup == EditorPopup.COLOR) c.accent else c.text) { toggle(EditorPopup.COLOR) }
                Sep(c)
                ToolButton(Icons.Rounded.MoreHoriz, if (popup == EditorPopup.MORE) c.accent else c.text) { toggle(EditorPopup.MORE) }
            }
        }
    }
}

@Composable
private fun RowScope.ToolButton(icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier.weight(1f).height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun Sep(c: AppColors) {
    Box(
        Modifier.padding(horizontal = 4.dp)
            .size(width = 1.dp, height = 26.dp)
            .background(c.text.copy(alpha = 0.1f))
    )
}

/** Панель-островок с хвостиком, направленным на кнопку (bias по горизонтали) */
@Composable
private fun TailPanel(bias: Float, content: @Composable () -> Unit) {
    val c = LocalAppColors.current
    Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Box(
            Modifier.align(BiasAlignment.Horizontal(bias * 2f - 1f))
                .shadow(14.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(c.island)
                .padding(12.dp)
        ) { content() }
        Box(
            Modifier.align(BiasAlignment.Horizontal(bias * 2f - 1f))
                .offset(y = (-6).dp)
                .size(12.dp)
                .graphicsLayer { rotationZ = 45f }
                .background(c.island)
        )
    }
}

@Composable
private fun LinkPanel(onApply: (String) -> Unit) {
    val c = LocalAppColors.current
    var url by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = url,
            onValueChange = { url = it },
            textStyle = TextStyle(color = c.text, fontSize = 14.sp),
            cursorBrush = SolidColor(c.accent),
            singleLine = true,
            decorationBox = { inner ->
                Box(
                    Modifier.width(190.dp).clip(RoundedCornerShape(12.dp))
                        .background(c.surface2)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (url.isEmpty()) Text("https://…", color = c.muted, fontSize = 14.sp)
                    inner()
                }
            }
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                .background(c.accent)
                .clickable { onApply(url) },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

private val SWATCHES = listOf(
    "#FF5E5E" to Color(0xFFFF5E5E),
    "#FF9F43" to Color(0xFFFF9F43),
    "#FECA57" to Color(0xFFFECA57),
    "#7EE081" to Color(0xFF7EE081),
    "#54C8FF" to Color(0xFF54C8FF),
    "#B45EFF" to Color(0xFFB45EFF)
)

@Composable
private fun ColorPanel(onPick: (String) -> Unit) {
    Row {
        SWATCHES.forEach { pair ->
            Box(
                Modifier.padding(4.dp).size(32.dp).clip(CircleShape)
                    .background(pair.second)
                    .clickable { onPick(pair.first) }
            )
        }
    }
}

@Composable
private fun TablePanel(onPick: (Int, Int) -> Unit) {
    val c = LocalAppColors.current
    Row {
        listOf(2 to 2, 3 to 3, 4 to 3).forEach { pair ->
            Box(
                Modifier.padding(4.dp).clip(RoundedCornerShape(12.dp))
                    .background(c.surface2)
                    .clickable { onPick(pair.first, pair.second) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    pair.first.toString() + " × " + pair.second,
                    color = c.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MorePanel(onInsert: (String) -> Unit) {
    val c = LocalAppColors.current
    val items = listOf(
        Triple(Icons.Rounded.Title, "Заголовок", "\n## Заголовок\n"),
        Triple(Icons.Rounded.FormatQuote, "Цитата", "\n> Цитата\n"),
        Triple(Icons.AutoMirrored.Rounded.FormatListBulleted, "Список", "\n- пункт\n"),
        Triple(Icons.Rounded.Code, "Код", "\n" + CODE_FENCE + "\nкод\n" + CODE_FENCE + "\n"),
        Triple(Icons.Rounded.Image, "Фото", "\n![фото](https://)\n"),
        Triple(Icons.Rounded.HorizontalRule, "Линия", "\n---\n")
    )
    Column {
        items.chunked(3).forEach { rowItems ->
            Row {
                rowItems.forEach { item ->
                    Column(
                        Modifier.padding(2.dp).clip(RoundedCornerShape(14.dp))
                            .clickable { onInsert(item.third) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(item.first, null, tint = c.text, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(item.second, color = c.text, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
