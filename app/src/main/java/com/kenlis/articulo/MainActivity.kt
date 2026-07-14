package com.kenlis.articulo

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.kenlis.articulo.ui.theme.ArticuloTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Полностью прозрачные системные бары — без фейдов и скримов,
        // контент рисуется безгранично, edge-to-edge
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            var dark by remember { mutableStateOf(true) }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? Activity)?.window
                    if (window != null) {
                        val controller = WindowCompat.getInsetsController(window, view)
                        controller.isAppearanceLightStatusBars = !dark
                        controller.isAppearanceLightNavigationBars = !dark
                    }
                }
            }

            ArticuloTheme(dark = dark) {
                App(dark = dark, onToggleTheme = { dark = !dark })
            }
        }
    }
}

private val NavEase = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

@Composable
fun App(dark: Boolean, onToggleTheme: () -> Unit) {
    var editorOpen by remember { mutableStateOf(false) }
    BackHandler(enabled = editorOpen) { editorOpen = false }

    // iOS-push переход: новый экран въезжает справа, старый уезжает с параллаксом
    AnimatedContent(
        targetState = editorOpen,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(tween(450, easing = NavEase)) { full -> full })
                    .togetherWith(
                        slideOutHorizontally(tween(450, easing = NavEase)) { full -> -full / 3 } +
                            fadeOut(tween(450))
                    )
            } else {
                (slideInHorizontally(tween(450, easing = NavEase)) { full -> -full / 3 } +
                    fadeIn(tween(450)))
                    .togetherWith(slideOutHorizontally(tween(450, easing = NavEase)) { full -> full })
            }
        },
        label = "nav"
    ) { open ->
        if (open) {
            EditorScreen(onBack = { editorOpen = false })
        } else {
            HomeScreen(dark = dark, onToggleTheme = onToggleTheme, onOpenEditor = { editorOpen = true })
        }
    }
}
