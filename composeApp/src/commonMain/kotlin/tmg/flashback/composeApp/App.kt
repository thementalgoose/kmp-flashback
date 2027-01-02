@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package tmg.flashback.composeApp

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration.Indefinite
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.rememberNavBackStack
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.feature_banner_soft_upgrade
import flashback.presentation.localisation.generated.resources.feature_banner_soft_upgrade_prompt
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tmg.flashback.composeApp.presentation.AppContainer
import tmg.flashback.composeApp.presentation.MenuItem
import tmg.flashback.composeApp.presentation.floatingNavItems
import tmg.flashback.composeApp.presentation.generateFloatingNavItems
import tmg.flashback.composeApp.presentation.navigation.AppNavigationEasterEggs
import tmg.flashback.composeApp.presentation.navigation.AppNavigationOrbiter
import tmg.flashback.composeApp.presentation.navigation.AppNavigationRail
import tmg.flashback.composeApp.presentation.navigation.AppNavigationViewModel
import tmg.flashback.composeApp.presentation.navigation.previewAppNavigationViewModel
import tmg.flashback.composeApp.presentation.sync.SyncBottomSheet
import tmg.flashback.composeApp.presentation.toScreen
import tmg.flashback.eastereggs.presentation.snow
import tmg.flashback.eastereggs.presentation.snowShelf
import tmg.flashback.eastereggs.presentation.summer
import tmg.flashback.feature.maintenance.presentation.forceupgrade.ForceUpgradeBottomSheet
import tmg.flashback.infrastructure.device.Device
import tmg.flashback.infrastructure.extensions.toEnum
import tmg.flashback.infrastructure.log.logDebug
import tmg.flashback.navigation.NavCalendar
import tmg.flashback.navigation.Screen
import tmg.flashback.navigation.appendMaster
import tmg.flashback.navigation.saveStateConfiguration
import tmg.flashback.style.AppTheme
import tmg.flashback.style.ApplicationTheme
import tmg.flashback.style.ApplicationThemePreview
import tmg.flashback.style.preview.PreviewDevices
import tmg.flashback.ui.extensions.only
import tmg.flashback.ui.navigation.FloatingHorizontalNavigationBar
import tmg.flashback.ui.navigation.NavigationType
import tmg.flashback.ui.navigation.NavigationType.BottomNav
import tmg.flashback.ui.navigation.NavigationType.NavOrbiter
import tmg.flashback.ui.navigation.floatingHorizontalNavHeight
import tmg.flashback.ui.navigation.rememberNavigationLayoutType
import tmg.flashback.xr.LocalXR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val appNavigationViewModel: AppNavigationViewModel = koinViewModel()

    ApplicationTheme {
        val toastBackground: Color = AppTheme.colors.primaryContainer
        val toastForeground: Color = AppTheme.colors.onPrimaryContainer
        LaunchedEffect(toastBackground, toastForeground) {
            appNavigationViewModel.updateToastColors(toastBackground, toastForeground)
        }

        AppContent(
            appNavigationViewModel = appNavigationViewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(
    appNavigationViewModel: AppNavigationViewModel
) {
    val appNavigationUiState = appNavigationViewModel.uiState.collectAsStateWithLifecycle()

    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val windowSizeClass = windowAdaptiveInfo.windowSizeClass

    val backStack = rememberNavBackStack(saveStateConfiguration, NavCalendar)
    DisposableEffect(backStack.lastOrNull()) {
        logDebug("Stack", "Back Stack contents: \n${backStack.joinToString(separator = "\n") { "- $it" }}")
        appNavigationViewModel.destinationUpdated(backStack.lastOrNull() as? Screen)
        return@DisposableEffect onDispose {  }
    }

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = rememberHazeState()

    // Soft upgrade
    snackbarHostState.SoftUpgrade(
        show = appNavigationUiState.value.promptSoftUpgrade,
        dismiss = { appNavigationViewModel.dismissSoftUpgrade() },
        actionPerformed = { appNavigationViewModel.openStore() }
    )

    // Screen
    val navigationType = rememberNavigationLayoutType(
        showXr = LocalXR.current.isSpatialUiEnabled
    )
    val isSubNavigation = appNavigationUiState.value.intoSubNavigation
    val showFloatingBar = (navigationType == BottomNav) &&
            appNavigationUiState.value.screen in floatingNavItems &&
            !isSubNavigation

    Box(
        modifier = Modifier
            .testTag("App")
            .background(AppTheme.colors.surface)
            .summer(appNavigationUiState.value.easterEggs.summer)
            .snow(appNavigationUiState.value.easterEggs.snow)
    ) {
        Row {
            // Navigation Rail
            if (navigationType == NavigationType.NavRail || navigationType == NavigationType.NavOrbiter) {
                AppNavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    appNavigationUiState = appNavigationUiState.value,
                    navigationItemClicked = {
                        backStack.appendMaster(it)
                    },
                    windowSizeClass = windowSizeClass,
                    insetPadding = WindowInsets.safeDrawing.asPaddingValues().only(
                        vertical = true
                    )
                )
            }

            // App Content
            AppContainer(
                windowAdaptiveInfo = windowAdaptiveInfo,
                windowSizeClass = windowSizeClass,
                navigationType = navigationType,
                appNavigationViewModel = appNavigationViewModel,
                backStack = backStack,
                modifier = Modifier
                    .weight(1f)
                    .hazeSource(state = hazeState)
            )
        }

        // Fake translucent status bar
        Box(
            modifier = Modifier
                .height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(
                    colors = listOf(AppTheme.colors.surface, Color.Transparent)
                ))
        )

        // Floating Nav from bottom
        BottomNav(
            navigationType = navigationType,
            showFloatingBar = showFloatingBar,
            easterEggs = appNavigationUiState.value.easterEggs,
            screen = appNavigationUiState.value.screen,
            hazeState = hazeState,
            itemClicked = {
                backStack.appendMaster(it)
            }
        )

        // Right Nav
//        RightNav(
//            navigationType = navigationType,
//            showFloatingBar = showFloatingBar,
//            screen = appNavigationUiState.value.screen,
//            itemClicked = {
//                backStack.appendMaster(it)
//            }
//        )

        // Snackbar
        SnackbarHost(
            navigationType = navigationType,
            showFloatingBar = showFloatingBar,
            snackbarHostState = snackbarHostState
        )

        // Initial sync
        val isOpen = remember { mutableStateOf(appNavigationUiState.value.promptContentSync) }
        if (isOpen.value) {
            SyncBottomSheet(
                hide = { isOpen.value = false },
                windowSizeClass = windowSizeClass
            )
        }

        // Force upgrade
        val forceUpgrade = remember { mutableStateOf(appNavigationUiState.value.promptForceUpgrade) }
        if (forceUpgrade.value) {
            ForceUpgradeBottomSheet(
                hide = { forceUpgrade.value = false },
                windowSizeClass = windowSizeClass
            )
        }
    }

    // XR
    if (navigationType == NavOrbiter) {
        AppNavigationOrbiter(
            appNavigationUiState = appNavigationUiState.value,
            navigationItemClicked = {
                backStack.appendMaster(it)
            }
        )
    }
}

