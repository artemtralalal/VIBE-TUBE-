package com.vibetube.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.vibetube.app.data.model.*
import com.vibetube.app.media.NowPlayingType
import com.vibetube.app.ui.components.*
import com.vibetube.app.ui.theme.*
import kotlinx.coroutines.delay
import flowOf
import java.text.SimpleDateFormat
import java.util.*

private enum class Tab(val label: String, val icon: ImageVector, val selected: ImageVector) {
    Home("Главная", Icons.Outlined.Home, Icons.Filled.Home),
    Shorts("Shorts", Icons.Outlined.PlayCircle, Icons.Filled.PlayCircle),
    Music("Музыка", Icons.Outlined.MusicNote, Icons.Filled.MusicNote),
    Subs("Подписки", Icons.Outlined.Subscriptions, Icons.Filled.Subscriptions),
    Profile("Профиль", Icons.Outlined.Person, Icons.Filled.Person)
}

@Composable
@Composable
fun AppRoot(vm: AppViewModel) {
    var splash by remember { mutableStateOf(true) }
    val scale = remember { androidx.compose.animation.core.Animatable(0.7f) }
    val alpha = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(500))
        scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 220f))
        delay(1200)
        alpha.animateTo(0f, tween(350))
        splash = false
    }
    if (splash) {
        VibeBackground(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.graphicsLayer(alpha = alpha.value, scaleX = scale.value, scaleY = scale.value)) {
                    GlassBox(shape = RoundedCornerShape(32.dp), alpha = 0.14f) {
                        Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PlayCircle, null, tint = VibeBlue, modifier = Modifier.size(72.dp))
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("VibeTube", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text("Смотри. Слушай. Вибрируй.", color = VibeBlue, fontSize = 15.sp)
                }
            }
        }
    } else {
        val user by vm.currentUser.collectAsState()
        AnimatedContent(targetState = user != null, label = "auth") { logged ->
            if (logged) MainShell(vm) else AuthScreen(vm)
        }
    }
}
@Composable
fun AuthScreen(vm: AppViewModel) {
    var isReg by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf<Uri?>(null) }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { avatar = it }
    VibeBackground(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            GlassBox(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VibeTube", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Видеоплатформа нового поколения", color = TextSecondary)
                    Spacer(Modifier.height(20.dp))
                    if (isReg) {
                        GlassButtonBg(Modifier.size(84.dp).clickable { pickAvatar.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, shape = CircleShape) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (avatar != null) AsyncImage(avatar, null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                                else Icon(Icons.Default.AddAPhoto, null, tint = TextPrimary)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        GlassField(nickname, { nickname = it }, "Никнейм")
                        Spacer(Modifier.height(10.dp))
                    }
                    GlassField(username, { username = it }, "Имя пользователя")
                    Spacer(Modifier.height(10.dp))
                    GlassField(pass, { pass = it }, "Пароль")
                    if (msg.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(msg, color = VibeBlue, fontSize = 13.sp) }
                    Spacer(Modifier.height(16.dp))
                    GlassActionButton(if (isReg) "Создать аккаунт" else "Войти", highlight = true, modifier = Modifier.fillMaxWidth()) {
                        if (isReg) vm.register(username, nickname, pass, avatar) { _, m -> msg = m }
                        else vm.signIn(username, pass) { _, m -> msg = m }
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { isReg = !isReg; msg = "" }) {
                        Text(if (isReg) "Уже есть аккаунт? Войти" else "Нет аккаунта? Регистрация", color = VibeBlue)
                    }
                    Text("Локальная демо-авторизация. Для облачной версии подключите Supabase/Firebase в настройках проекта.", color = TextSecondary, fontSize = 11.sp, lineHeight = 14.sp)
                }
            }
        }
    }
}

@Composable
fun GlassField(value: String, onValue: (String) -> Unit, label: String, singleLine: Boolean = true) {
    OutlinedTextField(value, onValue, label = { Text(label) }, singleLine = singleLine, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VibePurple, unfocusedBorderColor = GlassBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = VibeBlue, unfocusedLabelColor = TextSecondary, cursorColor = VibeBlue, unfocusedContainerColor = Color.White.copy(alpha=0.03f), focusedContainerColor = Color.White.copy(alpha=0.05f)))
}

