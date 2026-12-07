package com.erkamyazilim.guvenliktarayici.ui.navigation

object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val SCANNING = "scanning"

    /** id = -1 => az önce bitmiş taramayı (ViewModel durumundan) göster. */
    const val RESULTS = "results/{id}"
    const val REPORT = "report/{id}"

    fun results(id: Long) = "results/$id"
    fun report(id: Long) = "report/$id"

    const val CURRENT_SCAN_ID = -1L
}
