package com.sberg413.rickandmorty.utils

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "Light",
    group = "Phone",
    device = Devices.PIXEL_7,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Dark",
    group = "Phone",
    device = Devices.PIXEL_7,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Large font",
    group = "Phone",
    device = Devices.PIXEL_7,
    showSystemUi = true,
    fontScale = 2f
)
annotation class RMFullScreenPreviews

@Preview(
    name = "Landscape phone",
    group = "Adaptive",
    device = "spec:width=915dp,height=412dp,orientation=landscape",
    showSystemUi = true
)
@Preview(
    name = "Tablet",
    group = "Adaptive",
    device = Devices.PIXEL_TABLET,
    showSystemUi = true
)
annotation class RMAdaptivePreviews