@Composable
fun GlassActionButton(text: String, highlight: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassButtonBg(modifier.height(50.dp).clickable { onClick() }, highlight = highlight) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(text, color = TextPrimary, fontWeight = FontWeight.SemiBold) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShell(vm: AppViewModel) {
    var tab by remember { mutableStateOf(Tab.Home) }
    var showUpload by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showPlayer by remember { mutableStateOf(false) }
    var searchMode by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val now by vm.player.nowPlaying.collectAsState()
    val playing by vm.player.isPlaying.collectAsState()

    LaunchedEffect(playing, now.type) {
        while (playing) { vm.player.tick(); delay(500) }
    }

    VibeBackground(Modifier.fillMaxSize()) {
        Scaffold(containerColor = Color.Transparent,
            bottomBar = { BottomGlassBar(tab, { tab = it }, now.type == NowPlayingType.MUSIC && playing) }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            Tab.Home -> HomeScreen(vm, query, searchMode, { searchMode = it }, { query = it }, { showUpload = true }, { showPlayer = true })
                            Tab.Shorts -> ShortsScreen(vm)
                            Tab.Music -> MusicScreen(vm)
                            Tab.Subs -> SubsScreen(vm) { showPlayer = true }
                            Tab.Profile -> ProfileScreen(vm, { showUpload = true }, { showSettings = true })
                        }
                    }
                    if (now.type != NowPlayingType.NONE) {
                        MiniPlayer(vm, onOpen = {
                            if (now.type == NowPlayingType.VIDEO) showPlayer = true else tab = Tab.Music
                        })
                    }
                }
            }
        }
    }

    if (showUpload) UploadDialog(vm, tab == Tab.Shorts) { showUpload = false }
    if (showSettings) SettingsDialog(vm) { showSettings = false }
    if (showPlayer && now.type == NowPlayingType.VIDEO) VideoPlayerDialog(vm) { showPlayer = false }
}

@Composable
private fun BottomGlassBar(current: Tab, onSelect: (Tab) -> Unit, musicPlaying: Boolean) {
    GlassBox(Modifier.fillMaxWidth().padding(12.dp), shape = RoundedCornerShape(28.dp), alpha = 0.12f) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
            Tab.entries.forEach { t ->
                val selected = current == t
                val isMusic = t == Tab.Music
                Column(Modifier.weight(1f).clickable { onSelect(t) }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isMusic) {
                            val glow = if (musicPlaying) VibePurple.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f)
                            Box(Modifier.size(52.dp).clip(CircleShape).background(Brush.linearGradient(listOf(glow, VibeBlue.copy(alpha = if (musicPlaying) 0.35f else 0.06f)))).border(1.dp, if (musicPlaying) VibeBlue.copy(alpha=0.6f) else GlassBorder, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(if (selected) t.selected else t.icon, null, tint = TextPrimary)
                            }
                        } else {
                            Icon(if (selected) t.selected else t.icon, null, tint = if (selected) VibeBlue else TextSecondary)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(t.label, fontSize = 10.sp, color = if (selected) TextPrimary else TextSecondary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun MiniPlayer(vm: AppViewModel, onOpen: () -> Unit) {
    val now by vm.player.nowPlaying.collectAsState()
    val playing by vm.player.isPlaying.collectAsState()
    val pos by vm.player.position.collectAsState()
    val dur by vm.player.duration.collectAsState()
    
    
    val progress = if (dur > 0) (pos.toFloat() / dur).coerceIn(0f, 1f) else 0f
    GlassBox(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clickable { onOpen() }, shape = RoundedCornerShape(20.dp), alpha = 0.14f) {
        Column {
            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                    if (now.coverUri != null) AsyncImage(now.coverUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(if (now.type == NowPlayingType.MUSIC) Icons.Default.MusicNote else Icons.Default.PlayArrow, null, tint = VibeBlue)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(now.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(now.subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1)
                }
                IconButton(onClick = { vm.player.toggle() }) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = TextPrimary) }
                IconButton(onClick = { vm.player.stopAndClear() }) { Icon(Icons.Default.Close, null, tint = TextSecondary) }
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(3.dp).padding(horizontal = 10.dp), color = VibeBlue, trackColor = Color.White.copy(alpha = 0.08f))
            Spacer(Modifier.height(8.dp))
        }
    }
}

fun fmtTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val m = total / 60; val s = total % 60
    return "%d:%02d".format(m, s)
}
fun fmtDate(ts: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))

