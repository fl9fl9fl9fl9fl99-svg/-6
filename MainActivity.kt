package com.fl9.gallery

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.TransformableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val Neon = Color(0xFF39FF88)
private val Dark = Color(0xFF080D0A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GalleryScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen() {
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var selected by remember { mutableStateOf<Uri?>(null) }
    var message by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { chosen ->
        val merged = (photos + chosen).distinct().take(15)
        photos = merged
        message = if (chosen.size + photos.size > 15) "Лимит — 15 фото" else "Добавлено: ${merged.size} из 15"
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Neon, background = Dark, surface = Color(0xFF111A14))) {
        Scaffold(containerColor = Dark, topBar = {
            TopAppBar(
                title = { Text("FL9 GALLERY", color = Neon, letterSpacing = 2.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Dark)
            )
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                Text("ТВОИ ФОТОГРАФИИ", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Text("${photos.size} / 15", color = Neon, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { if (photos.size < 15) picker.launch("image/*") else message = "Уже добавлено 15 фото" },
                    enabled = photos.size < 15,
                    colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("＋ ДОБАВИТЬ ФОТО") }
                if (message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp)); Text(message, color = Neon, fontSize = 12.sp)
                }
                Spacer(Modifier.height(16.dp))
                if (photos.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Галерея пока пустая\nДобавь до 15 фотографий", color = Color.LightGray, lineHeight = 24.sp)
                    }
                } else {
                    LazyVerticalGrid(columns = GridCells.Fixed(3), contentPadding = PaddingValues(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(photos) { index, uri ->
                            Box {
                                AsyncImage(model = uri, contentDescription = "Фото ${index + 1}", modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(Color(0xFF17231B)).clickable { selected = uri })
                                Text("${index + 1}", color = Neon, modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    selected?.let { uri ->
        var scale by remember(uri) { mutableFloatStateOf(1f) }
        val transformState: TransformableState = rememberTransformableState { zoom, _, _ -> scale = (scale * zoom).coerceIn(1f, 5f) }
        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = Dark,
            title = { Text("Просмотр фото", color = Neon) },
            text = {
                AsyncImage(model = uri, contentDescription = "Увеличенное фото", modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp).transformable(transformState).graphicsLayer(scaleX = scale, scaleY = scale))
            },
            confirmButton = { TextButton(onClick = { scale = 1f }) { Text("Сбросить масштаб", color = Neon) } },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Закрыть", color = Color.White) } }
        )
    }
}
