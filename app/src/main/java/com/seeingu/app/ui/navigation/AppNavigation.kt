package com.seeingu.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.seeingu.app.data.model.AppMode
import com.seeingu.app.ui.AppViewModel
import com.seeingu.app.ui.child.ChildControlScreen
import com.seeingu.app.ui.child.ChildDoneScreen
import com.seeingu.app.ui.child.ChildLockScreen
import com.seeingu.app.ui.child.ChildPermissionsScreen
import com.seeingu.app.ui.child.ChildSetupScreen
import com.seeingu.app.ui.onboarding.ModeSelectionScreen
import com.seeingu.app.ui.parent.ParentDashboardScreen
import com.seeingu.app.ui.parent.ParentPairScreen

object Routes {
    const val WELCOME = "welcome"
    const val CHILD_SETUP = "child_setup"
    const val CHILD_PERMS = "child_perms"
    const val CHILD_DONE = "child_done"
    const val CHILD_LOCK = "child_lock"
    const val CHILD_CONTROL = "child_control"
    const val PARENT_PAIR = "parent_pair"
    const val PARENT_DASH = "parent_dashboard"
}

@Composable
fun AppNavigation(vm: AppViewModel) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            ModeSelectionScreen(
                onChild = { vm.chooseMode(AppMode.CHILD); nav.navigate(Routes.CHILD_SETUP) },
                onParent = { vm.chooseMode(AppMode.PARENT); nav.navigate(Routes.PARENT_PAIR) },
            )
        }
        composable(Routes.CHILD_SETUP) {
            ChildSetupScreen(
                onBack = { nav.popBackStack() },
                onContinue = { pin -> vm.setPendingPin(pin); nav.navigate(Routes.CHILD_PERMS) },
            )
        }
        composable(Routes.CHILD_PERMS) {
            ChildPermissionsScreen(
                onBack = { nav.popBackStack() },
                onContinue = { vm.completeChildSetup(); nav.navigate(Routes.CHILD_DONE) },
            )
        }
        composable(Routes.CHILD_DONE) {
            ChildDoneScreen(
                capturedCount = vm.capturedCount(),
                onFinish = { nav.navigate(Routes.CHILD_LOCK) },
            )
        }
        composable(Routes.CHILD_LOCK) {
            ChildLockScreen(
                verify = { input -> vm.verifyPin(input) },
                onUnlocked = { nav.navigate(Routes.CHILD_CONTROL) },
            )
        }
        composable(Routes.CHILD_CONTROL) {
            ChildControlScreen(
                capturedCount = vm.capturedCount(),
                onWipe = { vm.wipe(); nav.navigate(Routes.WELCOME) { popUpTo(Routes.WELCOME) { inclusive = true } } },
                onHide = { nav.navigate(Routes.CHILD_LOCK) { popUpTo(Routes.CHILD_LOCK) { inclusive = true } } },
            )
        }
        composable(Routes.PARENT_PAIR) {
            ParentPairScreen(
                onBack = { nav.popBackStack() },
                onPaired = { nav.navigate(Routes.PARENT_DASH) },
            )
        }
        composable(Routes.PARENT_DASH) {
            ParentDashboardScreen(vm = vm, onExit = {
                nav.navigate(Routes.WELCOME) { popUpTo(Routes.WELCOME) { inclusive = true } }
            })
        }
    }
}