@Composable
fun HomeScreen(vm: AppViewModel, query: String, searchMode: Boolean, setSearch: (Boolean) -> Unit, setQuery: (String) -> Unit, onUpload: () -> Unit, onOpenPlayer: () -> Unit) {
    val videos by vm.allVideos.collectAsState()
    val me by vm.userId.collectAsState()
    var cat by remember { mutableStateOf("Все") }
    val cats = listOf("Все", "Музыка", "Игры", "Технологии", "Образование", "Развлечения", "Спорт")
    val filtered = videos.filter { !it.isShort }
        .filter { cat == "Все" || it.category == cat }
        .filter { query.isBlank() || it.title.contains(query, true) || it.description.contains(query, true) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (searchMode) {
                GlassField(query, setQuery, "Поиск видео")
            } else {
                Text("VibeTube", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { setSearch(true) }) { Icon(Icons.Default.Search, null, tint = TextPrimary) }
                IconButton(onClick = { }) { Icon(Icons.Outlined.Notifications, null, tint = TextPrimary) }
                IconButton(onClick = onUpload) { Icon(Icons.Default.AddCircle, null, tint = VibeBlue) }
            }
        }
        if (searchMode) {
            Row(Modifier.padding(horizontal = 16.dp)) { TextButton(onClick = { setSearch(false); setQuery("") }) { Text("Закрыть поиск", color = VibeBlue) } }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cats) { c ->
                GlassButtonBg(Modifier.clickable { cat = c }, shape = RoundedCornerShape(14.dp), highlight = c == cat) {
                    Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) { Text(c, color = TextPrimary, fontSize = 13.sp) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text("Рекомендации", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 20.sp) }
            if (filtered.isEmpty()) item { EmptyGlass("Пока нет видео. Нажмите + чтобы загрузить первое.") }
            items(filtered, key = { it.id }) { v ->
                VideoCardItem(vm, v, me) { onOpenPlayer() }
            }
        }
    }
}

@Composable
fun EmptyGlass(text: String) {
    GlassBox(Modifier.fillMaxWidth()) { Box(Modifier.padding(20.dp)) { Text(text, color = TextSecondary) } }
}

