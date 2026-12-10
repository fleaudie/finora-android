package com.fleaudie.finora.feature.settings

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.pm.PackageInfoCompat
import com.fleaudie.finora.R

internal fun resolveAppVersion(context: Context): String =
    try {
        @Suppress("DEPRECATION")
        val packageInfo =
            context.packageManager.getPackageInfo(
                context.packageName,
                0,
            )

        packageInfo.versionName
            ?: PackageInfoCompat.getLongVersionCode(packageInfo).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        context.getString(R.string.settings_version_unknown)
    }
