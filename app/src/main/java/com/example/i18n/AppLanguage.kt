package com.example.i18n

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class AppLanguage(
    val tag: String,
    val nativeName: String,
    val shortCode: String,
    @param:StringRes val labelRes: Int
) {
    ENGLISH("en", "English", "EN", R.string.lang_english),
    KINYARWANDA("rw", "Ikinyarwanda", "RW", R.string.lang_kinyarwanda),
    KISWAHILI("sw", "Kiswahili", "SW", R.string.lang_kiswahili),
    FRENCH("fr", "Français", "FR", R.string.lang_french);

    val locale: Locale
        get() = Locale.forLanguageTag(tag)

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag.equals(tag?.trim(), ignoreCase = true) } ?: ENGLISH
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

object LanguageManager {
    private const val PREFS_NAME = "isokogo_prefs"
    private const val KEY_LANGUAGE = "app_language"

    private val _languageFlow = MutableStateFlow(AppLanguage.ENGLISH)

    @Volatile
    private var initialized = false

    fun getSavedLanguage(context: Context): AppLanguage {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.tag))
    }

    fun ensureInitialized(context: Context): AppLanguage {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    _languageFlow.value = getSavedLanguage(context)
                    initialized = true
                }
            }
        }
        return _languageFlow.value
    }

    fun languageFlow(context: Context): StateFlow<AppLanguage> {
        ensureInitialized(context)
        return _languageFlow.asStateFlow()
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        initialized = true
        _languageFlow.value = language
    }

    fun wrapBaseContext(base: Context): Context {
        val saved = getSavedLanguage(base)
        return createLocalizedContext(base, saved)
    }

    fun createLocalizedContext(base: Context, language: AppLanguage): Context {
        val config = Configuration(base.resources.configuration).apply {
            setLocale(language.locale)
            setLayoutDirection(language.locale)
        }
        val configContext = base.createConfigurationContext(config)
        return LocalizedContextWrapper(base, configContext.resources)
    }
}

private class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources

    override fun getAssets(): AssetManager = localizedResources.assets
}

@Composable
fun ProvideAppLanguage(
    language: AppLanguage? = null,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val flow = remember(baseContext) { LanguageManager.languageFlow(baseContext) }
    val observedLanguage by flow.collectAsStateWithLifecycle()
    val activeLanguage = language ?: observedLanguage

    val localizedContext = remember(baseContext, activeLanguage) {
        LanguageManager.createLocalizedContext(baseContext, activeLanguage)
    }
    val localizedResources = localizedContext.resources
    val localizedConfig = localizedResources.configuration

    CompositionLocalProvider(
        LocalAppLanguage provides activeLanguage,
        LocalContext provides localizedContext,
        LocalResources provides localizedResources,
        LocalConfiguration provides localizedConfig,
        content = content
    )
}