@Composable
private fun BoxScope.BottomNav(
    navigationType: NavigationType,
    showFloatingBar: Boolean,
    easterEggs: AppNavigationEasterEggs,
    screen: Screen?,
    hazeState: HazeState,
    itemClicked: (Screen) -> Unit
) {
    val bottomNavPadding = AppTheme.dimens.medium
    val systemNavigationBarHeight = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
    val hiddenOffset = floatingHorizontalNavHeight + systemNavigationBarHeight + bottomNavPadding + 8.dp
    val bottomNavPosition = animateDpAsState(
        targetValue = when ((navigationType == BottomNav) && showFloatingBar) {
            true -> 0.dp
            false -> hiddenOffset
        },
        label = "BottomNavPosition"
    )
    if (navigationType == BottomNav) {
        val isVisible = showFloatingBar || bottomNavPosition.value < hiddenOffset
        val screen = screen
        val items = generateFloatingNavItems(screen)
        FloatingHorizontalNavigationBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset(y = bottomNavPosition.value)
                .background(Brush.verticalGradient(listOf(Color.Transparent, AppTheme.colors.surface)))
                .padding(horizontal = AppTheme.dimens.medium)
                .padding(bottom = systemNavigationBarHeight + bottomNavPadding)
                .snowShelf(easterEggs.snow, cornerRadius = floatingHorizontalNavHeight / 2, verticalOffset = 4.dp),
            list = items,
            hazeState = if (isVisible) hazeState else null,
            itemClicked = { item ->
                val menuItem = item.id.toEnum<MenuItem> { it.key } ?: return@FloatingHorizontalNavigationBar
                val screen = menuItem.toScreen() ?: return@FloatingHorizontalNavigationBar
                itemClicked(screen)
            }
        )
    }
}

@Composable
private fun BoxScope.SnackbarHost(
    navigationType: NavigationType,
    showFloatingBar: Boolean,
    snackbarHostState: SnackbarHostState
) {
    val snackbarHostPadding = animateDpAsState(
        targetValue = if (showFloatingBar && navigationType == BottomNav) floatingHorizontalNavHeight else 0.dp,
        label = "SnackbarHostPadding"
    )
    // Snackbar host
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = snackbarHostPadding.value)
            .navigationBarsPadding()
            .imePadding()
            .padding(bottom = AppTheme.dimens.medium)
    )
}

@Composable
fun SnackbarHostState.SoftUpgrade(
    show: Boolean,
    dismiss: () -> Unit,
    actionPerformed: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val message = stringResource(string.feature_banner_soft_upgrade)
    val prompt = stringResource(string.feature_banner_soft_upgrade_prompt)
    LaunchedEffect(Unit) {
        if (show) {
            coroutineScope.launch {
                val result = this@SoftUpgrade.showSnackbar(
                    message = message,
                    actionLabel = prompt,
                    withDismissAction = true,
                    duration = Indefinite
                )
                dismiss()
                if (result == SnackbarResult.ActionPerformed) {
                    actionPerformed()
                }
            }
        }
    }
}

@PreviewDevices
@Composable
private fun AppScreen() {
    ApplicationThemePreview {
        AppContent(
            appNavigationViewModel = previewAppNavigationViewModel
        )
    }
}