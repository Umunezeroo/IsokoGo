package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.LanguageManager
import com.example.i18n.ProvideAppLanguage
import com.example.ui.components.LanguagePillButton
import com.example.ui.components.LanguageSelectorBottomSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.IsokoGoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultilingualRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Context

    @Before
    fun resetLanguagePrefs() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences("isokogo_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        LanguageManager.setLanguage(appContext, AppLanguage.ENGLISH)
    }

    @Test
    fun `default saved language is English when preferences are empty`() {
        appContext.getSharedPreferences("isokogo_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val saved = LanguageManager.getSavedLanguage(appContext)
        assertEquals(AppLanguage.ENGLISH, saved)
    }

    @Test
    fun `all four locales resolve translations cleanly without literal double percent`() {
        val navExplore = mutableSetOf<String>()
        val signInCta = mutableSetOf<String>()
        val profileTitles = mutableSetOf<String>()
        val avocadoNames = mutableSetOf<String>()

        AppLanguage.entries.forEach { lang ->
            val ctx = LanguageManager.createLocalizedContext(appContext, lang)
            val res = ctx.resources

            assertEquals("IsokoGo", res.getString(R.string.app_name))
            val rescueCap = res.getString(R.string.food_rescue_discount_cap)
            assertFalse("Double percent leaked in ${lang.tag}: $rescueCap", rescueCap.contains("%%"))
            assertTrue("Expected percent sign in ${lang.tag}: $rescueCap", rescueCap.contains("%"))

            // Parameterized formatting sanity checks across all 4 locales
            val minOrderMsg = res.getString(R.string.min_order_warning, "2,000 RWF", "Kimironko Fresh Market", "4,000 RWF")
            assertTrue(minOrderMsg.contains("2,000 RWF"))
            val basketBar = res.getString(R.string.view_basket_items_total, 3, "6,400 RWF")
            assertTrue(basketBar.contains("3") && basketBar.contains("6,400 RWF"))
            val rescueBadge = res.getString(R.string.rescue_badge_pct, 30)
            assertTrue(rescueBadge.contains("30%"))
            val storeMeta = res.getString(R.string.store_meta_row, "Kimironko", 97, "3,000 RWF")
            assertTrue(storeMeta.contains("97%") && storeMeta.contains("3,000 RWF"))

            navExplore.add(res.getString(R.string.nav_explore))
            signInCta.add(res.getString(R.string.sign_in_google))
            profileTitles.add(res.getString(R.string.profile_title))
            avocadoNames.add(res.getString(R.string.prod_avocados))
        }

        assertEquals(4, navExplore.size)
        assertEquals(4, signInCta.size)
        assertEquals(4, profileTitles.size)
        assertEquals(4, avocadoNames.size)
    }

    @Test
    fun `localized context wrapper preserves underlying Activity instance`() {
        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val wrapped = LanguageManager.createLocalizedContext(activity, AppLanguage.KINYARWANDA)

        var current: Context? = wrapped
        var foundActivity: Activity? = null
        while (current is ContextWrapper) {
            if (current is Activity) {
                foundActivity = current
                break
            }
            current = current.baseContext
        }
        assertSame(activity, foundActivity)
    }

    @Test
    fun `profile screen language switcher updates UI immediately and persists across all four languages`() {
        composeRule.setContent {
            ProvideAppLanguage {
                IsokoGoTheme {
                    ProfileScreen(
                        userName = "Aline Mukamana",
                        userEmail = "aline@example.rw",
                        addressesState = UiState.Success(emptyList()),
                        ordersState = UiState.Success(emptyList())
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Starts in English by default
        composeRule.onNodeWithText("Your Account").assertIsDisplayed()

        // Switch to Kinyarwanda
        composeRule.onNodeWithTag("language_option_rw").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Konti Yawe").performScrollTo().assertIsDisplayed()
        assertEquals(AppLanguage.KINYARWANDA, LanguageManager.getSavedLanguage(appContext))

        // Switch to Kiswahili
        composeRule.onNodeWithTag("language_option_sw").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Akaunti Yako").performScrollTo().assertIsDisplayed()
        assertEquals(AppLanguage.KISWAHILI, LanguageManager.getSavedLanguage(appContext))

        // Switch to French
        composeRule.onNodeWithTag("language_option_fr").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Votre Compte").performScrollTo().assertIsDisplayed()
        assertEquals(AppLanguage.FRENCH, LanguageManager.getSavedLanguage(appContext))

        // Switch back to English
        composeRule.onNodeWithTag("language_option_en").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your Account").performScrollTo().assertIsDisplayed()
        assertEquals(AppLanguage.ENGLISH, LanguageManager.getSavedLanguage(appContext))
    }

    @Test
    fun `language pill opens bottom sheet and switches localized CTA text across locales`() {
        composeRule.setContent {
            ProvideAppLanguage {
                IsokoGoTheme {
                    var showSheet by remember { mutableStateOf(false) }
                    if (showSheet) {
                        LanguageSelectorBottomSheet(onDismiss = { showSheet = false })
                    }
                    Column {
                        LanguagePillButton(onClick = { showSheet = true })
                        Button(onClick = {}) {
                            Text(text = stringResource(R.string.sign_in_google))
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign in with Google").assertIsDisplayed()

        // Open sheet and choose Kinyarwanda
        composeRule.onNodeWithTag("auth_language_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_option_rw").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Injira ukoresheje Google").assertIsDisplayed()

        // Re-open sheet and choose Kiswahili
        composeRule.onNodeWithTag("auth_language_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_option_sw").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Ingia kwa Google").assertIsDisplayed()

        // Re-open sheet and choose French
        composeRule.onNodeWithTag("auth_language_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_option_fr").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Se connecter avec Google").assertIsDisplayed()
    }
}
