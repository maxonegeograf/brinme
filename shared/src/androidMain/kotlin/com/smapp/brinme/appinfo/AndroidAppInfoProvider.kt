package com.smapp.brinme.appinfo

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

class AndroidAppInfoProvider(private val context: Context) : AppInfoProvider {

    override fun getAppName(): String {
        return context.applicationInfo.loadLabel(context.packageManager).toString()
    }

    override fun getAppVersion(): String {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }

        return packageInfo.versionName.toString()
    }
}
