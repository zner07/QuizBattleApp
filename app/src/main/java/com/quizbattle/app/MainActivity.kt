package com.quizbattle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.quizbattle.app.navigation.QuizBattleNavHost
import com.quizbattle.app.ui.theme.QuizBattleTheme

/**
 * The only Activity in the app. Android starts here, and everything
 * else is Compose screens switched by QuizBattleNavHost.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Lets the app draw behind the status bar and navigation bar.
        // Our screens add padding so content never sits underneath them.
        enableEdgeToEdge()

        setContent {
            QuizBattleTheme {
                QuizBattleNavHost()
            }
        }
    }
}