@Composable
fun VideoCardItem(vm: AppViewModel, video: VideoEntity, me: String?, onPlay: () -> Unit) {
    val author by vm.repo.observeUser(video.ownerId).collectAsState(initial = null)
    val likes by vm.repo.observeLikeCount(video.id).collectAsState(initial = 0)
    val liked by (if (me != null) vm.repo.observeLiked(video.id, me) else flowOf(false)).collectAsState(initial = false)
    val card = VideoCard(video, author, likes, 0, liked)
    GlassBox(Modifier.fillMaxWidth().clickable { vm.playVideo(card); onPlay() }) {
        Column {
            Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).background(Color.White.copy(alpha = 0.06f))) {
                if (video.coverUri != null) AsyncImage(video.coverUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayCircle, null, tint = VibeBlue, modifier = Modifier.size(54.dp)) }
                Box(Modifier.align(Alignment.BottomEnd).padding(10.dp).clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(if (video.isShort) "SHORT" else "VIDEO", color = Color.White, fontSize = 10.sp)
                }
            }
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(author?.avatarUri, author?.nickname ?: "U", 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(video.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${author?.nickname ?: "..."} • ${video.views} просмотров • ${fmtDate(video.createdAt)}", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun Avatar(uri: String?, name: String, size: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(VibePurple.copy(alpha=0.5f), VibeBlue.copy(alpha=0.4f)))), contentAlignment = Alignment.Center) {
        if (uri != null) AsyncImage(uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ShortsScreen(vm: AppViewModel) {
    val shorts by vm.shorts.collectAsState()
    val me by vm.userId.collectAsState()
    if (shorts.isEmpty()) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { EmptyGlass("Шортсов пока нет. Создайте первый через +") } ; return }
    val pager = rememberPagerState { shorts.size }
    LaunchedEffect(pager.currentPage, shorts) {
        val v = shorts.getOrNull(pager.currentPage) ?: return@LaunchedEffect
        val author = vm.repo.getUser(v.ownerId)
        vm.player.play(com.vibetube.app.media.NowPlaying(v.id, v.title, author?.nickname ?: "VibeTube", v.coverUri, v.videoUri, NowPlayingType.VIDEO), vm.autoplay.value)
        vm.repo.incrementViews(v.id)
    }
    VerticalPager(pager, Modifier.fillMaxSize()) { page ->
        val v = shorts[page]
        val author by vm.repo.observeUser(v.ownerId).collectAsState(initial = null)
        val likes by vm.repo.observeLikeCount(v.id).collectAsState(initial = 0)
        val liked by (if (me != null) vm.repo.observeLiked(v.id, me) else flowOf(false)).collectAsState(initial = false)
        val uid = me; val sub by (if (uid != null val sub by (if (me != null && me != v.ownerId) vm.repo.observeSubscribed(me!!, v.ownerId) else flowOf(false)).collectAsState(initial = false)val sub by (if (me != null && me != v.ownerId) vm.repo.observeSubscribed(me!!, v.ownerId) else flowOf(false)).collectAsState(initial = false) uid != v.ownerId) vm.repo.observeSubscribed(uid, v.ownerId) else flowOf(false)).collectAsState(initial = false)
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (pager.currentPage == page) {
                VideoSurface(vm)
            } else {
                if (v.coverUri != null) AsyncImage(v.coverUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp).fillMaxWidth(0.75f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(author?.avatarUri, author?.nickname ?: "U", 36.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(author?.nickname ?: "", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    if (me != null && me != v.ownerId) SmallGlassBtn(if (sub) "Вы подписаны" else "Подписаться") { vm.toggleSubscribe(v.ownerId, sub) }
                }
                Spacer(Modifier.height(8.dp))
                Text(v.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(v.description, color = Color.White.copy(alpha=0.8f), fontSize = 13.sp, maxLines = 2)
            }
            Column(Modifier.align(Alignment.CenterEnd).padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                IconAction(Icons.Default.Favorite, "$likes", tint = if (liked) Color(0xFFFF6B9A) else Color.White) { vm.toggleLike(v, liked) }
                IconAction(Icons.Default.Comment, "Комм.") { /* open simplified: add comment via dialog in real impl */ }
                IconAction(Icons.Default.Share, "Share") { }
            }
        }
    }
}

@Composable
fun SmallGlassBtn(text: String, onClick: () -> Unit) {
    GlassButtonBg(Modifier.clickable { onClick() }, shape = RoundedCornerShape(12.dp), highlight = true) { Box(Modifier.padding(horizontal=10.dp, vertical=6.dp)) { Text(text, color = Color.White, fontSize=12.sp) } }
}

@Composable
fun IconAction(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        GlassBox(shape = CircleShape, alpha = 0.15f) { Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint) } }
        Text(label, color = Color.White, fontSize = 11.sp)
    }
}

@Composable
fun VideoSurface(vm: AppViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    AndroidView(factory = {
        PlayerView(it).apply {
            player = vm.player.player
            useController = false
        }
    }, modifier = Modifier.fillMaxSize(), update = { it.player = vm.player.player })
}

@Composable
fun MusicScreen(vm: AppViewModel) {
    val tracks by vm.myMusic.collectAsState()
    val playlists by vm.myPlaylists.collectAsState()
    val now by vm.player.nowPlaying.collectAsState()
    val playing by vm.player.isPlaying.collectAsState()
    val pos by vm.player.position.collectAsState()
    val dur by vm.player.duration.collectAsState()
    
    
    var newPl by remember { mutableStateOf("") }
    val pickAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { vm.addMusicFromUri(it, it.lastPathSegment?.substringAfterLast('/') ?: "Трек") }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Музыка", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary) }
        item {
            GlassBox(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(now.title.ifBlank { "Сейчас ничего не играет" }, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(now.subtitle, color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    val prog = if (dur > 0) pos.toFloat()/dur else 0f
                    LinearProgressIndicator(progress={prog}, modifier=Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)), color=VibeBlue, trackColor=Color.White.copy(alpha=0.1f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(fmtTime(pos), color=TextSecondary, fontSize=11.sp); Text(fmtTime(dur), color=TextSecondary, fontSize=11.sp) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        IconButton(onClick={ vm.setShuffle(!shuffle) }) { Icon(Icons.Default.Shuffle, null, tint = if (shuffle) VibeBlue else TextPrimary) }
                        IconButton(onClick={ vm.player.seekTo((pos-10000).coerceAtLeast(0)) }) { Icon(Icons.Default.Replay10, null, tint=TextPrimary) }
                        IconButton(onClick={ vm.player.toggle() }) { Icon(if(playing) Icons.Default.PauseCircle else Icons.Default.PlayCircle, null, tint=VibeBlue, modifier=Modifier.size(44.dp)) }
                        IconButton(onClick={ vm.player.seekTo((pos+10000).coerceAtMost(dur)) }) { Icon(Icons.Default.Forward10, null, tint=TextPrimary) }
                        IconButton(onClick={ val n = when(repeatMode){ "off"->"all"; "all"->"one"; else->"off" }; vm.setRepeat(n) }) { Icon(Icons.Default.Repeat, null, tint = if (repeatMode!="off") VibeBlue else TextPrimary) }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassActionButton("Добавить MP3", highlight=true, modifier=Modifier.weight(1f)) { pickAudio.launch(arrayOf("audio/*")) }
            }
        }
        item { Text("Плейлисты", color = TextPrimary, fontWeight = FontWeight.SemiBold) }
        item {
            GlassBox(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                GlassField(newPl, {newPl=it}, "Название плейлиста")
                Spacer(Modifier.height(8.dp))
                GlassActionButton("Создать плейлист", modifier=Modifier.fillMaxWidth()) { if(newPl.isNotBlank()){ vm.addPlaylist(newPl.trim()); newPl="" } }
            } }
        }
        items(playlists, key={it.id}) { pl ->
            GlassBox(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.QueueMusic, null, tint=VibeBlue); Spacer(Modifier.width(10.dp))
                Text(pl.name, color=TextPrimary, modifier=Modifier.weight(1f))
                IconButton(onClick={ vm.removePlaylist(pl.id) }) { Icon(Icons.Default.Delete, null, tint=TextSecondary) }
            } }
        }
        item { Text("Треки", color = TextPrimary, fontWeight = FontWeight.SemiBold) }
        if (tracks.isEmpty()) item { EmptyGlass("Добавьте MP3-файлы с устройства.") }
        items(tracks, key={it.id}) { t ->
            GlassBox(Modifier.fillMaxWidth().clickable { vm.playMusic(t) }) { Row(Modifier.padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.MusicNote, null, tint=if(now.id==t.id) VibeBlue else TextSecondary)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) { Text(t.title, color=TextPrimary, maxLines=1); Text(t.artist, color=TextSecondary, fontSize=12.sp) }
                IconButton(onClick={ vm.removeMusic(t.id) }) { Icon(Icons.Default.Delete, null, tint=TextSecondary) }
            } }
        }
        item { EqualizerCard(vm) }
    }
}

