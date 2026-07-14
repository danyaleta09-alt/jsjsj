package com.kenlis.articulo

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.kenlis.articulo.ui.theme.LocalAppColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class Article(
    val id: Int,
    val title: String,
    val meta: String,
    val draft: Boolean,
    val icon: ImageVector,
    val g1: Color,
    val g2: Color
)

val sampleArticles = listOf(
    Article(1, "Как я перестал бояться дедлайнов", "12 июля · 1 284 просмотра", false,
        Icons.Rounded.WbSunny, Color(0xFFFF9A62), Color(0xFFFF5E8A)),
    Article(2, "Минимализм в интерфейсах: 7 правил", "8 июля · 3 402 просмотра", false,
        Icons.Rounded.Public, Color(0xFF5B8CFF), Color(0xFF7C5BFF)),
    Article(3, "Путешествие без плана: Грузия", "29 июня · 912 просмотров", false,
        Icons.Rounded.Spa, Color(0xFF33C9A8), Color(0xFF3387C9)),
    Article(4, "Заметки о тишине", "изменено вчера", true,
        Icons.Rounded.NoteAdd, Color(0xFF8B8FA3), Color(0xFF5D6070)),
    Article(5, "Без названия", "изменено 2 часа назад", true,
        Icons.Rounded.Coffee, Color(0xFFC9A833), Color(0xFFC96E33))
)

/**
 * Скролл с iOS-овским rubber band: на краях контент тянется с сопротивлением
 * и пружиной возвращается. Стандартный Android-овский stretch отключён.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RubberColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val offsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && offsetY.value != 0f) {
                    val next = offsetY.value + available.y * 0.4f
                    if (offsetY.value > 0f && next < 0f || offsetY.value < 0f && next > 0f) {
                        scope.launch { offsetY.snapTo(0f) }
                    } else {
                        scope.launch { offsetY.snapTo(next) }
                    }
                    return available
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    scope.launch { offsetY.snapTo(offsetY.value + available.y * 0.4f) }
                    return available
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (offsetY.value != 0f) {
                    offsetY.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 220f))
                    return available
                }
                return Velocity.Zero
            }
        }
    }
    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
        Column(
            modifier
                .nestedScroll(connection)
                .offset { IntOffset(0, offsetY.value.roundToInt()) }
                .verticalScroll(rememberScrollState()),
            content = content
        )
    }
}

@Composable
fun HomeScreen(dark: Boolean, onToggleTheme: () -> Unit, onOpenEditor: () -> Unit) {
    val c = LocalAppColors.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var heldId by remember { mutableIntStateOf(-1) }

    val published = remember { sampleArticles.filter { !it.draft } }
    val drafts = remember { sampleArticles.filter { it.draft } }

    Box(Modifier.fillMaxSize().background(c.bg)) {
        RubberColumn(Modifier.fillMaxSize()) {
            // контент уходит под прозрачный статус-бар, никаких фейдов
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(28.dp))

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Статьи", color = c.text, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text("3 опубликовано · 2 черновика", color = c.muted, fontSize = 14.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(16.dp)).background(c.surface)
                        .clickable(onClick = onToggleTheme),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        null, tint = c.text, modifier = Modifier.size(22.dp)
                    )
                }
            }

            SectionLabel("Опубликовано")
            CardGroup(dimmed = false) {
                published.forEach { a ->
                    ArticleRow(
                        a = a,
                        held = heldId == a.id,
                        onHold = { heldId = a.id },
                        onDismiss = { heldId = -1 },
                        onCopy = {
                            clipboard.setText(AnnotatedString("https://articulo.app/" + a.id))
                            heldId = -1
                            Toast.makeText(ctx, "Ссылка скопирована", Toast.LENGTH_SHORT).show()
                        },
                        onEdit = { heldId = -1; onOpenEditor() }
                    )
                }
            }

            SectionLabel("Черновики")
            CardGroup(dimmed = true) {
                drafts.forEach { a ->
                    ArticleRow(
                        a = a,
                        held = heldId == a.id,
                        onHold = { heldId = a.id },
                        onDismiss = { heldId = -1 },
                        onCopy = {
                            clipboard.setText(AnnotatedString("https://articulo.app/" + a.id))
                            heldId = -1
                            Toast.makeText(ctx, "Ссылка скопирована", Toast.LENGTH_SHORT).show()
                        },
                        onEdit = { heldId = -1; onOpenEditor() }
                    )
                }
            }

            Spacer(Modifier.height(140.dp))
        }

        // FAB — новая статья
        Box(
            Modifier.align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 22.dp, bottom = 24.dp)
                .size(60.dp)
                .shadow(14.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(c.accent)
                .clickable(onClick = onOpenEditor),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Edit, null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val c = LocalAppColors.current
    Text(
        text.uppercase(),
        color = c.muted,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 26.dp, top = 26.dp, bottom = 10.dp)
    )
}

/** Единый контейнер для группы статей; черновики слегка затемнены */
@Composable
private fun CardGroup(dimmed: Boolean, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalAppColors.current
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .graphicsLayer { alpha = if (dimmed) 0.62f else 1f }
            .clip(RoundedCornerShape(26.dp))
            .background(c.surface)
            .padding(4.dp),
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ArticleRow(
    a: Article,
    held: Boolean,
    onHold: () -> Unit,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit
) {
    val c = LocalAppColors.current
    val density = LocalDensity.current
    val scale by animateFloatAsState(targetValue = if (held) 0.96f else 1f, label = "held")

    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(RoundedCornerShape(22.dp))
                .background(if (held) c.surface2 else Color.Transparent)
                .combinedClickable(onClick = onEdit, onLongClick = onHold)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(a.g1, a.g2))),
                contentAlignment = Alignment.Center
            ) {
                Icon(a.icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    a.title, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(a.meta, color = c.muted, fontSize = 13.sp)
            }
            if (a.draft) {
                Spacer(Modifier.width(8.dp))
                Text(
                    "черновик", color = c.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(9.dp)).background(c.surface2)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        // Островок действий при удержании: скопировать ссылку + изменить, с хвостиком
        if (held) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, with(density) { (-58).dp.roundToPx() }),
                onDismissRequest = onDismiss
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        Modifier.shadow(16.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.island)
                            .padding(4.dp)
                    ) {
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Rounded.Link, "Скопировать ссылку", tint = c.text)
                        }
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Rounded.Edit, "Изменить", tint = c.text)
                        }
                    }
                    Box(
                        Modifier.padding(end = 30.dp).offset(y = (-6).dp).size(12.dp)
                            .graphicsLayer { rotationZ = 45f }
                            .background(c.island)
                    )
                }
            }
        }
    }
}
