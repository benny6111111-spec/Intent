package tw.edu.pu.csim.tcyang.intent

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import tw.edu.pu.csim.tcyang.intent.ui.theme.IntentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntentTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    // 取得 Compose 目前的 Context
    val context = LocalContext.current

    Column(
        modifier = modifier.verticalScroll(rememberScrollState())
    ) {
        Text(text = "這是第一個 Activity 畫面！")

        // 1. 明示 Intent：開啟 DetailActivity
        Button(onClick = {
            val intent = Intent(context, DetailActivity::class.java)
            context.startActivity(intent)
        }) {
            Text("開啟 DetailActivity")
        }

        // 2-1. 暗示 Intent：開啟瀏覽器
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val intent = Intent().apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("https://www.pu.edu.tw")
            }
            context.startActivity(intent)
        }) {
            Text("開啟 靜宜大學 首頁")
        }

        // 2-5. 切換到本 App 的設定頁
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val intent = Intent().apply {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        }) {
            Text("開啟本 App 設定頁")
        }

        // 3. 相機權限
        Spacer(modifier = Modifier.height(16.dp))
        CameraPermission()
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermission(modifier: Modifier = Modifier) {
    // 宣告權限狀態
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when {
            // 情況 A：已授權
            cameraPermissionState.status.isGranted -> {
                Text("✅ 權限已允許，可以使用相機！")
            }

            // 情況 B：使用者點過拒絕 (Rationale = true)
            // 代表需要向使用者解釋為什麼需要這個權限，再讓他們點一次
            cameraPermissionState.status.shouldShowRationale -> {
                Text("⚠️ 需要相機權限才能自拍及辨識。")
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { cameraPermissionState.launchPermissionRequest() }
                ) {
                    Text("再次請求授權")
                }
            }

            // 情況 C：第一次請求（投影片截圖沒有這段，我補的）
            else -> {
                Button(
                    onClick = { cameraPermissionState.launchPermissionRequest() }
                ) {
                    Text("請求相機權限")
                }
            }
        }
    }
}