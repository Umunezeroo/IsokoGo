package com.example.i18n

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

sealed interface UiText {
    data class StringRef(@param:StringRes val resId: Int)

    data class Resource(
        @param:StringRes val resId: Int,
        val args: List<Any> = emptyList()
    ) : UiText

    data class Dynamic(val value: String) : UiText

    fun resolve(context: Context): String = when (this) {
        is Dynamic -> value
        is Resource -> {
            if (args.isEmpty()) {
                context.getString(resId)
            } else {
                val resolvedArgs = args.map { arg ->
                    when (arg) {
                        is StringRef -> context.getString(arg.resId)
                        is UiText -> arg.resolve(context)
                        else -> arg
                    }
                }.toTypedArray()
                context.getString(resId, *resolvedArgs)
            }
        }
    }

    @Composable
    fun asString(): String {
        val context = LocalContext.current
        // Subscribe to LocalAppLanguage changes so strings re-resolve immediately on switch.
        LocalAppLanguage.current
        return resolve(context)
    }
}
