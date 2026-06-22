package com.mak1m.managermax.presentation.navigation

sealed class Screen(val route: String) {
    // Main screens
    data object Home : Screen("home")
    data object TaskList : Screen("task_list")
    data object CreateTask : Screen("create_task")
    data object TaskDetail : Screen("task_detail/{taskId}") {
        fun createRoute(taskId: Long) = "task_detail/$taskId"
    }
    data object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(taskId: Long) = "edit_task/$taskId"
    }

    // Timer
    data object Timer : Screen("timer/{taskId}") {
        fun createRoute(taskId: Long) = "timer/$taskId"
    }

    // Pomodoro
    data object Pomodoro : Screen("pomodoro")
    data object PomodoroWithTask : Screen("pomodoro/{taskId}") {
        fun createRoute(taskId: Long) = "pomodoro/$taskId"
    }

    // GTD screens
    data object GTDInbox : Screen("gtd_inbox")
    data object GTDNextActions : Screen("gtd_next_actions")
    data object GTDProjects : Screen("gtd_projects")
    data object GTDProjectDetail : Screen("gtd_project/{projectId}") {
        fun createRoute(projectId: Long) = "gtd_project/$projectId"
    }
    data object GTDWeeklyReview : Screen("gtd_weekly_review")

    // Settings
    data object Settings : Screen("settings")
    data object CategoryManagement : Screen("category_management")

    // Statistics
    data object Statistics : Screen("statistics")
}