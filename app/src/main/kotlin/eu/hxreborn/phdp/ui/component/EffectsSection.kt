package eu.hxreborn.phdp.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessHigh
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import eu.hxreborn.phdp.prefs.Prefs
import eu.hxreborn.phdp.ui.SettingsViewModel
import eu.hxreborn.phdp.ui.component.preference.ColorPreference
import eu.hxreborn.phdp.ui.component.preference.SliderPreferenceWithReset
import eu.hxreborn.phdp.ui.component.preference.TogglePreferenceWithIcon
import eu.hxreborn.phdp.ui.state.AppPrefs

@Composable
fun EffectsSection(
    prefs: AppPrefs,
    viewModel: SettingsViewModel,
) {
    SectionCard(
        items =
            buildList<@Composable () -> Unit> {
                add {
                    TogglePreferenceWithIcon(
                        value = prefs.musicFx,
                        onValueChange = { viewModel.savePref(Prefs.musicFx, it) },
                        title = { Text("Music effect") },
                    )
                }
                if (prefs.musicFx) {
                    add {
                        TogglePreferenceWithIcon(
                            value = prefs.musicRandom,
                            onValueChange = { viewModel.savePref(Prefs.musicRandom, it) },
                            title = { Text("Music: random colours") },
                        )
                    }
                }
                if (prefs.musicFx && !prefs.musicRandom) {
                    add {
                        ColorPreference(
                            value = prefs.musicColor,
                            onValueChange = { viewModel.savePref(Prefs.musicColor, it) },
                            icon = { Icon(Icons.Outlined.BrightnessHigh, contentDescription = null) },
                            title = { Text("Music colour") },
                            summary = { Text("Tap to choose") },
                        )
                    }
                }
                if (prefs.musicFx) {
                    add {
                        SliderPreferenceWithReset(
                            value = prefs.musicSpeed,
                            onValueChange = { viewModel.savePref(Prefs.musicSpeed, it) },
                            icon = { Icon(Icons.Outlined.Speed, contentDescription = null) },
                            title = { Text("Music speed") },
                            summary = { Text("How fast the line sweeps") },
                            valueRange = Prefs.musicSpeed.range!!,
                            defaultValue = Prefs.musicSpeed.default,
                            onReset = { viewModel.savePref(Prefs.musicSpeed, Prefs.musicSpeed.default) },
                            valueText = { Text("%.2fx".format(it)) },
                        )
                    }
                }
                add {
                    TogglePreferenceWithIcon(
                        value = prefs.callFx,
                        onValueChange = { viewModel.savePref(Prefs.callFx, it) },
                        title = { Text("Call effect") },
                    )
                }
                if (prefs.callFx) {
                    add {
                        TogglePreferenceWithIcon(
                            value = prefs.callRandom,
                            onValueChange = { viewModel.savePref(Prefs.callRandom, it) },
                            title = { Text("Call: random colours") },
                        )
                    }
                }
                if (prefs.callFx && !prefs.callRandom) {
                    add {
                        ColorPreference(
                            value = prefs.callColor,
                            onValueChange = { viewModel.savePref(Prefs.callColor, it) },
                            icon = { Icon(Icons.Outlined.BrightnessHigh, contentDescription = null) },
                            title = { Text("Call colour") },
                            summary = { Text("Tap to choose") },
                        )
                    }
                }
                if (prefs.callFx) {
                    add {
                        SliderPreferenceWithReset(
                            value = prefs.callSpeed,
                            onValueChange = { viewModel.savePref(Prefs.callSpeed, it) },
                            icon = { Icon(Icons.Outlined.Speed, contentDescription = null) },
                            title = { Text("Call speed") },
                            summary = { Text("How fast the line sweeps") },
                            valueRange = Prefs.callSpeed.range!!,
                            defaultValue = Prefs.callSpeed.default,
                            onReset = { viewModel.savePref(Prefs.callSpeed, Prefs.callSpeed.default) },
                            valueText = { Text("%.2fx".format(it)) },
                        )
                    }
                }
                add {
                    TogglePreferenceWithIcon(
                        value = prefs.lightFx,
                        onValueChange = { viewModel.savePref(Prefs.lightFx, it) },
                        title = { Text("Light mode (line always lit)") },
                    )
                }
                if (prefs.lightFx) {
                    add {
                        ColorPreference(
                            value = prefs.lightColor,
                            onValueChange = { viewModel.savePref(Prefs.lightColor, it) },
                            icon = { Icon(Icons.Outlined.BrightnessHigh, contentDescription = null) },
                            title = { Text("Light colour") },
                            summary = { Text("Tap to choose") },
                        )
                    }
                }
            },
    )
}
