package com.sysdesign.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sysdesign.app.R
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.PracticeMode
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.ui.components.AppIcon
import com.sysdesign.app.ui.components.BlueprintBackground
import com.sysdesign.app.ui.screens.cards.FlashcardsScreen
import com.sysdesign.app.ui.screens.games.BottleneckGameScreen
import com.sysdesign.app.ui.screens.games.EstimationGameScreen
import com.sysdesign.app.ui.screens.games.GamesScreen
import com.sysdesign.app.ui.screens.games.MatchGameScreen
import com.sysdesign.app.ui.screens.games.OrderGameScreen
import com.sysdesign.app.ui.screens.home.HomeScreen
import com.sysdesign.app.ui.screens.learn.LearnDetailScreen
import com.sysdesign.app.ui.screens.learn.LearnHomeScreen
import com.sysdesign.app.ui.screens.onboarding.OnboardingScreen
import com.sysdesign.app.ui.screens.progress.ProgressScreen
import com.sysdesign.app.ui.screens.question.PracticeScreen
import com.sysdesign.app.ui.screens.question.QuestionScreen
import com.sysdesign.app.ui.screens.settings.SettingsScreen
import com.sysdesign.app.ui.theme.LocalExtraColors

object Dest {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val LEARN = "learn"
    const val LEARN_TOPIC = "learn/{nodeId}"
    const val LEARN_QUIZ = "learn/{nodeId}/quiz"
    const val QUESTION = "question"
    const val QUESTION_REVIEW = "question/{questionId}"
    const val CARDS = "cards"
    const val GAMES = "games"
    const val MATCH = "games/match"
    const val ORDER = "games/order"
    const val BOTTLENECK = "games/bottleneck"
    const val ESTIMATE = "games/estimate"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"

    const val PRACTICE = "practice?topic={topic}"
    const val MISTAKES = "mistakes"

    fun learnTopic(nodeId: String) = "learn/$nodeId"
    fun learnQuiz(nodeId: String) = "learn/$nodeId/quiz"
    fun reviewQuestion(questionId: String) = "question/$questionId"
    fun practice(topic: Topic? = null) = if (topic == null) "practice" else "practice?topic=${topic.name}"
}

private data class Tab(val route: String, val label: String, val icon: Int)

private val tabs = listOf(
    Tab(Dest.HOME, "Home", R.drawable.ic_today),
    Tab(Dest.LEARN, "Learn", R.drawable.ic_learn),
    Tab(Dest.CARDS, "Cards", R.drawable.ic_cards),
    Tab(Dest.GAMES, "Games", R.drawable.ic_games),
    Tab(Dest.PROGRESS, "Stats", R.drawable.ic_progress),
)

