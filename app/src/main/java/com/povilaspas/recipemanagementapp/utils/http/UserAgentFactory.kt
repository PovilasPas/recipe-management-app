package com.povilaspas.recipemanagementapp.utils.http

import android.content.Context
import com.example.recipemanagementapp.BuildConfig

object UserAgentFactory {
    fun create(context: Context): String {
        val appName = context
            .applicationInfo
            .loadLabel(context.packageManager)
            .toString()

        val appVersion = context
            .packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "?.?"

        val contactEmail = BuildConfig.DEFAULT_CONTACT_EMAIL

        return "$appName/$appVersion ($contactEmail)"
    }
}