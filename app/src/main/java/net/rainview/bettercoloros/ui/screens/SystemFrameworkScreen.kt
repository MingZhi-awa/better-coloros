package net.rainview.bettercoloros.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import kotlinx.coroutines.launch
import net.rainview.bettercoloros.R
import net.rainview.bettercoloros.config.PrefKeys
import net.rainview.bettercoloros.config.XposedBridgeState
import net.rainview.bettercoloros.ui.CouiPage
import net.rainview.bettercoloros.ui.ScopeRegistry

@Composable
fun SystemFrameworkScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val disableAppStartConfirm = XposedBridgeState.sysDisableAppStartConfirm
    val serviceBound = XposedBridgeState.remotePrefs != null
    val unavailableMsg = stringResource(R.string.prefs_unavailable)
    val scopeName = remember(context) {
        ScopeRegistry.resolveLabel(context, PrefKeys.SYSTEM_FRAMEWORK_PKG, R.string.scope_sys_name)
    }

    CouiPage(
        title = scopeName,
        modifier = modifier,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    ) {
        if (!serviceBound) {
            item(key = "service_notice") {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                ) {
                    BasicComponent(
                        title = stringResource(R.string.home_status_inactive),
                        summary = unavailableMsg,
                    )
                }
            }
        }

        item(key = "launch_control") {
            SmallTitle(text = stringResource(R.string.scope_sys_category_launch))
            Card(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
            ) {
                SwitchPreference(
                    title = stringResource(R.string.scope_sys_app_start_title),
                    summary = stringResource(R.string.scope_sys_app_start_summary),
                    checked = disableAppStartConfirm,
                    onCheckedChange = { checked ->
                        val saved = XposedBridgeState.setSysDisableAppStartConfirm(checked)
                        if (!saved) {
                            scope.launch { snackbarHostState.showSnackbar(unavailableMsg) }
                        }
                    },
                )
            }
        }
    }
}