@Composable
fun SysDesignNavHost(
    state: AppState,
    repository: ProgressRepository,
    pendingRoute: String?,
    onRouteConsumed: () -> Unit,
) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination
    val showBar = tabs.any { tab -> current?.hierarchy?.any { it.route == tab.route } == true }
    val haptics = LocalHapticFeedback.current
    val extra = LocalExtraColors.current
    // Decide the start screen once; onboarding navigates to Home itself when finished.
    val start = remember { if (state.onboarded) Dest.HOME else Dest.ONBOARDING }

    fun openTab(route: String) {
        nav.navigate(route) {
            popUpTo(Dest.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingRoute, state.onboarded) {
        if (pendingRoute != null && state.onboarded) {
            if (tabs.any { it.route == pendingRoute }) {
                openTab(pendingRoute)
            } else {
                nav.navigate(pendingRoute) { launchSingleTop = true }
            }
            onRouteConsumed()
        }
    }

    BlueprintBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            bottomBar = {
                AnimatedVisibility(
                    visible = showBar,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = if (extra.isDark) 0.96f else 0.97f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
                            shadowElevation = if (extra.isDark) 2.dp else 8.dp,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                tabs.forEach { tab ->
                                    val selected = current?.hierarchy?.any { it.route == tab.route } == true
                                    val pillBg by animateColorAsState(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        tween(200),
                                        label = "tabPill",
                                    )
                                    val iconTint by animateColorAsState(
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                                        tween(200),
                                        label = "tabTint",
                                    )
                                    val labelColor by animateColorAsState(
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        tween(200),
                                        label = "tabLabel",
                                    )
                                    val interaction = remember { MutableInteractionSource() }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(pillBg)
                                            .clickable(
                                                interactionSource = interaction,
                                                indication = null,
                                            ) {
                                                if (!selected) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openTab(tab.route)
                                                }
                                            }
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        AppIcon(tab.icon, tint = iconTint, size = 20.dp)
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            tab.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 11.sp,
                                                lineHeight = 13.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            color = labelColor,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = start,
                modifier = Modifier.padding(padding),
                enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 } },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 12 } },
            ) {
                composable(Dest.ONBOARDING) {
                    OnboardingScreen(repository) {
                        nav.navigate(Dest.HOME) { popUpTo(Dest.ONBOARDING) { inclusive = true } }
                    }
                }
                composable(Dest.HOME) {
                    HomeScreen(
                        state = state,
                        repository = repository,
                        onNavigate = { route ->
                            if (tabs.any { it.route == route }) openTab(route)
                            else nav.navigate(route) { launchSingleTop = true }
                        },
                    )
                }
                composable(Dest.LEARN) {
                    LearnHomeScreen(
                        state = state,
                        onOpenNode = { nodeId ->
                            nav.navigate(Dest.learnTopic(nodeId)) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    route = Dest.LEARN_TOPIC,
                    arguments = listOf(navArgument("nodeId") { type = NavType.StringType }),
                ) { backStack ->
                    val nodeId = backStack.arguments?.getString("nodeId").orEmpty()
                    LearnDetailScreen(
                        nodeId = nodeId,
                        state = state,
                        repository = repository,
                        onBack = { nav.popBackStack() },
                        onOpenLearnHome = {
                            if (!nav.popBackStack(Dest.LEARN, inclusive = false)) {
                                openTab(Dest.LEARN)
                            }
                        },
                        onOpenNode = { targetId ->
                            if (targetId != nodeId) {
                                val targetRoute = Dest.learnTopic(targetId)
                                if (!nav.popBackStack(targetRoute, inclusive = false)) {
                                    nav.navigate(targetRoute) { launchSingleTop = true }
                                }
                            }
                        },
                        onStartQuiz = {
                            nav.navigate(Dest.learnQuiz(nodeId)) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    route = Dest.LEARN_QUIZ,
                    arguments = listOf(navArgument("nodeId") { type = NavType.StringType }),
                ) { backStack ->
                    val nodeId = backStack.arguments?.getString("nodeId").orEmpty()
                    PracticeScreen(
                        state = state,
                        repository = repository,
                        mode = PracticeMode.PRACTICE,
                        initialTopic = null,
                        learnNodeId = nodeId,
                        onBack = { nav.popBackStack() },
                        onSwitchToPractice = { nav.navigate(Dest.practice()) { launchSingleTop = true } },
                        onOpenLearn = { nav.navigate(Dest.learnTopic(it)) { launchSingleTop = true } },
                    )
                }
                composable(Dest.QUESTION) {
                    QuestionScreen(
                        state = state,
                        repository = repository,
                        onOpenLearn = { nav.navigate(Dest.learnTopic(it)) { launchSingleTop = true } },
                        reviewQuestionId = null,
                        onBack = { nav.popBackStack() },
                        onNavigate = { route ->
                            nav.popBackStack()
                            if (tabs.any { it.route == route }) openTab(route)
                            else nav.navigate(route) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    route = Dest.QUESTION_REVIEW,
                    arguments = listOf(navArgument("questionId") { type = NavType.StringType }),
                ) { backStack ->
                    val qid = backStack.arguments?.getString("questionId")
                    QuestionScreen(
                        state = state,
                        repository = repository,
                        onOpenLearn = { nav.navigate(Dest.learnTopic(it)) { launchSingleTop = true } },
                        reviewQuestionId = qid,
                        onBack = { nav.popBackStack() },
                        onNavigate = { route ->
                            nav.popBackStack()
                            if (tabs.any { it.route == route }) openTab(route)
                            else nav.navigate(route) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    route = Dest.PRACTICE,
                    arguments = listOf(navArgument("topic") { type = NavType.StringType; nullable = true; defaultValue = null }),
                ) { backStack ->
                    val topic = backStack.arguments?.getString("topic")?.let { t -> Topic.entries.firstOrNull { it.name == t } }
                    PracticeScreen(
                        state = state,
                        repository = repository,
                        onOpenLearn = { nav.navigate(Dest.learnTopic(it)) { launchSingleTop = true } },
                        mode = PracticeMode.PRACTICE,
                        initialTopic = topic,
                        onBack = { nav.popBackStack() },
                        onSwitchToPractice = {},
                    )
                }
                composable(Dest.MISTAKES) {
                    PracticeScreen(
                        state = state,
                        repository = repository,
                        onOpenLearn = { nav.navigate(Dest.learnTopic(it)) { launchSingleTop = true } },
                        mode = PracticeMode.MISTAKES,
                        initialTopic = null,
                        onBack = { nav.popBackStack() },
                        onSwitchToPractice = {
                            nav.navigate(Dest.practice()) { popUpTo(Dest.MISTAKES) { inclusive = true } }
                        },
                    )
                }
                composable(Dest.CARDS) { FlashcardsScreen(state, repository) }
                composable(Dest.GAMES) { GamesScreen(state, onNavigate = { nav.navigate(it) }) }
                composable(Dest.MATCH) { MatchGameScreen(repository, onBack = { nav.popBackStack() }) }
                composable(Dest.ORDER) { OrderGameScreen(repository, onBack = { nav.popBackStack() }) }
                composable(Dest.BOTTLENECK) { BottleneckGameScreen(repository, onBack = { nav.popBackStack() }) }
                composable(Dest.ESTIMATE) { EstimationGameScreen(repository, onBack = { nav.popBackStack() }) }
                composable(Dest.PROGRESS) {
                    ProgressScreen(
                        state = state,
                        onOpenSettings = { nav.navigate(Dest.SETTINGS) { launchSingleTop = true } },
                        onReviewQuestion = { qid -> nav.navigate(Dest.reviewQuestion(qid)) },
                    )
                }
                composable(Dest.SETTINGS) {
                    SettingsScreen(state, repository, onBack = { nav.popBackStack() })
                }
            }
        }
    }
}
