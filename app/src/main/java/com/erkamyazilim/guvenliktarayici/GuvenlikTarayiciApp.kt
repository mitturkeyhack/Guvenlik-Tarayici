package com.erkamyazilim.guvenliktarayici

import android.app.Application
import com.erkamyazilim.guvenliktarayici.data.AppDatabase

/**
 * Uygulama sınıfı. Veritabanı burada tek örnek (singleton) olarak tutulur,
 * böylece tüm ekranlar aynı geçmiş kaydına erişir.
 */
class GuvenlikTarayiciApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}
