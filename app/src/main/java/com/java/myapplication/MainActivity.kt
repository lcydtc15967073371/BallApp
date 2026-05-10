package com.java.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.java.myapplication.ball.FloatingBallManager
import com.java.myapplication.ball.SiriBall
import com.java.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val OVERLAY_PERMISSION_REQUEST = 1001
    private var floatManager: FloatingBallManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                MainScreen(
                    onToggleFloatBall = { toggleFloatBall() },
                    onRequestOverlayPermission = { requestOverlayPermission() }
                )
            }
        }
    }

    private fun toggleFloatBall() {
        if (floatManager != null) {
            floatManager?.hide()
            floatManager = null
            Toast.makeText(this, "⚽ 球已关闭", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "需要悬浮窗权限", Toast.LENGTH_SHORT).show()
            requestOverlayPermission()
            return
        }
        
        floatManager = FloatingBallManager(this)
        floatManager?.show()
        Toast.makeText(this, "⚽ 球已启动", Toast.LENGTH_SHORT).show()
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == OVERLAY_PERMISSION_REQUEST) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "悬浮窗权限已授予", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "需要悬浮窗权限才能使用", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        floatManager?.hide()
        super.onDestroy()
    }
}

@Composable
fun MainScreen(
    onToggleFloatBall: () -> Unit = {},
    onRequestOverlayPermission: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A0A1A), Color(0xFF1A1A2E), Color(0xFF16213E)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                SiriBall(modifier = Modifier.size(120.dp))
            }
            Spacer(Modifier.height(32.dp))
            Text("球", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Siri风格动态悬浮球", color = Color(0xFF0A84FF), fontSize = 16.sp)
            Spacer(Modifier.height(48.dp))
            Button(
                onClick = onToggleFloatBall,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(0.7f).height(56.dp)
            ) { Text("启动悬浮球", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(16.dp))
            Text("点击球体 → 四四方方浮窗\n点击⚪ → 变回球体", color = Color.Gray, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}


