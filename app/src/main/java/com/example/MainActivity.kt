package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FestivitiesScreen()
                }
            }
        }
    }
}

enum class AnimationState {
    IDLE, SNOWFLAKES, BALLOONS
}

data class Particle(
    val id: Int,
    val startX: Float,
    val spawnTime: Float,
    val speed: Float,
    val size: Dp,
    val wobbleOffset: Float,
    val emoji: String
)

fun generateParticles(count: Int, isSnow: Boolean): List<Particle> {
    return (0..count).map {
        Particle(
            id = it,
            startX = Random.nextFloat(),
            spawnTime = Random.nextFloat() * 3.5f,
            speed = if (isSnow) 0.3f + Random.nextFloat() * 0.2f else 0.4f + Random.nextFloat() * 0.3f,
            size = (24 + Random.nextInt(24)).dp,
            wobbleOffset = Random.nextFloat() * 10f,
            // Vary between standard and slightly lighter balloons to give variation, though standard balloon emoji is red.
            // Using different snow emojis will look nice.
            emoji = if (isSnow) listOf("❄", "❅", "❆").random() else listOf("🎈").random()
        )
    }
}

@Composable
fun FestivitiesScreen() {
    var animationType by remember { mutableStateOf(AnimationState.IDLE) }
    var activeParticles by remember { mutableStateOf<List<Particle>>(emptyList()) }
    var time by remember { mutableFloatStateOf(0f) }
    var trigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(trigger) {
        if (animationType != AnimationState.IDLE) {
            val startTime = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val t = (now - startTime) / 1_000_000_000f
                time = t
                if (t > 5f) {
                    break
                }
            }
            animationType = AnimationState.IDLE
            activeParticles = emptyList()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E2124))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        if (animationType != AnimationState.IDLE) {
            activeParticles.forEach { p ->
                val aliveTime = time - p.spawnTime
                if (aliveTime > 0) {
                    val yFraction = p.speed * aliveTime
                    val currentY = if (animationType == AnimationState.SNOWFLAKES) {
                        -0.1f + yFraction
                    } else {
                        1.1f - yFraction
                    }

                    val wobbleAmount = if (animationType == AnimationState.SNOWFLAKES) 0.05f else 0.03f
                    val currentX = p.startX + sin(aliveTime * 2f + p.wobbleOffset) * wobbleAmount

                    if (currentY in -0.2f..1.2f) {
                        Text(
                            text = p.emoji,
                            fontSize = with(LocalDensity.current) { p.size.toSp() },
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (currentX * widthPx).toInt(),
                                        y = (currentY * heightPx).toInt()
                                    )
                                }
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "FESTIVITIES",
                color = Color.White,
                fontSize = 32.sp,
                letterSpacing = 8.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.padding(bottom = 64.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FestiveButton(
                    text = "Snowflakes",
                    icon = "❄️",
                    onClick = {
                        animationType = AnimationState.SNOWFLAKES
                        activeParticles = generateParticles(120, true)
                        trigger++
                    }
                )

                FestiveButton(
                    text = "Balloons",
                    icon = "🎈",
                    onClick = {
                        animationType = AnimationState.BALLOONS
                        activeParticles = generateParticles(40, false) // fewer balloons look nicer
                        trigger++
                    }
                )
            }
        }
    }
}

@Composable
fun FestiveButton(text: String, icon: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .height(56.dp)
            .width(160.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color.White,
            containerColor = Color.White.copy(alpha = 0.05f)
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 20.sp, modifier = Modifier.padding(end = 8.dp))
            Text(
                text = text,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )
        }
    }
}
