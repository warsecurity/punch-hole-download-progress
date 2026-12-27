package eu.hxreborn.phdp.ui.screen

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.hxreborn.phdp.R
import eu.hxreborn.phdp.prefs.Prefs
import eu.hxreborn.phdp.prefs.ScaleXy
import eu.hxreborn.phdp.ui.SettingsUiState
import eu.hxreborn.phdp.ui.SettingsViewModel
import eu.hxreborn.phdp.ui.component.CpuModuleControls
import eu.hxreborn.phdp.ui.component.EffectsSection
import eu.hxreborn.phdp.ui.component.SectionCard
import eu.hxreborn.phdp.ui.component.SettingsScaffold
import eu.hxreborn.phdp.ui.component.VerticalScrollbar
import eu.hxreborn.phdp.ui.component.preference.NavigationPreference
import eu.hxreborn.phdp.ui.component.preference.SliderPreferenceWithStepper
import eu.hxreborn.phdp.ui.component.preference.TogglePreferenceWithIcon
import eu.hxreborn.phdp.ui.component.sectionPreferenceTheme
import eu.hxreborn.phdp.ui.theme.AppTheme
import eu.hxreborn.phdp.ui.theme.DarkThemeConfig
import eu.hxreborn.phdp.ui.theme.Tokens
import me.zhanghai.compose.preference.ProvidePreferenceLocals
import me.zhanghai.compose.preference.preferenceCategory

