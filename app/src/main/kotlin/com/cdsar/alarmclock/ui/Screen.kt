package com.cdsar.alarmclock.ui

/** Route argument key shared between [AppNavHost] and [GroupDetailViewModel]. */
const val ARG_GROUP_ID = "groupId"

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object GroupList : Screen("group_list")
    object CreateGroup : Screen("create_group")
    object GroupDetail : Screen("group_detail/{$ARG_GROUP_ID}") {
        /** Builds the concrete route string for a specific group ID. */
        fun withId(groupId: Long) = "group_detail/$groupId"
    }
    object EditGroup : Screen("edit_group/{$ARG_GROUP_ID}") {
        fun withId(groupId: Long) = "edit_group/$groupId"
    }
    object CreateSingleAlarm : Screen("create_single_alarm")
    object Settings : Screen("settings")
}
