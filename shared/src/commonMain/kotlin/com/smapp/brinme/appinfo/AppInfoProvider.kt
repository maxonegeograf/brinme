package com.smapp.brinme.appinfo

interface AppInfoProvider {
    fun getAppName(): String
    fun getAppVersion(): String
}
