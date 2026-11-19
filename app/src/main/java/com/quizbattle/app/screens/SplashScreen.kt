package com.quizbattle.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme
import com.quizbattle.app.ui.theme.WarmIvory

/**
 * First screen of the app (blueprint slide 1).
 * Shows the logo, name, tagline and a loading bar that fills in 2 seconds,
 * then calls onSplashFinished() so the app can go to Home.
 */
@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    // Animatable holds a number that can change smoothly over time (0f = empty, 1f = full).
    val progress = remember { Animatable(0f) }

    // Always use the newest callback, even if this screen is redrawn during the animation.
    val currentOnSplashFinished by rememberUpdatedState(onSplashFinished)

    // LaunchedEffect runs this block once when the screen appears.
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
        )
        currentOnSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepTeal)
    ) {
        // Logo, name and tagline in the middle of the screen
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            QuizBattleLogo()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = WarmIvory)) { append("Quiz") }
                    withStyle(SpanStyle(color = Coral)) { append("Battle") }
                },
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Create. Play. Compete.",
                fontSize = 14.sp,
                color = Mint
            )
        }

        // Loading bar and label at the bottom of the screen
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 48.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LoadingBar(progress = progress.value)

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Loading...",
                fontSize = 12.sp,
                color = Mint
            )
        }
    }
}

/**
 * The logo: a Mint rounded square with a "?" and a Coral badge with a lightning bolt.
 * Drawn with code only, so no image files are needed.
 */
@Composable
private fun QuizBattleLogo() {
    Box(modifier = Modifier.size(104.dp)) {
        // Mint square with the question mark
        Box(
            modifier = Modifier
                .size(88.dp)
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(22.dp))
                .background(Mint),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = DeepTeal
            )
        }

        // Coral circle badge with a Mint ring, at the bottom-right corner
        Box(
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.BottomEnd)
                .border(3.dp, Mint, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .background(Coral),
            contentAlignment = Alignment.Center
        ) {
            LightningBolt()
        }
    }
}

/** A small lightning bolt drawn as a shape (a Path made of connected points). */
@Composable
private fun LightningBolt() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val bolt = Path().apply {
            moveTo(w * 0.60f, 0f)
            lineTo(w * 0.15f, h * 0.55f)
            lineTo(w * 0.45f, h * 0.55f)
            lineTo(w * 0.35f, h)
            lineTo(w * 0.85f, h * 0.40f)
            lineTo(w * 0.55f, h * 0.40f)
            close()
        }
        drawPath(path = bolt, color = CharcoalGreen)
    }
}

/**
 * A simple loading bar. progress goes from 0f (empty) to 1f (full).
 */
@Composable
private fun LoadingBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(Mint.copy(alpha = 0.25f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .background(Coral)
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SplashScreenPreview() {
    QuizBattleTheme {
        SplashScreen(onSplashFinished = { })
    }
}