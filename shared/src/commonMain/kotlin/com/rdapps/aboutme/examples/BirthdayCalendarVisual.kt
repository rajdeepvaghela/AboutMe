package com.rdapps.aboutme.examples

import aboutme.shared.generated.resources.Res
import aboutme.shared.generated.resources.birthday_calendar_preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.rdapps.aboutme.theme.PortfolioTheme
import com.rdapps.aboutme.utils.LocalIsWideScreen
import org.jetbrains.compose.resources.painterResource

@Composable
fun BirthdayCalendarVisual(modifier: Modifier) {
    Image(
        painter = painterResource(Res.drawable.birthday_calendar_preview),
        contentScale = ContentScale.Crop,
        contentDescription = null,
        modifier = modifier.clip(RoundedCornerShape(40.dp))
            .background(PortfolioTheme.colors.secondaryBackground)
            .height(if (LocalIsWideScreen.current) 300.dp else 250.dp)
    )
}
