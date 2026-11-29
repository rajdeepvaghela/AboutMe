package com.rdapps.aboutme

import aboutme.shared.generated.resources.Res
import aboutme.shared.generated.resources.cursor_hide
import aboutme.shared.generated.resources.cursor_show
import aboutme.shared.generated.resources.footer_made_with_cmp
import aboutme.shared.generated.resources.nav_career
import aboutme.shared.generated.resources.nav_hi
import aboutme.shared.generated.resources.nav_personal_work
import aboutme.shared.generated.resources.theme_dark
import aboutme.shared.generated.resources.theme_light
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rdapps.aboutme.theme.PortfolioTheme
import com.rdapps.aboutme.utils.LocalIsWideScreen
import com.rdapps.aboutme.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

sealed interface PortfolioScreenEvent {
    data class TrackEvent(val event: AppViewModel.Events) : PortfolioScreenEvent
}

enum class Tabs {
    Intro,
    Projects,
    AboutMe
}

@Composable
fun PortfolioScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onEvent: (PortfolioScreenEvent) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val backgroundStripColor = PortfolioTheme.colors.accentStroke

    val infiniteTransition = rememberInfiniteTransition(label = "bgAnimation")
    val animAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bgAngle"
    )

    val isWideScreen = LocalIsWideScreen.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { Tabs.entries.size })

    // Lazy cursor-following dot
    var dotEnabled by remember { mutableStateOf(true) }
    var cursorX by remember { mutableStateOf(-200f) }
    var cursorY by remember { mutableStateOf(-200f) }
    var dotX by remember { mutableStateOf(-200f) }
    var dotY by remember { mutableStateOf(-200f) }
    val trail = remember { mutableListOf<Offset>() }
    val maxTrailPoints = 30

    // Each display frame, ease the dot 8% of the way toward the cursor
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                dotX += (cursorX - dotX) * 0.08f
                dotY += (cursorY - dotY) * 0.08f
                trail.add(Offset(dotX, dotY))
                while (trail.size > maxTrailPoints) trail.removeAt(0)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PortfolioTheme.colors.background)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        event.changes.firstOrNull()?.position?.let { pos ->
                            cursorX = pos.x
                            cursorY = pos.y
                        }
                    }
                }
            }
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                // Use minDimension so circles stay proportional in both portrait & landscape
                val minDim = minOf(size.width, size.height)
                val driftX = minDim * 0.04f
                val driftY = minDim * 0.03f

                // Phase offsets so each circle animates independently (120° apart)
                val phase1 = animAngle
                val phase2 = animAngle + (2 * PI / 3).toFloat()
                val phase3 = animAngle + (4 * PI / 3).toFloat()

                // Circle 1 — top-right (center at right edge so visible in both orientations)
                drawCircle(
                    color = backgroundStripColor.copy(alpha = 0.1f),
                    radius = minDim * 0.8f * (1f + sin(phase1.toDouble()).toFloat() * 0.04f),
                    center = Offset(
                        size.width * 0.85f + cos(phase1.toDouble()).toFloat() * driftX,
                        size.height * 0.1f + sin(phase1.toDouble()).toFloat() * driftY
                    ),
                    style = Stroke(width = strokeWidth)
                )
                // Circle 2 — mid-left (slightly off-screen left)
                drawCircle(
                    color = backgroundStripColor.copy(alpha = 0.1f),
                    radius = minDim * 0.9f * (1f + sin(phase2.toDouble()).toFloat() * 0.04f),
                    center = Offset(
                        -minDim * 0.1f + cos(phase2.toDouble()).toFloat() * driftX,
                        size.height * 0.45f + sin(phase2.toDouble()).toFloat() * driftY
                    ),
                    style = Stroke(width = strokeWidth)
                )
                // Circle 3 — bottom-center
                drawCircle(
                    color = backgroundStripColor.copy(alpha = 0.1f),
                    radius = minDim * 0.7f * (1f + sin(phase3.toDouble()).toFloat() * 0.04f),
                    center = Offset(
                        size.width * 0.55f + cos(phase3.toDouble()).toFloat() * driftX,
                        size.height * 0.9f + sin(phase3.toDouble()).toFloat() * driftY
                    ),
                    style = Stroke(width = strokeWidth)
                )
            }
    ) {
        LaunchedEffect(pagerState.targetPage) {
            when (pagerState.targetPage) {
                Tabs.Projects.ordinal -> {
                    onEvent(PortfolioScreenEvent.TrackEvent(AppViewModel.Events.OpenProjects))
                }

                Tabs.AboutMe.ordinal -> {
                    onEvent(PortfolioScreenEvent.TrackEvent(AppViewModel.Events.OpenAboutMe))
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false
        ) { index ->
            when (index) {
                Tabs.Intro.ordinal -> {
                    IntroSection(onEvent)
                }

                Tabs.Projects.ordinal -> {
                    ProjectSection(onEvent)
                }

                Tabs.AboutMe.ordinal -> {
                    AboutMe(onEvent)
                }
            }
        }

        // Lazy cursor-following dot with fading tail
        if (dotEnabled) {
            val dotColor = PortfolioTheme.colors.accentStroke
            Canvas(modifier = Modifier.fillMaxSize()) {
                val points = trail.toList()
                if (points.size > 1) {
                    for (i in 1 until points.size) {
                        val frac = i.toFloat() / (points.size - 1)
                        drawLine(
                            color = dotColor.copy(alpha = (0.45f * frac).coerceIn(0f, 0.45f)),
                            start = points[i - 1],
                            end = points[i],
                            strokeWidth = (2.dp + 4.dp * frac).toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
                drawCircle(
                    color = dotColor.copy(alpha = 0.22f),
                    radius = 12.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
                drawCircle(
                    color = dotColor.copy(alpha = 0.55f),
                    radius = 4.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }
        }

        Spacer(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(100.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PortfolioTheme.colors.background,
                            Color.Transparent
                        )
                    )
                )
        )

        Spacer(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(100.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            PortfolioTheme.colors.background
                        )
                    )
                )
        )

        Text(
            text = stringResource(Res.string.footer_made_with_cmp),
            color = PortfolioTheme.colors.secondaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(
                    if (isWideScreen)
                        Alignment.BottomEnd
                    else
                        Alignment.BottomCenter
                )
                .padding(horizontal = 24.dp)
                .systemBarsPadding()
        )

        Row(
            modifier = Modifier
                .padding(24.dp)
                .align(Alignment.TopEnd)
                .systemBarsPadding(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CursorDotToggle(
                enabled = dotEnabled,
                onToggle = { dotEnabled = !dotEnabled }
            )
            ThemeToggle(
                isDark = isDark,
                onToggleTheme = onToggleTheme
            )
        }

        NavigationTabs(
            selectedTabIndex = pagerState.targetPage,
            onSelectTab = { index ->
                scope.launch {
                    pagerState.animateScrollToPage(index)
                }
            },
            modifier = Modifier
                .padding(24.dp)
                .align(if (isWideScreen) Alignment.TopCenter else Alignment.BottomCenter)
                .systemBarsPadding()
        )
    }
}

// --- Layout chrome ---

private fun Tabs.icon() = when (this) {
    Tabs.Intro -> Icons.Rounded.WavingHand
    Tabs.Projects -> Icons.Rounded.Code
    Tabs.AboutMe -> Icons.Rounded.Person
}

private fun Tabs.labelRes() = when (this) {
    Tabs.Intro -> Res.string.nav_hi
    Tabs.Projects -> Res.string.nav_personal_work
    Tabs.AboutMe -> Res.string.nav_career
}

@Composable
private fun NavigationTabs(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(PortfolioTheme.colors.secondaryBackground)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Tabs.entries.forEachIndexed { index, tab ->
            val selected = selectedTabIndex == index
            val containerColor by animateColorAsState(
                targetValue = if (selected) PortfolioTheme.colors.accent else Color.Transparent,
                label = "topTabContainer"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) PortfolioTheme.colors.background else PortfolioTheme.colors.secondaryText,
                label = "topTabContent"
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(containerColor)
                    .clickable { onSelectTab(index) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = tab.icon(),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(tab.labelRes()),
                    color = contentColor,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CursorDotToggle(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PortfolioTheme.colors.secondaryBackground)
            .clickable { onToggle() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (enabled) Icons.Rounded.RadioButtonChecked
            else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (enabled) stringResource(Res.string.cursor_hide) else stringResource(
                Res.string.cursor_show
            ),
            tint = PortfolioTheme.colors.primaryText
        )
    }
}

@Composable
private fun ThemeToggle(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isDark) {
        scale.animateTo(0.5f, animationSpec = tween(150))
        rotation.snapTo(0f)
        rotation.animateTo(360f, animationSpec = tween(350))
        scale.animateTo(1f, animationSpec = tween(150))
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PortfolioTheme.colors.secondaryBackground)
            .clickable { onToggleTheme() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = if (isDark) stringResource(Res.string.theme_light) else stringResource(
                Res.string.theme_dark
            ),
            tint = PortfolioTheme.colors.primaryText,
            modifier = Modifier
                .rotate(rotation.value)
                .scale(scale.value)
        )
    }
}
