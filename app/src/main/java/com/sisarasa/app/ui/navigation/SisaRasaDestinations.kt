package com.sisarasa.app.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val PROFILE = "profile"
    const val RESEP_DETAIL = "resep_detail/{resepId}"
    const val RESEP_FORM = "resep_form?resepId={resepId}"

    fun resepDetail(resepId: Int) = "resep_detail/$resepId"
    fun resepForm(resepId: Int = -1) = "resep_form?resepId=$resepId"
}

enum class MainTab(val route: String, val label: String) {
    HOME("tab_home", "Beranda"),
    MODERASI("tab_moderasi", "Moderasi"),
    MY_RESEP("tab_my_resep", "Resep Saya"),
    MEAL_PLAN("tab_meal_plan", "Meal Plan"),
    KOLEKSI("tab_koleksi", "Koleksi")
}