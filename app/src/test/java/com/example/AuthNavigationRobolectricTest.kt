package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.example.auth.isPlayServicesConfigCancellation
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.UiState
import com.example.data.model.StoreCategory
import com.example.i18n.ProvideAppLanguage
import com.example.ui.screens.ExploreMarketsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.IsokoGoTheme
import com.example.ui.viewmodel.CartUiState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthNavigationRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `isPlayServicesConfigCancellation detects SHA-1 and Play Services rejections vs user dismissal`() {
        assertTrue(isPlayServicesConfigCancellation("[28444] Developer console is not set up correctly."))
        assertTrue(isPlayServicesConfigCancellation("16: Cannot find a matching credential."))
        assertTrue(isPlayServicesConfigCancellation("SHA-1 certificate mismatch for caller"))
        assertFalse(isPlayServicesConfigCancellation(""))
        assertFalse(isPlayServicesConfigCancellation("activity is cancelled by the user."))
    }

    @Test
    fun `dashboard renders user session and markets even when Firestore collections are empty or loading`() {
        val kigali = RwandaGroceryCatalog.getCityById("kigali")
        composeRule.setContent {
            ProvideAppLanguage {
                IsokoGoTheme {
                    var showProfile by remember { mutableStateOf(false) }
                    if (!showProfile) {
                        ExploreMarketsScreen(
                            selectedCity = kigali,
                            selectedSector = "Kimironko",
                            selectedCategory = StoreCategory.ALL,
                            searchQuery = "",
                            cartState = CartUiState(),
                            extraReviewsByStore = emptyMap(),
                            extraRatingSumByStore = emptyMap(),
                            availableStockLookup = { it.stockCount },
                            onSelectCity = { _, _ -> },
                            onSelectCategory = {},
                            onSearchQueryChange = {},
                            onAddProduct = {},
                            onDecrementProduct = {},
                            onOpenStore = {},
                            onOpenStoreById = {},
                            onOpenCart = { showProfile = true }
                        )
                    } else {
                        ProfileScreen(
                            userName = "Zenau Munezero",
                            userEmail = "zenaumunezero@gmail.com",
                            addressesState = UiState.Error("Offline"),
                            ordersState = UiState.Success(emptyList())
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("explore_markets_list").assertIsDisplayed()
        composeRule.onNodeWithTag("compare_prices_button").assertIsDisplayed()
    }

    @Test
    fun `profile screen displays authenticated user identity even if Firestore profile or addresses fail`() {
        composeRule.setContent {
            ProvideAppLanguage {
                IsokoGoTheme {
                    ProfileScreen(
                        userName = "Zenau Munezero",
                        userEmail = "zenaumunezero@gmail.com",
                        addressesState = UiState.Loading,
                        ordersState = UiState.Error("PERMISSION_DENIED")
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Zenau Munezero").assertIsDisplayed()
        composeRule.onNodeWithText("zenaumunezero@gmail.com").assertIsDisplayed()
        composeRule.onNodeWithTag("sign_out_button").assertExists()
    }
}