@Composable
fun EqualizerCard(vm: AppViewModel) {
    val preset by vm.eqPreset.collectAsState()
    val presets = listOf("Bass Boost","Pop","Rock","Classical","Electronic","Vocal","Custom")
    var bass by remember { mutableStateOf(0.6f) }
    var mid by remember { mutableStateOf(0.4f) }
    var high by remember { mutableStateOf(0.5f) }
    GlassBox(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
        Text("Эквалайзер", color=TextPrimary, fontWeight=FontWeight.SemiBold, fontSize=18.sp)
        Text("Настройки сохраняются. Реальное влияние зависит от поддержки аудиоустройства/Android API.", color=TextSecondary, fontSize=12.sp)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(presets) { p ->
            GlassButtonBg(Modifier.clickable { vm.setEqPreset(p); when(p){ "Bass Boost"->{bass=0.9f;mid=0.4f;high=0.4f}; "Pop"->{bass=0.6f;mid=0.6f;high=0.7f}; "Rock"->{bass=0.8f;mid=0.5f;high=0.8f}; "Classical"->{bass=0.4f;mid=0.5f;high=0.7f}; "Electronic"->{bass=0.9f;mid=0.5f;high=0.8f}; "Vocal"->{bass=0.3f;mid=0.8f;high=0.6f}; else->{} }; vm.setEqBands("$bass,$mid,$high") }, shape=RoundedCornerShape(12.dp), highlight = p==preset) {
                Box(Modifier.padding(horizontal=10.dp, vertical=6.dp)) { Text(p, color=TextPrimary, fontSize=12.sp) }
            }
        } }
        Spacer(Modifier.height(8.dp))
        EqSlider("Низкие", bass) { bass=it; vm.setEqPreset("Custom"); vm.setEqBands("$bass,$mid,$high") }
        EqSlider("Средние", mid) { mid=it; vm.setEqPreset("Custom"); vm.setEqBands("$bass,$mid,$high") }
        EqSlider("Высокие", high) { high=it; vm.setEqPreset("Custom"); vm.setEqBands("$bass,$mid,$high") }
        TextButton(onClick={ bass=0.5f; mid=0.5f; high=0.5f; vm.setEqPreset("Custom"); vm.setEqBands("0.5,0.5,0.5") }) { Text("Сброс", color=VibeBlue) }
    } }
}

