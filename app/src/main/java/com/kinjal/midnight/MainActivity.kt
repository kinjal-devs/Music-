package com.kinjal.midnight

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import android.net.Uri

private val Night = Color(0xFF080811)
private val Panel = Color(0xFF151526)
private val Violet = Color(0xFF9B6CFF)
private val Blue = Color(0xFF4B8DFF)

data class Track(val title: String, val artist: String, val uri: Uri)

class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent { MidnightApp(player!!) }
    }
    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
}

@Composable
private fun MidnightApp(player: ExoPlayer) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var selected by remember { mutableIntStateOf(-1) }
    var playing by remember { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context,
            if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
    }
    fun loadTracks() {
        val list = mutableListOf<Track>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST)
        context.contentResolver.query(collection, projection, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} ASC")?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            while (c.moveToNext()) {
                val uri = ContentUris.withAppendedId(collection, c.getLong(idCol))
                list += Track(c.getString(titleCol) ?: "Unknown track", c.getString(artistCol) ?: "Unknown artist", uri)
            }
        }
        tracks = list
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) loadTracks()
    }
    LaunchedEffect(Unit) { if (hasPermission) loadTracks() }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Violet, secondary = Blue,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(26.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("MIDNIGHT", color = Violet, fontSize = 12.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                        Text("Feel the music.", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(Modifier.size(46.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.GraphicEq, null, tint = Violet)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LibraryMusic, null, tint = Violet)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("YOUR LIBRARY", fontSize = 11.sp, color = Violet, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Text("${tracks.size} songs on this device", color = Color.LightGray, fontSize = 13.sp)
                    }
                    if (!hasPermission) TextButton(onClick = {
                        permissionLauncher.launch(if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE)
                    }) { Text("Allow access") }
                    else Icon(Icons.Default.MusicNote, null, tint = Blue)
                }
                Spacer(Modifier.height(22.dp))
                Text("ALL TRACKS", color = Color.LightGray, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (!hasPermission) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Allow audio access to find music stored on your phone.", color = Color.LightGray)
                    }
                } else if (tracks.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No local songs found yet.", color = Color.LightGray)
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 14.dp)) {
                        itemsIndexed(tracks) { index, track ->
                            Row(Modifier.fillMaxWidth().clickable {
                                selected = index
                                player.setMediaItem(MediaItem.fromUri(track.uri))
                                player.prepare()
                                player.play()
                                playing = true
                            }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(46.dp).background(Brush.linearGradient(listOf(Violet.copy(alpha=.5f), Blue.copy(alpha=.35f))), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.MusicNote, null, tint = Color.White)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, color = Color.Gray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (selected == index && playing) Icon(Icons.Default.Equalizer, null, tint = Violet)
                                else Icon(Icons.Default.PlayArrow, null, tint = Color.LightGray)
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = .06f))
                        }
                    }
                }
                if (selected in tracks.indices) {
                    val track = tracks[selected]
                    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(Violet, Blue)), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Album, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(track.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                            Text(track.artist, color = Color.Gray, fontSize = 12.sp)
                        }
                        IconButton(onClick = {
                            if (player.isPlaying) { player.pause(); playing = false }
                            else { player.play(); playing = true }
                        }) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Violet) }
                        IconButton(onClick = {
                            val next = (selected + 1) % tracks.size
                            selected = next
                            player.setMediaItem(MediaItem.fromUri(tracks[next].uri)); player.prepare(); player.play(); playing = true
                        }) { Icon(Icons.Default.SkipNext, null, tint = Color.White) }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Text("MIDNIGHT  •  YOUR MUSIC, YOUR SPACE", Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp), color = Color.DarkGray, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
        }
    }
}
