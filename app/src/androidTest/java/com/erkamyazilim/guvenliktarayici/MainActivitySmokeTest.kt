package com.erkamyazilim.guvenliktarayici

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uygulamanın gerçek bir cihaz/emülatörde açıldığını ve ana ekranın göründüğünü
 * doğrulayan basit bir "duman testi" (smoke test). CI, APK'yı GitHub Releases'e
 * yüklemeden önce bu testi bir Android emülatöründe çalıştırır.
 */
@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun anaEkranAciliyorVeBaslikGorunuyor() {
        composeRule.onNodeWithText("APK Güvenlik Tarayıcı").assertExists()
        composeRule.onNodeWithText("Dosya Seç").assertExists()
    }
}
