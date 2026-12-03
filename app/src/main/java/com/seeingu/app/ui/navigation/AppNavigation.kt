package com.seeingu.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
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
import com.seeingu.app.BuildConfig
import com.seeingu.app.ui.parent.*

object Routes {
    const val WELCOME = "welcome"
    const val CHILD_SETUP = "child_setup"
    const val CHILD_PERMS = "child_perms"
    const val CHILD_DONE = "child_done"
    const val CHILD_LOCK = "child_lock"
    const val CHILD_CONTROL = "child_control"
    // Parent side
    const val P_INTRO = "p_intro"
    const val P_DETAILS = "p_details"
    const val P_REGISTER = "p_register"
    const val P_WAITING = "p_waiting"
    const val P_HOME = "p_home"
    const val P_FLAGS = "p_flags"
    const val P_TIPS = "p_tips"
    const val P_QUIZ = "p_quiz"
    const val P_MENTORS = "p_mentors"
    const val P_SCHEDULE = "p_schedule/{mentorId}"
    const val P_SUMMARY = "p_summary"
    /** Developer-only raw-data view (the original message/call dashboard). */
    const val PARENT_DASH = "parent_dashboard"

    fun schedule(mentorId: String) = "p_schedule/$mentorId"
}

@Composable
fun AppNavigation(vm: AppViewModel) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            ModeSelectionScreen(
                onChild = { vm.chooseMode(AppMode.CHILD); nav.navigate(Routes.CHILD_SETUP) },
                onParent = { vm.chooseMode(AppMode.PARENT); nav.navigate(Routes.P_INTRO) },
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
        parentGraph(nav, vm)
    }
}

private fun androidx.navigation.NavGraphBuilder.parentGraph(nav: NavHostController, vm: AppViewModel) {
    val back: () -> Unit = { nav.popBackStack() }
    val home: () -> Unit = { nav.navigate(Routes.P_HOME) { popUpTo(Routes.P_HOME) { inclusive = true } } }

    composable(Routes.P_INTRO) {
        ParentIntroScreen(onBack = back, onStart = { nav.navigate(Routes.P_REGISTER) }, onDetails = { nav.navigate(Routes.P_DETAILS) })
    }
    composable(Routes.P_DETAILS) {
        ParentDetailsScreen(onBack = back, onRegister = { nav.navigate(Routes.P_REGISTER) })
    }
    composable(Routes.P_REGISTER) {
        val state by vm.parent.collectAsState()
        ParentRegisterScreen(
            state = state, onBack = back,
            onSendOtp = vm::sendOtp,
            onRegistered = { name, age -> vm.completeRegistration(name, age); nav.navigate(Routes.P_WAITING) },
        )
    }
    composable(Routes.P_WAITING) {
        val state by vm.parent.collectAsState()
        ParentWaitingScreen(state, onBack = back, onChildApproved = {
            vm.markChildPaired()
            nav.navigate(Routes.P_HOME) { popUpTo(Routes.P_INTRO) { inclusive = true } }
        })
    }
    composable(Routes.P_HOME) {
        val state by vm.parent.collectAsState()
        LaunchedEffect(Unit) { vm.loadParentSignals() }
        ParentHomeScreen(
            state = state,
            onFlags = { nav.navigate(Routes.P_FLAGS) },
            onTips = { nav.navigate(Routes.P_TIPS) },
            onQuiz = { nav.navigate(Routes.P_QUIZ) },
            onMentors = { nav.navigate(Routes.P_MENTORS) },
            onSummary = { nav.navigate(Routes.P_SUMMARY) },
            onDemoStage = vm::setDemoStage,
            onExit = { nav.navigate(Routes.WELCOME) { popUpTo(0) } },
        )
    }
    composable(Routes.P_FLAGS) {
        val state by vm.parent.collectAsState()
        ParentFlagsScreen(
            state = state, onBack = back,
            onTips = { nav.navigate(Routes.P_TIPS) },
            onQuiz = { nav.navigate(Routes.P_QUIZ) },
            onSendFeedback = vm::sendLightFeedback,
            onRawData = if (BuildConfig.DEBUG) ({ nav.navigate(Routes.PARENT_DASH) }) else null,
        )
    }
    composable(Routes.P_TIPS) {
        val state by vm.parent.collectAsState()
        ParentTipsScreen(state, onBack = back, onQuestionnaire = { nav.navigate(Routes.P_QUIZ) }, onMentors = { nav.navigate(Routes.P_MENTORS) })
    }
    composable(Routes.P_QUIZ) {
        val state by vm.parent.collectAsState()
        ParentQuestionnaireScreen(
            state = state, onBack = back,
            onToggle = vm::toggleQuizOption, onText = vm::setQuizText,
            onSubmit = { vm.submitQuiz(); nav.navigate(Routes.P_MENTORS) { popUpTo(Routes.P_HOME) } },
        )
    }
    composable(Routes.P_MENTORS) {
        val state by vm.parent.collectAsState()
        ParentMentorsScreen(
            state = state, onBack = back,
            onQuestionnaire = { nav.navigate(Routes.P_QUIZ) },
            onChoose = { nav.navigate(Routes.schedule(it)) },
            onMeetingDone = vm::markMeetingDone,
            onCancelInvite = vm::cancelMentorInvite,
            onSummary = { nav.navigate(Routes.P_SUMMARY) },
        )
    }
    composable(Routes.P_SCHEDULE) { entry ->
        val state by vm.parent.collectAsState()
        ParentScheduleScreen(
            state = state, mentorId = entry.arguments?.getString("mentorId").orEmpty(), onBack = back,
            onInvite = { id, slot, place ->
                vm.inviteMentor(id, slot, place)
                nav.navigate(Routes.P_MENTORS) { popUpTo(Routes.P_HOME) }
            },
        )
    }
    composable(Routes.P_SUMMARY) {
        val state by vm.parent.collectAsState()
        ParentMeetingSummaryScreen(
            state = state, onBack = back,
            onGoToMentors = { nav.navigate(Routes.P_MENTORS) },
            onSendFeedback = vm::sendParentMeetingFeedback,
            onBookAgain = home,
        )
    }
    composable(Routes.PARENT_DASH) {
        ParentDashboardScreen(vm = vm, onExit = back)
    }
}
