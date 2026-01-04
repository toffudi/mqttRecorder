package com.denicks21.mqttrecorder.navigation

sealed class NavScreens(val route: String) {
    object IntroPage : NavScreens("IntroPage")
    object HomePage : NavScreens("HomePage")
    object RecorderPlayerPage : NavScreens("RecorderPlayerPage")
    object AudioPlayerPage : NavScreens("AudioPlayerPage")
}