package com.glassnotes.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    private val vm: MainVm by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Reminders.ensureChannel(this)
        handleIntent(intent)
        setContent { App(vm, this) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(i: Intent?) {
        i?.getStringExtra("noteId")?.let { vm.externalOpen = it; i.removeExtra("noteId") }
    }
}

private fun depth(key: String): Int = when (key) {
    "settings" -> 1
    "theme" -> 2
    else -> 0
}

@Composable
fun App(vm: MainVm, activity: ComponentActivity) {
    val st by vm.settings.state.collectAsState()
    val sysDark = isSystemInDarkTheme()
    val style = remember(st.uiStyle) { UiStyle.fromKey(st.uiStyle) }
    val palette = remember(st.glassPalette) { GlassPalette.fromKey(st.glassPalette) }
    val spec = remember(st.themeId, st.themes, st.theme, sysDark, style, palette) {
        if (style == UiStyle.OLD) resolveTheme(st, sysDark) else glassThemeSpec(style, palette)
    }
    val glassColors = remember(style, palette) { buildGlassColors(style, palette) }
    val dark = if (!st.onboarded) !glassColors.isLight else spec.dark
    val font = remember(st.fontPath) { Fonts.family(st.fontPath) }

    SideEffect {
        val transparent = android.graphics.Color.TRANSPARENT
        val styleBar = if (dark) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, transparent)
        activity.enableEdgeToEdge(statusBarStyle = styleBar, navigationBarStyle = styleBar)
    }

    GlassNotesTheme(spec, font, style, palette, glassColors) {
        if (!st.onboarded) {
            WelcomeScreen(vm)
        } else {
            var route by rememberSaveable { mutableStateOf("home") }
            var noteId by rememberSaveable { mutableStateOf("") }
            var themeEditId by rememberSaveable { mutableStateOf("") }
            var initial by rememberSaveable { mutableStateOf(InitialAction.NONE.name) }
            val gridState = rememberLazyStaggeredGridState()

            LaunchedEffect(vm.externalOpen) {
                val id = vm.externalOpen ?: return@LaunchedEffect
                vm.externalOpen = null
                val n = vm.repo.get(id) ?: return@LaunchedEffect
                if (n.deletedAt != null) {
                    route = "home"; vm.filter = "trash"
                } else if (n.locked) {
                    route = "home"; vm.pendingUnlock = id
                } else {
                    noteId = id; initial = InitialAction.NONE.name; route = "editor"
                }
            }

            Box(Modifier.fillMaxSize()) {
                AppBackground(st.bgPath, st.blur, st.dim, dark, spec.glass)

                AnimatedContent(
                    targetState = if (route == "editor") "editor:$noteId" else route,
                    transitionSpec = {
                        val toEditor = targetState.startsWith("editor")
                        val fromEditor = initialState.startsWith("editor")
                        val t: ContentTransform = when {
                            toEditor -> (fadeIn(tween(320)) + scaleIn(tween(400, easing = FastOutSlowInEasing), initialScale = 0.92f)) togetherWith
                                (fadeOut(tween(200)) + scaleOut(tween(300), targetScale = 1.05f))
                            fromEditor -> (fadeIn(tween(320)) + scaleIn(tween(400, easing = FastOutSlowInEasing), initialScale = 1.05f)) togetherWith
                                (fadeOut(tween(220)) + scaleOut(tween(300), targetScale = 0.92f))
                            depth(targetState) > depth(initialState) ->
                                (slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(300))) togetherWith
                                    (slideOutHorizontally(tween(380, easing = FastOutSlowInEasing)) { -it / 5 } + fadeOut(tween(250)))
                            else ->
                                (slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { -it / 3 } + fadeIn(tween(300))) togetherWith
                                    (slideOutHorizontally(tween(380, easing = FastOutSlowInEasing)) { it / 3 } + fadeOut(tween(250)))
                        }
                        t.targetContentZIndex = 1f
                        t
                    },
                    label = "nav"
                ) { key ->
                    when {
                        key == "home" -> HomeScreen(
                            vm, gridState,
                            onOpen = { n -> noteId = n.id; initial = InitialAction.NONE.name; route = "editor" },
                            onNew = { a -> noteId = vm.newDraft(); initial = a.name; route = "editor" },
                            onSettings = { route = "settings" }
                        )
                        key == "settings" -> SettingsScreen(
                            vm,
                            onEditTheme = { id -> themeEditId = id; route = "theme" },
                            onBack = { route = "home" }
                        )
                        key == "theme" -> ThemeEditorScreen(vm, themeEditId) { route = "settings" }
                        key.startsWith("editor:") -> EditorScreen(
                            vm, key.removePrefix("editor:"), InitialAction.valueOf(initial)
                        ) { route = "home" }
                    }
                }
            }
        }
    }
}
