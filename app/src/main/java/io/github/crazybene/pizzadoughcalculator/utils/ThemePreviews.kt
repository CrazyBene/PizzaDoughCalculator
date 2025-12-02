package io.github.crazybene.pizzadoughcalculator.utils

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Devices.PIXEL_5
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "Dark Mode",
    showBackground = true,
    device = PIXEL_5,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Light Mode",
    showBackground = true,
    device = PIXEL_5,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    locale = "de",
)
annotation class ThemePreviews
