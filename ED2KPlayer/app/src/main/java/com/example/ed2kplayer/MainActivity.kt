package com.example.ed2kplayer

import android.net.Uri
import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

data class Ed2kFile(val name: String, val sizeBytes: Long, val hash: String)

fun parseEd2k(input: String): Ed2kFile? {
    val match = Regex(
        """(?i)ed2k://\|file\|([^|]+)\|(\d+)\|([0-9a-f]{32})\|/?"""
    ).find(input.trim()) ?: return null
    val name = runCatching {
        URLDecoder.decode(match.groupValues[1].replace("+", "%2B"), StandardCharsets.UTF_8.name())
    }.getOrDefault(match.groupValues[1])
    val size = match.groupValues[2].toLongOrNull() ?: return null
    return Ed2kFile(name, size, match.groupValues[3].uppercase())
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Ed2kPlayerScreen() }
    }
}

@Composable
fun Ed2kPlayerScreen() {
    val context = LocalContext.current
    var link by remember { mutableStateOf("") }
    var parsed by remember { mutableStateOf<Ed2kFile?>(null) }
    var message by remember { mutableStateOf("粘贴 ED2K 链接，或选择手机中的视频文件。") }
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    val player = remember {
        ExoPlayer.Builder(context).build()
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            videoUri = uri
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.playWhenReady = true
            message = "本地视频已载入。"
        }
    }

    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            primary = Color(0xFF7C9CFF),
            background = Color(0xFF10131A),
            surface = Color(0xFF1B202B)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF10131A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("ED2K Player", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text("Android 15 · 本地播放与链接解析", color = Color(0xFFABB5C8))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B202B)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ED2K 链接", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = link,
                            onValueChange = { link = it; parsed = null },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            placeholder = { Text("ed2k://|file|文件名|文件大小|MD4哈希|/") }
                        )
                        Button(
                            onClick = {
                                parsed = parseEd2k(link)
                                message = if (parsed != null) {
                                    "链接格式解析成功。当前版本尚未连接 eD2K 网络或下载源。"
                                } else {
                                    "无法识别该 ED2K 链接，请检查格式。"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("解析链接") }

                        parsed?.let { file ->
                            Text("文件：${file.name}", color = Color.White)
                            Text("大小：${formatBytes(file.sizeBytes)}", color = Color(0xFFABB5C8))
                            Text("MD4：${file.hash}", color = Color(0xFFABB5C8))
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B202B)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("视频播放", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        AndroidView(
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    this.player = player
                                    useController = true
                                    layoutParams = FrameLayout.LayoutParams(
                                        FrameLayout.LayoutParams.MATCH_PARENT,
                                        FrameLayout.LayoutParams.MATCH_PARENT
                                    )
                                }
                            },
                            update = { it.player = player }
                        )
                        Button(
                            onClick = { picker.launch(arrayOf("video/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("选择本地视频") }
                        Text(
                            if (videoUri == null) "尚未选择视频文件" else "正在播放所选本地文件",
                            color = Color(0xFFABB5C8)
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF202A3A)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("状态", color = Color.White, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(message, color = Color(0xFFD2DAE8))
                    }
                }
                Text(
                    "说明：此构建为基础版，支持 ED2K 链接字段解析和本地视频播放；尚未实现 eD2K/eMule 源发现、分块下载、校验及边下边播。",
                    color = Color(0xFF8994A8),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var index = -1
    do {
        value /= 1024.0
        index++
    } while (value >= 1024 && index < units.lastIndex)
    return String.format(java.util.Locale.US, "%.2f %s", value, units[index])
}