@Composable
fun CalibrationScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRingRotation: () -> Unit,
    modifier: Modifier = Modifier,
    bottomNavPadding: Dp = 0.dp,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefsState = (uiState as? SettingsUiState.Success)?.prefs ?: return
    val fold = rememberFoldState()
    val currentScale = prefsState.ringScales[fold.slot]

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.savePref(Prefs.persistentPreview, true)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.savePref(Prefs.persistentPreview, false)
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.savePref(Prefs.persistentPreview, false) }
    }

    SettingsScaffold(
        title = stringResource(R.string.pref_calibrate_ring_title),
        onNavigateBack = onNavigateBack,
        actions = { FoldStateIndicator() },
        bottomPadding = bottomNavPadding,
        modifier = modifier,
    ) { innerPadding ->
        ProvidePreferenceLocals(theme = sectionPreferenceTheme()) {
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        top = innerPadding.calculateTopPadding() + Tokens.SpacingLg,
                        bottom = innerPadding.calculateBottomPadding() + Tokens.SpacingLg,
                    ),
            ) {
                preferenceCategory(
                    key = "calibration_position_header",
                    title = { Text(stringResource(R.string.group_position)) },
                )

                item(key = "calibration_position_section") {
                    SectionCard(
                        items =
                            listOf(
                                {
                                    NavigationPreference(
                                        onClick = onNavigateToRingRotation,
                                        title = {
                                            Text(stringResource(R.string.pref_calibrate_ring_rotation_title))
                                        },
                                        summary = {
                                            Text(stringResource(R.string.pref_calibrate_ring_rotation_summary))
                                        },
                                    )
                                },
                            ),
                    )
                }

                preferenceCategory(
                    key = "calibration_size_header",
                    title = { Text(stringResource(R.string.group_size)) },
                )

                item(key = "calibration_size_section") {
                    SectionCard(
                        items =
                            listOf(
                                {
                                    TogglePreferenceWithIcon(
                                        value = prefsState.ringScaleLinked,
                                        onValueChange = {
                                            viewModel.savePref(Prefs.ringScaleLinked, it)
                                            if (it) {
                                                viewModel.savePref(
                                                    Prefs.ringScales,
                                                    prefsState.ringScales.with(
                                                        fold.slot,
                                                        ScaleXy(currentScale.x, currentScale.x),
                                                    ),
                                                )
                                            }
                                        },
                                        title = {
                                            Text(stringResource(R.string.pref_ring_scale_linked_title))
                                        },
                                        summary = {
                                            Text(stringResource(R.string.pref_ring_scale_linked_summary))
                                        },
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = currentScale.x,
                                        onValueChange = {
                                            val next =
                                                if (prefsState.ringScaleLinked) {
                                                    ScaleXy(it, it)
                                                } else {
                                                    ScaleXy(it, currentScale.y)
                                                }
                                            viewModel.savePref(
                                                Prefs.ringScales,
                                                prefsState.ringScales.with(fold.slot, next),
                                            )
                                        },
                                        title = {
                                            Text(stringResource(R.string.pref_ring_scale_x_title))
                                        },
                                        valueRange = Prefs.ringScaleX.range!!,
                                        defaultValue = Prefs.ringScaleX.default,
                                        onReset = {
                                            val next =
                                                if (prefsState.ringScaleLinked) {
                                                    ScaleXy(
                                                        Prefs.ringScaleX.default,
                                                        Prefs.ringScaleY.default,
                                                    )
                                                } else {
                                                    ScaleXy(Prefs.ringScaleX.default, currentScale.y)
                                                }
                                            viewModel.savePref(
                                                Prefs.ringScales,
                                                prefsState.ringScales.with(fold.slot, next),
                                            )
                                        },
                                        stepSize = 0.05f,
                                        decimalPlaces = 2,
                                        suffix = "x",
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = currentScale.y,
                                        onValueChange = {
                                            viewModel.savePref(
                                                Prefs.ringScales,
                                                prefsState.ringScales.with(
                                                    fold.slot,
                                                    ScaleXy(currentScale.x, it),
                                                ),
                                            )
                                        },
                                        title = {
                                            Text(stringResource(R.string.pref_ring_scale_y_title))
                                        },
                                        valueRange = Prefs.ringScaleY.range!!,
                                        defaultValue = Prefs.ringScaleY.default,
                                        onReset = {
                                            viewModel.savePref(
                                                Prefs.ringScales,
                                                prefsState.ringScales.with(
                                                    fold.slot,
                                                    ScaleXy(currentScale.x, Prefs.ringScaleY.default),
                                                ),
                                            )
                                        },
                                        stepSize = 0.05f,
                                        decimalPlaces = 2,
                                        suffix = "x",
                                        enabled = !prefsState.ringScaleLinked,
                                    )
                                },
                            ),
                    )
                }

                preferenceCategory(
                    key = "calibration_corners_header",
                    title = { Text(stringResource(R.string.group_corners)) },
                )

                item(key = "calibration_corners_section") {
                    SectionCard(
                        items =
                            listOf(
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cornerLeftW,
                                        onValueChange = { viewModel.savePref(Prefs.cornerLeftW, it) },
                                        title = { Text(stringResource(R.string.pref_corner_left_w_title)) },
                                        valueRange = Prefs.cornerLeftW.range!!,
                                        defaultValue = Prefs.cornerLeftW.default,
                                        onReset = { viewModel.savePref(Prefs.cornerLeftW, Prefs.cornerLeftW.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.pathMode,
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cornerLeftH,
                                        onValueChange = { viewModel.savePref(Prefs.cornerLeftH, it) },
                                        title = { Text(stringResource(R.string.pref_corner_left_h_title)) },
                                        valueRange = Prefs.cornerLeftH.range!!,
                                        defaultValue = Prefs.cornerLeftH.default,
                                        onReset = { viewModel.savePref(Prefs.cornerLeftH, Prefs.cornerLeftH.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.pathMode,
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cornerRightW,
                                        onValueChange = { viewModel.savePref(Prefs.cornerRightW, it) },
                                        title = { Text(stringResource(R.string.pref_corner_right_w_title)) },
                                        valueRange = Prefs.cornerRightW.range!!,
                                        defaultValue = Prefs.cornerRightW.default,
                                        onReset = { viewModel.savePref(Prefs.cornerRightW, Prefs.cornerRightW.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.pathMode,
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cornerRightH,
                                        onValueChange = { viewModel.savePref(Prefs.cornerRightH, it) },
                                        title = { Text(stringResource(R.string.pref_corner_right_h_title)) },
                                        valueRange = Prefs.cornerRightH.range!!,
                                        defaultValue = Prefs.cornerRightH.default,
                                        onReset = { viewModel.savePref(Prefs.cornerRightH, Prefs.cornerRightH.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.pathMode,
                                    )
                                },
                            ),
                    )
                }

                preferenceCategory(
                    key = "calibration_effects_header",
                    title = { Text("Line effects (notch mode)") },
                )

                item(key = "calibration_effects_section") {
                    EffectsSection(prefsState, viewModel)
                }

                preferenceCategory(
                    key = "calibration_cpu_header",
                    title = { Text(stringResource(R.string.group_cpu)) },
                )

                item(key = "calibration_cpu_section") {
                    SectionCard(
                        items =
                            listOf(
                                {
                                    TogglePreferenceWithIcon(
                                        value = prefsState.cpuEnabled,
                                        onValueChange = { viewModel.savePref(Prefs.cpuEnabled, it) },
                                        title = { Text(stringResource(R.string.pref_cpu_enabled_title)) },
                                        summary = { Text(stringResource(R.string.pref_cpu_enabled_summary)) },
                                    )
                                },
                                {
                                    CpuModuleControls(
                                        enabled = prefsState.cpuEnabled,
                                        speed = prefsState.cpuSpeed,
                                        onSpeedChange = { viewModel.savePref(Prefs.cpuSpeed, it) },
                                    )
                                },
                                {
                                    TogglePreferenceWithIcon(
                                        value = prefsState.cpuLeft,
                                        onValueChange = { viewModel.savePref(Prefs.cpuLeft, it) },
                                        title = { Text(stringResource(R.string.pref_cpu_left_title)) },
                                        summary = { Text(stringResource(R.string.pref_cpu_left_summary)) },
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cpuLength,
                                        onValueChange = { viewModel.savePref(Prefs.cpuLength, it) },
                                        title = { Text(stringResource(R.string.pref_cpu_length_title)) },
                                        valueRange = Prefs.cpuLength.range!!,
                                        defaultValue = Prefs.cpuLength.default,
                                        onReset = { viewModel.savePref(Prefs.cpuLength, Prefs.cpuLength.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.cpuEnabled,
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cpuWidth,
                                        onValueChange = { viewModel.savePref(Prefs.cpuWidth, it) },
                                        title = { Text(stringResource(R.string.pref_cpu_width_title)) },
                                        valueRange = Prefs.cpuWidth.range!!,
                                        defaultValue = Prefs.cpuWidth.default,
                                        onReset = { viewModel.savePref(Prefs.cpuWidth, Prefs.cpuWidth.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.cpuEnabled,
                                    )
                                },
                                {
                                    SliderPreferenceWithStepper(
                                        value = prefsState.cpuBottom,
                                        onValueChange = { viewModel.savePref(Prefs.cpuBottom, it) },
                                        title = { Text(stringResource(R.string.pref_cpu_bottom_title)) },
                                        valueRange = Prefs.cpuBottom.range!!,
                                        defaultValue = Prefs.cpuBottom.default,
                                        onReset = { viewModel.savePref(Prefs.cpuBottom, Prefs.cpuBottom.default) },
                                        stepSize = 1f,
                                        decimalPlaces = 0,
                                        suffix = "dp",
                                        enabled = prefsState.cpuEnabled,
                                    )
                                },
                            ),
                    )
                }

                preferenceCategory(
                    key = "calibration_advanced_header",
                    title = { Text(stringResource(R.string.group_advanced)) },
                )

                item(key = "calibration_advanced_section") {
                    SectionCard(
                        items =
                            listOf(
                                {
                                    TogglePreferenceWithIcon(
                                        value = prefsState.notifyPulse,
                                        onValueChange = { viewModel.savePref(Prefs.notifyPulse, it) },
                                        title = { Text(stringResource(R.string.pref_notify_title)) },
                                        summary = { Text(stringResource(R.string.pref_notify_summary)) },
                                    )
                                },
                                {
                                    TogglePreferenceWithIcon(
                                        value = prefsState.pathMode,
                                        onValueChange = {
                                            viewModel.savePref(Prefs.pathMode, it)
                                        },
                                        title = {
                                            Text(stringResource(R.string.pref_path_mode_title))
                                        },
                                        summary = {
                                            Text(stringResource(R.string.pref_path_mode_summary))
                                        },
                                    )
                                },
                            ),
                    )
                }
            }
            VerticalScrollbar(listState, innerPadding)
        }
    }
}

@Suppress("ViewModelConstructorInComposable")
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CalibrationScreenPreview() {
    AppTheme(darkThemeConfig = DarkThemeConfig.DARK) {
        CalibrationScreen(
            viewModel = PreviewViewModel(),
            onNavigateBack = {},
            onNavigateToRingRotation = {},
        )
    }
}
