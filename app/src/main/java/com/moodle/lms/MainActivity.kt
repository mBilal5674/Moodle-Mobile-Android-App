package com.moodle.lms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.moodle.lms.data.remote.AppConfig
import com.moodle.lms.data.remote.NetworkModule
import com.moodle.lms.data.repository.MoodleRepository
import com.moodle.lms.ui.navigation.AppNavHost
import com.moodle.lms.ui.theme.MoodleLMSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        val repository = MoodleRepository(
            api = NetworkModule.moodleApi,
            token = AppConfig.TOKEN,
            userId = AppConfig.USER_ID
        )


        setContent {
            MoodleLMSTheme {
                AppNavHost(repository = repository)
            }
        }
    }
}
