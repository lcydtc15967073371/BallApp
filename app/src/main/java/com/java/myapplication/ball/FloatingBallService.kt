package com.java.myapplication.ball

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/**
 * 悬浮球管理器 - 照抄Operit源码的核心逻辑
 * 单ComposeView + Handler延迟切换物理尺寸
 * 拖动在Compose层用pointerInput实现（照抄Operit SiriBall.kt）
 */
class FloatingBallManager(private val activity: ComponentActivity) {

    private val wm = activity.getSystemService(Activity.WINDOW_SERVICE) as WindowManager
    private var composeView: ComposeView? = null
    private var isShowing = false
    private var isBall = true
    private val mainHandler = Handler(Looper.getMainLooper())

    companion object {
        const val BALL_DP = 56
        const val WIN_W_DP = 360
        const val WIN_H_DP = 600
    }

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (isShowing) return
        isShowing = true

        composeView = ComposeView(activity).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(activity)
            setViewTreeSavedStateRegistryOwner(activity)
            setContent { FloatingContent() }
        }

        val params = createLayoutParams()
        wm.addView(composeView, params)
    }

    fun hide() {
        if (!isShowing) return
        isShowing = false
        composeView?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        composeView = null
    }

    private fun createLayoutParams(): WindowManager.LayoutParams {
        val density = activity.resources.displayMetrics.density
        val ballSizePx = (BALL_DP * 1.6f * density).toInt()

        val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

        return WindowManager.LayoutParams(
            ballSizePx, ballSizePx, flag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 200
        }
    }

    // 在Compose层处理拖动（照抄Operit的detectDragGestures方案）
    private fun Modifier.dragSupport(): Modifier = this.then(
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { },
                onDragEnd = { },
                onDragCancel = { },
                onDrag = { change, dragAmount ->
                    change.consume()
                    val view = composeView ?: return@detectDragGestures
                    val p = view.layoutParams as WindowManager.LayoutParams
                    val density = activity.resources.displayMetrics.density
                    val screenW = activity.resources.displayMetrics.widthPixels
                    val screenH = activity.resources.displayMetrics.heightPixels
                    
                    p.x += dragAmount.x.toInt()
                    p.y += dragAmount.y.toInt()
                    
                    // 边界限制（照抄Operit onMove）
                    if (isBall) {
                        val ballSize = (BALL_DP * 1.6f * density).toInt()
                        val minVisible = ballSize / 2
                        p.x = p.x.coerceIn(-ballSize + minVisible, screenW - minVisible)
                        p.y = p.y.coerceIn(0, screenH - minVisible)
                    } else {
                        val winW = (WIN_W_DP * density).toInt()
                        val winH = (WIN_H_DP * density).toInt()
                        val minVisibleW = (winW * 2 / 3)
                        val minVisibleH = (winH * 2 / 3)
                        p.x = p.x.coerceIn(-(winW - minVisibleW), screenW - minVisibleW / 2)
                        p.y = p.y.coerceIn(0, screenH - minVisibleH)
                    }
                    
                    wm.updateViewLayout(view, p)
                }
            )
        }
    )

    @Composable
    fun FloatingContent() {
        var showBall by remember { mutableStateOf(true) }

        if (showBall) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.Transparent)
                    .dragSupport()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                showBall = false
                                switchToWindow()
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                SiriBall(modifier = Modifier.size(48.dp * 3f))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .dragSupport()
                    .background(Color(0xFF1A1A2E), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(Color(0xFF0F0F23), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp).clip(CircleShape).background(Color(0xFF0A84FF))
                            .clickable {
                                showBall = true
                                switchToBall()
                            },
                        contentAlignment = Alignment.Center
                    ) { Text("⚪", fontSize = 12.sp) }
                    Spacer(Modifier.width(8.dp))
                    Text("球", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(28.dp).clip(CircleShape).background(Color(0xFFFF375F))
                            .clickable { hide() },
                        contentAlignment = Alignment.Center
                    ) { Text("✕", color = Color.White, fontSize = 12.sp) }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A1A2E), RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                            SiriBall(modifier = Modifier.size(48.dp * 3f))
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("⚽ 球", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("点击⚪最小化为球\n点击球展开为窗口", color = Color(0xFF8888AA), fontSize = 14.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(32.dp))
                        Box(
                            Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF0A84FF))
                                .clickable {
                                    showBall = true
                                    switchToBall()
                                },
                            contentAlignment = Alignment.Center
                        ) { Text("⚪", fontSize = 24.sp) }
                        Spacer(Modifier.height(8.dp))
                        Text("点击最小化为球", color = Color(0xFF666688), fontSize = 12.sp)
                    }
                }
            }
        }
    }

    private fun switchToWindow() {
        isBall = false
        val view = composeView ?: return
        val p = view.layoutParams as WindowManager.LayoutParams
        val density = activity.resources.displayMetrics.density
        val screenW = activity.resources.displayMetrics.widthPixels
        val screenH = activity.resources.displayMetrics.heightPixels

        val startW = p.width
        val startH = p.height
        val startX = p.x
        val startY = p.y
        val targetW = (WIN_W_DP * density).toInt()
        val targetH = (WIN_H_DP * density).toInt()

        // 居中展开
        val cx = startX + startW / 2
        val cy = startY + startH / 2
        val tx = cx - targetW / 2
        val ty = cy - targetH / 2
        val finalX = tx.coerceIn(0, (screenW - targetW).coerceAtLeast(0))
        val finalY = ty.coerceIn(0, (screenH - targetH).coerceAtLeast(0))

        // 延迟100ms改变物理尺寸（等球淡出动画完成）
        mainHandler.postDelayed({
            p.width = targetW
            p.height = targetH
            p.x = finalX
            p.y = finalY
            p.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            wm.updateViewLayout(view, p)
        }, 100)
    }

    private fun switchToBall() {
        isBall = true
        val view = composeView ?: return
        val p = view.layoutParams as WindowManager.LayoutParams
        val density = activity.resources.displayMetrics.density
        val screenW = activity.resources.displayMetrics.widthPixels
        val screenH = activity.resources.displayMetrics.heightPixels

        val startW = p.width
        val startH = p.height
        val startX = p.x
        val startY = p.y
        val targetW = (BALL_DP * 1.6f * density).toInt()
        val targetH = (BALL_DP * 1.6f * density).toInt()

        // 居中收缩
        val cx = startX + startW / 2
        val cy = startY + startH / 2
        val tx = cx - targetW / 2
        val ty = cy - targetH / 2
        val finalX = tx.coerceIn(0, (screenW - targetW).coerceAtLeast(0))
        val finalY = ty.coerceIn(0, (screenH - targetH).coerceAtLeast(0))

        // 延迟150ms改变物理尺寸（等窗口缩小动画完成）
        mainHandler.postDelayed({
            p.width = targetW
            p.height = targetH
            p.x = finalX
            p.y = finalY
            p.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            wm.updateViewLayout(view, p)
        }, 150)
    }
}