@Composable fun EqSlider(label:String, v:Float, on:(Float)->Unit){ Text(label, color=TextSecondary); Slider(v, on, colors=SliderDefaults.colors(thumbColor=VibeBlue, activeTrackColor=VibePurple)) }

@Composable
fun SubsScreen(vm: AppViewModel, onOpenPlayer: () -> Unit) {
    val me by vm.userId.collectAsState()
    val followingIds by (if (me != null) vm.repo.observeFollowingIds(me!!) else flowOf(emptyList())).collectAsState(initial = emptyList())
    val all by vm.allVideos.collectAsState()
    val feed = all.filter { it.ownerId in followingIds && !it.isShort }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Подписки", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary) }
        if (feed.isEmpty()) item { EmptyGlass("Подпишитесь на авторов, и их видео появятся здесь.") }
        items(feed, key={it.id}) { v -> VideoCardItem(vm, v, me) { onOpenPlayer() } }
    }
}

@Composable
fun ProfileScreen(vm: AppViewModel, onUpload: () -> Unit, onSettings: () -> Unit) {
    val user by vm.currentUser.collectAsState()
    val myVideos by vm.myVideos.collectAsState()
    val playlists by vm.myPlaylists.collectAsState()
    val followers by (user?.let { vm.repo.observeFollowers(it.id) } ?: flowOf(0)).collectAsState(initial = 0)
    val following by (user?.let { vm.repo.observeFollowing(it.id) } ?: flowOf(0)).collectAsState(initial = 0)
    var edit by remember { mutableStateOf(false) }
    var nick by remember(user) { mutableStateOf(user?.nickname ?: "") }
    var desc by remember(user) { mutableStateOf(user?.description ?: "") }
    var avatar by remember { mutableStateOf<Uri?>(null) }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { avatar = it }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Профиль", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onUpload) { Icon(Icons.Default.AddCircle, null, tint = VibeBlue) }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, null, tint = TextPrimary) }
            }
        }
        item {
            GlassBox(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.clickable { if (edit) pickAvatar.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Avatar(avatar?.toString() ?: user?.avatarUri, user?.nickname ?: "U", 86.dp) }
                Spacer(Modifier.height(8.dp))
                if (edit) {
                    GlassField(nick, {nick=it}, "Никнейм"); Spacer(Modifier.height(8.dp))
                    GlassField(desc, {desc=it}, "Описание", singleLine=false)
                    Spacer(Modifier.height(8.dp))
                    GlassActionButton("Сохранить", highlight=true, modifier=Modifier.fillMaxWidth()) { vm.updateProfile(nick, desc, avatar); edit=false }
                } else {
                    Text(user?.nickname ?: "", color=TextPrimary, fontSize=22.sp, fontWeight=FontWeight.Bold)
                    Text("@${user?.username ?: ""}", color=VibeBlue)
                    if (!user?.description.isNullOrBlank()) Text(user?.description ?: "", color=TextSecondary)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat("Подписчики", "$followers"); Stat("Подписки", "$following"); Stat("Видео", "${myVideos.size}")
                }
                Spacer(Modifier.height(10.dp))
                if (!edit) GlassActionButton("Редактировать профиль", modifier=Modifier.fillMaxWidth()) { edit = true }
            } }
        }
        item { Text("Мои видео", color=TextPrimary, fontWeight=FontWeight.SemiBold, fontSize=18.sp) }
        if (myVideos.isEmpty()) item { EmptyGlass("Вы ещё не публиковали видео.") }
        items(myVideos, key={it.id}) { v -> VideoCardItem(vm, v, user?.id) { vm.playVideo(VideoCard(v, user)); } }
        item { Text("Плейлисты", color=TextPrimary, fontWeight=FontWeight.SemiBold, fontSize=18.sp) }
        items(playlists, key={it.id}) { p -> GlassBox(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment=Alignment.CenterVertically){ Icon(Icons.Default.QueueMusic,null,tint=VibeBlue); Spacer(Modifier.width(8.dp)); Text(p.name, color=TextPrimary) } } }
        item { GlassActionButton("Выйти из аккаунта", modifier=Modifier.fillMaxWidth()) { vm.logout() } }
    }
}

