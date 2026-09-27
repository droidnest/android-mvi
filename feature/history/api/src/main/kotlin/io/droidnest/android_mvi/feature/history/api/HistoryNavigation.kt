package io.droidnest.android_mvi.feature.history.api

import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import kotlinx.serialization.Serializable

@Serializable
data object HistoryRoute

fun NavController.navigateToHistory(builder: NavOptionsBuilder.() -> Unit = {}) =
    navigate(HistoryRoute) {
        launchSingleTop = true
        builder()
    }
