package com.java.myapplication.ball

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.*

/**
 * Siri风格动态球体 - 纯Canvas绘制，不依赖任何外部代码
 */
@Composable
fun SiriBall(modifier: Modifier = Modifier) {
    val mainColor = Color(0xFF0A84FF)
    val accent1 = Color(0xFFBF5AF2)
    val accent2 = Color(0xFFFF375F)
    val accent3 = Color(0xFF00D4FF)

    val infinite = rememberInfiniteTransition(label = "siri")
    val rotation by infinite.animateFloat(0f, 360f,
        infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Restart), label = "rot")
    val breathe by infinite.animateFloat(0.95f, 1.0f,
        infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "br")
    val r1s by infinite.animateFloat(1.0f, 1.2f,
        infiniteRepeatable(tween(2500, easing = LinearOutSlowInEasing), RepeatMode.Restart), label = "r1s")
    val r1a by infinite.animateFloat(0.5f, 0f,
        infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart), label = "r1a")
    val r2s by infinite.animateFloat(1.0f, 1.2f,
        infiniteRepeatable(tween(2500, easing = LinearOutSlowInEasing), RepeatMode.Restart, initialStartOffset = StartOffset(833)), label = "r2s")
    val r2a by infinite.animateFloat(0.5f, 0f,
        infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart, initialStartOffset = StartOffset(833)), label = "r2a")
    val r3s by infinite.animateFloat(1.0f, 1.2f,
        infiniteRepeatable(tween(2500, easing = LinearOutSlowInEasing), RepeatMode.Restart, initialStartOffset = StartOffset(1666)), label = "r3s")
    val r3a by infinite.animateFloat(0.5f, 0f,
        infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart, initialStartOffset = StartOffset(1666)), label = "r3a")

    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f

        // 音波
        drawCircle(Brush.radialGradient(listOf(Color.Transparent, accent3.copy(r1a * 0.25f), Color.Transparent), c, r * r1s), r * r1s)
        drawCircle(Brush.radialGradient(listOf(Color.Transparent, accent1.copy(r2a * 0.2f), Color.Transparent), c, r * r2s), r * r2s)
        drawCircle(Brush.radialGradient(listOf(Color.Transparent, mainColor.copy(r3a * 0.15f), Color.Transparent), c, r * r3s), r * r3s)

        // 光晕
        drawCircle(Brush.radialGradient(listOf(mainColor.copy(0.3f), accent1.copy(0.2f), Color.Transparent), c, r * breathe * 0.7f), r * breathe * 0.7f, blendMode = BlendMode.Screen)

        // 彩色光斑
        fun blob(angle: Float, dist: Float, color: Color, sz: Float) {
            val rad = angle * PI / 180f
            val bc = Offset(c.x + dist * cos(rad).toFloat(), c.y + dist * sin(rad).toFloat())
            drawCircle(Brush.radialGradient(listOf(color.copy(0.8f), color.copy(0.5f), color.copy(0.2f), Color.Transparent), bc, r * sz), r * sz, blendMode = BlendMode.Screen)
        }
        blob(rotation, r * 0.2f * breathe, mainColor, 0.7f)
        blob(rotation + 90f, r * 0.25f * breathe, accent1, 0.65f)
        blob(rotation + 180f, r * 0.22f * breathe, accent2, 0.6f)
        blob(rotation + 270f, r * 0.23f * breathe, accent3, 0.68f)

        // 核心
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(0.7f), mainColor.copy(0.6f), accent1.copy(0.5f), Color.Transparent), c, r * 0.65f * breathe), r * 0.65f * breathe, blendMode = BlendMode.Screen)

        // 高光
        val hc = Offset(c.x - r * 0.25f, c.y - r * 0.25f)
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(0.5f), Color.White.copy(0.25f), Color.Transparent), hc, r * 0.35f), r * 0.35f, blendMode = BlendMode.Screen)

        // 边界
        drawCircle(Brush.radialGradient(listOf(Color.Transparent, Color.White.copy(0.05f), Color.White.copy(0.15f), Color.Transparent), c, r * breathe), r * breathe)
    }
}