@Composable fun Stat(label:String, value:String){ Column(horizontalAlignment=Alignment.CenterHorizontally){ Text(value, color=TextPrimary, fontWeight=FontWeight.Bold, fontSize=18.sp); Text(label, color=TextSecondary, fontSize=12.sp) } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadDialog(vm: AppViewModel, defaultShort: Boolean, onDismiss: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Общее") }
    var isShort by remember { mutableStateOf(defaultShort) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    var msg by remember { mutableStateOf("") }
    val cats = listOf("Общее","Музыка","Игры","Технологии","Образование","Развлечения","Спорт")
    val pickVideo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { videoUri = it }
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { coverUri = it }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val capture = rememberLauncherForActivityResult(ActivityResultContracts.CaptureVideo()) { ok ->
        if (ok) videoUri = cameraUri else msg = "Запись отменена"
    }

    AlertDialog(onDismissRequest = onDismiss, containerColor = Color(0xFF17102A), confirmButton = {}, title = { Text("Создать публикацию", color=TextPrimary) }, text = {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { GlassActionButton("Загрузить видео из галереи", modifier=Modifier.fillMaxWidth()) { pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) } }
            item { GlassActionButton("Снять видео на камеру", modifier=Modifier.fillMaxWidth()) {
                val f = java.io.File(ctx.cacheDir, "capture_${System.currentTimeMillis()}.mp4")
                val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", f)
                cameraUri = uri
                capture.launch(uri)
            } }
            item { GlassActionButton("Выбрать обложку", modifier=Modifier.fillMaxWidth()) { pickCover.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } }
            item { GlassField(title, {title=it}, "Название") }
            item { GlassField(desc, {desc=it}, "Описание", singleLine=false) }
            item { Text("Категория", color=TextSecondary) }
            item { LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(cats){ c -> GlassButtonBg(Modifier.clickable{category=c}, shape=RoundedCornerShape(10.dp), highlight = c==category){ Box(Modifier.padding(horizontal=10.dp, vertical=6.dp)){ Text(c,color=TextPrimary, fontSize=12.sp) } } } } }
            item { Row(verticalAlignment=Alignment.CenterVertically){ Checkbox(isShort, {isShort=it}); Text("Shorts", color=TextPrimary) } }
            item { Text(if (videoUri!=null) "Видео выбрано" else "Видео не выбрано", color=if(videoUri!=null) VibeBlue else TextSecondary) }
            if (msg.isNotBlank()) item { Text(msg, color=VibeBlue) }
            item { GlassActionButton("Опубликовать", highlight=true, modifier=Modifier.fillMaxWidth()) {
                val v = videoUri
                if (title.isBlank() || v == null) { msg = "Нужно название и видео"; return@GlassActionButton }
                vm.publishVideo(title.trim(), desc.trim(), category, isShort, v, coverUri)
                msg = "Опубликовано"; onDismiss()
            } }
            item { TextButton(onClick=onDismiss){ Text("Закрыть", color=TextSecondary) } }
        }
    })
}
fun SettingsDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    val dark by vm.darkTheme.collectAsState()
    val autoplay by vm.autoplay.collectAsState()
    val notifs by vm.notifications.collectAsState()
    val quality by vm.quality.collectAsState()
    AlertDialog(onDismissRequest=onDismiss, containerColor=Color(0xFF17102A), confirmButton={}, title={Text("Настройки", color=TextPrimary)}, text={
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SettingSwitch("Тёмная тема", dark) { vm.setDark(it) } }
            item { SettingSwitch("Автовоспроизведение", autoplay) { vm.setAutoplay(it) } }
            item { SettingSwitch("Уведомления", notifs) { vm.setNotifications(it) } }
            item { Text("Качество видео: $quality", color=TextPrimary) }
            item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){ listOf("Auto","720p","1080p").forEach { q -> GlassButtonBg(Modifier.clickable{vm.setQuality(q)}, shape=RoundedCornerShape(10.dp), highlight=q==quality){ Box(Modifier.padding(8.dp)){ Text(q, color=TextPrimary) } } } } }
            item { Text("Кэш: управляется системой Android. Для очистки используйте настройки приложения.", color=TextSecondary, fontSize=12.sp) }
            item { Text("VibeTube v1.0.0 • Локальная версия с архитектурой для облачной синхронизации.", color=TextSecondary, fontSize=12.sp) }
            item { TextButton(onClick=onDismiss){ Text("Закрыть", color=VibeBlue) } }
        }
    })
}

