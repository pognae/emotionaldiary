package com.emotionaldiary.ui.navigation

object Routes {
    const val Home = "home"
    const val Compose = "compose"
    const val Detail = "detail/{id}"

    fun detail(id: String) = "detail/$id"
}
