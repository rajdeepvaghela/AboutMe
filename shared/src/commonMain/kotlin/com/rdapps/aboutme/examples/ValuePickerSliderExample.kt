package com.rdapps.aboutme.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rdapps.aboutme.PortfolioScreenEvent
import com.rdapps.aboutme.components.DemoPlayStopOverlay
import com.rdapps.aboutme.theme.PortfolioTheme
import com.rdapps.aboutme.viewmodel.AppViewModel
import com.rdapps.valuepickerslider.BarBreak
import com.rdapps.valuepickerslider.SliderState
import com.rdapps.valuepickerslider.SliderStateImpl
import com.rdapps.valuepickerslider.ValuePickerSlider
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import aboutme.shared.generated.resources.Res
import aboutme.shared.generated.resources.ex_slider_radio_city
import aboutme.shared.generated.resources.ex_slider_big_fm
import aboutme.shared.generated.resources.ex_slider_red_fm
import aboutme.shared.generated.resources.ex_slider_radio_mirchi

private val SliderStateSaver: Saver<SliderStateImpl, *> = Saver(
    save = { state ->
        listOf(
            state.currentValue,
            state.range.start,
            state.range.endInclusive,
            state.barBreaks.flatMap { listOf<Any>(it.occurrenceEvery, it.barHeightRatio) }
        )
    },
    restore = { saved ->
        val currentValue = saved[0] as Float
        val start = saved[1] as Int
        val endInclusive = saved[2] as Int
        @Suppress("UNCHECKED_CAST")
        val rawBreaks = saved[3] as List<Any>
        val barBreaks = rawBreaks.chunked(2).map { (occ, ratio) ->
            BarBreak((occ as Number).toInt(), (ratio as Number).toFloat())
        }
        SliderStateImpl(
            currentValue = currentValue,
            range = start..endInclusive,
            barBreaks = barBreaks
        )
    }
)

@Composable
private fun rememberSliderState(
    range: ClosedRange<Int> = 0..120,
    currentValue: Float = range.start.toFloat(),
    barBreaks: List<BarBreak> = emptyList()
): SliderState {
    val state = rememberSaveable(saver = SliderStateSaver) {
        SliderStateImpl(currentValue, range, barBreaks.sortedByDescending { it.occurrenceEvery })
    }
    LaunchedEffect(Unit) {
        state.snapTo(state.currentValue.roundToInt().toFloat())
    }
    return state
}

@Preview
@Composable
fun ValuePickerSliderExample(
    onEvent: (PortfolioScreenEvent) -> Unit = {},
    modifier: Modifier = Modifier
) {

    var isDemoLive by rememberSaveable { mutableStateOf(false) }

    val sliderState = rememberSliderState(
        range = 880..1080,
        currentValue = 910f,
        barBreaks = listOf(
            BarBreak(10, 1f),
            BarBreak(5, .75f),
            BarBreak(1, .5f)
        )
    )

    BoxWithConstraints(
        modifier = modifier
    ) {
        ValuePickerSlider(
            state = sliderState,
            numSegments = maxWidth.value.toInt() * 32 / 500,
            currentValueLabel = { value ->
                Text(
                    text = when (value) {
                        911 -> stringResource(Res.string.ex_slider_radio_city)
                        927 -> stringResource(Res.string.ex_slider_big_fm)
                        935 -> stringResource(Res.string.ex_slider_red_fm)
                        983 -> stringResource(Res.string.ex_slider_radio_mirchi)
                        else -> "${value / 10f}"
                    },
                    color = PortfolioTheme.colors.primaryText,
                    modifier = Modifier.background(PortfolioTheme.colors.background)
                )
            },
            indicatorLabel = {
                if (it % 10 == 0) {
                    Text(
                        text = "${it / 10f}", color = PortfolioTheme.colors.secondaryText
                    )
                }
            },
            currentBarColor = Color.Red,
            modifier = modifier
                .border(
                    1.dp,
                    PortfolioTheme.colors.accent,
                    RoundedCornerShape(40.dp)
                )
                .padding(horizontal = 20.dp, vertical = 60.dp)
                .fillMaxWidth()
        )

        DemoPlayStopOverlay(
            isDemoLive = isDemoLive,
            onPlay = {
                onEvent(PortfolioScreenEvent.TrackEvent(AppViewModel.Events.ClickLivePreview("ValuePickerSlider")))
                isDemoLive = true
            },
            onStop = {
                onEvent(PortfolioScreenEvent.TrackEvent(AppViewModel.Events.ClickStopPreview("ValuePickerSlider")))
                isDemoLive = false
            },
            modifier = Modifier.matchParentSize(),
            overlayShape = RoundedCornerShape(40.dp)
        )
    }
}
