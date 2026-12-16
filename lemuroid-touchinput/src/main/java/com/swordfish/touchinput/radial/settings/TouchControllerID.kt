package com.swordfish.touchinput.radial.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.swordfish.touchinput.radial.layouts.GBALeft
import com.swordfish.touchinput.radial.layouts.GBARight
import com.swordfish.touchinput.radial.layouts.GBLeft
import com.swordfish.touchinput.radial.layouts.GBRight
import gg.padkit.PadKitScope

enum class TouchControllerID {
    GB,
    GBA,
    ;

    class Config(
        val leftComposable: @Composable PadKitScope.(
            modifier: Modifier,
            settings: TouchControllerSettingsManager.Settings,
        ) -> Unit,
        val rightComposable: @Composable PadKitScope.(
            modifier: Modifier,
            settings: TouchControllerSettingsManager.Settings,
        ) -> Unit,
    )

    companion object {
        fun getConfig(id: TouchControllerID): Config {
            return when (id) {
                GB ->
                    Config(
                        { modifier, settings -> GBLeft(modifier, settings) },
                        { modifier, settings -> GBRight(modifier, settings) },
                    )

                GBA ->
                    Config(
                        { modifier, settings -> GBALeft(modifier, settings) },
                        { modifier, settings -> GBARight(modifier, settings) },
                    )
            }
        }
    }
}