@Composable fun SettingSwitch(label:String, value:Boolean, on:(Boolean)->Unit){ Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically){ Text(label, color=TextPrimary, modifier=Modifier.weight(1f)); Switch(value, on, colors=SwitchDefaults.colors(checkedThumbColor=VibeBlue, checkedTrackColor=VibePurple)) } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    val now by vm.player.nowPlaying.collectAsState()
    val playing by vm.player.isPlaying.collectAsState()
    val pos by vm.player.position.collectAsState()
    val dur by vm.player.duration.collectAsState()
    val me by vm.userId.collectAsState()
    val video by vm.repo.observeVideo(now.id).collectAsState(initial = null)
    val vid = video
    val uid = me
    val author by (vid?.let { vm.repo.observeUser(it.ownerId) } ?: flowOf<com.vibetube.app.data.model.UserEntity?>(null)).collectAsState(initial = null)
    val likes by (vid?.let { vm.repo.observeLikeCount(it.id) } ?: flowOf(0)).collectAsState(initial = 0)
    val liked by (if (vid != null && uid != null) vm.repo.observeLiked(vid.id, uid) else flowOf(false)).collectAsState(initial = false)
    val sub by (if (vid != null && uid != null && uid != vid.ownerId) vm.repo.observeSubscribed(uid, vid.ownerId) else flowOf(false)).collectAsState(initial = false)
    val comments by (vid?.let { vm.repo.observeComments(it.id) } ?: flowOf<List<com.vibetube.app.data.model.CommentEntity>>(emptyList())).collectAsState(initial = emptyList())
    var comment by remember { mutableStateOf("") }

    AlertDialog(onDismissRequest=onDismiss, containerColor=Color(0xFF120A22), confirmButton={}, modifier=Modifier.fillMaxSize(), title={}, text={
        LazyColumn(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(18.dp)).background(Color.Black)) {
                    VideoSurface(vm)
                }
            }
            item { Text(now.title, color=TextPrimary, fontSize=20.sp, fontWeight=FontWeight.Bold) }
            item { Text("${author?.nickname ?: ""} • ${video?.views ?: 0} просмотров • ${video?.let { fmtDate(it.createdAt) } ?: ""}", color=TextSecondary, fontSize=12.sp) }
            item {
                val prog = if (dur>0) pos.toFloat()/dur else 0f
                Slider(value=prog, onValueChange={ vm.player.seekTo((it*dur).toLong()) }, colors=SliderDefaults.colors(thumbColor=VibeBlue, activeTrackColor=VibePurple))
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){ Text(fmtTime(pos), color=TextSecondary); Text(fmtTime(dur), color=TextSecondary) }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassActionButton(if (playing) "Пауза" else "Играть", modifier=Modifier.weight(1f), highlight=true) { vm.player.toggle() }
                    if (video != null && me != null) GlassActionButton(if (liked) "Лайк $likes" else "Лайк $likes", modifier=Modifier.weight(1f)) { vm.toggleLike(video!!, liked) }
                }
            }
            item {
                if (video != null && me != null && me != video!!.ownerId) {
                    GlassActionButton(if (sub) "Вы подписаны" else "Подписаться", modifier=Modifier.fillMaxWidth()) { vm.toggleSubscribe(video!!.ownerId, sub) }
                }
            }
            item { Text(video?.description ?: "", color=TextSecondary) }
            item { Text("Комментарии", color=TextPrimary, fontWeight=FontWeight.SemiBold, fontSize=18.sp) }
            item {
                GlassField(comment, {comment=it}, "Написать комментарий")
                Spacer(Modifier.height(8.dp))
                GlassActionButton("Отправить", highlight=true, modifier=Modifier.fillMaxWidth()) {
                    val vid = video?.id ?: return@GlassActionButton
                    if (comment.isNotBlank()) { vm.addComment(vid, comment); comment="" }
                }
            }
            items(comments, key={it.id}) { c ->
                val ca by vm.repo.observeUser(c.authorId).collectAsState(initial = null)
                GlassBox(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Avatar(ca?.avatarUri, ca?.nickname ?: "U", 30.dp); Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) { Text(ca?.nickname ?: "", color=TextPrimary, fontWeight=FontWeight.SemiBold, fontSize=13.sp); Text(fmtDate(c.createdAt), color=TextSecondary, fontSize=11.sp) }
                        if (c.authorId == me) IconButton(onClick={ vm.deleteComment(c.id) }) { Icon(Icons.Default.Delete, null, tint=TextSecondary) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(c.text, color=TextPrimary)
                } }
            }
            item { TextButton(onClick=onDismiss){ Text("Закрыть плеер", color=VibeBlue) } }
        }
    })
}
