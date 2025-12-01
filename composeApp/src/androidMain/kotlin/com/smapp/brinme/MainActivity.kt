package com.smapp.brinme

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.compose.rememberNavController
import com.smapp.brinme.storage.AndroidAppSettingsStorage

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = AndroidAppSettingsStorage.Factory.getInstance(this).appSettings

        setContent {
            HitchhikingTheme(settings) {
                val navController = rememberNavController()
                NavGraph(navController = navController, context = this)
            }
        }
    }
}
