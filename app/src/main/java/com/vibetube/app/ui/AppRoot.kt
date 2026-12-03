package com.vibetube.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import kotlinx.coroutines.flow.flowOf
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
fun AppRoot(vm: AppViewModel) {
    var intro by remember { mutableStateOf(true) }
    val themeMode by vm.themeMode.collectAsState()
    val bgCustom by vm.bgColor.collectAsState()
    val accent by vm.accentColor.collectAsState()
    val auroraOn by vm.aurora.collectAsState()
    val mode = themeModeFromString(themeMode)
    val palette = paletteFor(mode, Calendar.getInstance().get(Calendar.HOUR_OF_DAY), auroraOn, runCatching { Color(android.graphics.Color.parseColor(bgCustom)) }.getOrNull(), runCatching { Color(android.graphics.Color.parseColor(accent)) }.getOrElse { VibePurple })

    LaunchedEffect(Unit) { vm.importSeedVideo() }

    if (intro) {
        VibeIntro { intro = false }
    } else {
        val user by vm.currentUser.collectAsState()
        AnimatedContent(targetState = user != null, label = "auth") { logged ->
            if (logged) MainShell(vm, palette) else AuthScreen(vm, palette)
        }
    }
}
@Composable
fun AuthScreen(vm: AppViewModel, palette: VibePalette = VibePalette(VibeBg, VibeBg2, VibePurple.copy(alpha=0.18f), VibeBlue.copy(alpha=0.12f), false, false, true)) {
    var isReg by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf<Uri?>(null) }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { avatar = it }
    VibeBackground(Modifier.fillMaxSize(), palette) {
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
fun MainShell(
    vm: AppViewModel,
    palette: VibePalette = VibePalette(VibeBg, VibeBg2, VibePurple.copy(alpha=0.18f), VibeBlue.copy(alpha=0.12f), false, false, true)
) {
    var tab by remember { mutableStateOf(Tab.Home) }
    var showUpload by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showPlayer by remember { mutableStateOf(false) }
    var showWinter by remember { mutableStateOf(false) }
    var vibeMusic by remember { mutableStateOf(false) }
    var searchMode by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val now by vm.player.nowPlaying.collectAsState()
    val playing by vm.player.isPlaying.collectAsState()
    val labels by vm.showLabels.collectAsState()
    val navPos by vm.navPosition.collectAsState()

    LaunchedEffect(playing, now.type) {
        while (playing) { vm.player.tick(); delay(500) }
    }

    if (vibeMusic) {
        VibeMusicScreen(vm, palette) { vibeMusic = false }
        return
    }

    VibeBackground(Modifier.fillMaxSize(), palette) {
        Scaffold(containerColor = Color.Transparent,
            bottomBar = { BottomGlassBar(tab, { tab = it }, now.type == NowPlayingType.MUSIC && playing, labels, navPos, vm) }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            Tab.Home -> HomeScreen(vm, query, searchMode, { searchMode = it }, { query = it }, { showUpload = true }, { showPlayer = true }, { vibeMusic = true })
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
    if (showSettings) SettingsDialog(vm, onWinter = { showWinter = true }) { showSettings = false }
    if (showWinter) WinterApplyDialog(vm) { showWinter = false }
    if (showPlayer && now.type == NowPlayingType.VIDEO) VideoPlayerDialog(vm, onDismiss = { showPlayer = false }, winter = palette.snow)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BottomGlassBar(
    current: Tab,
    onSelect: (Tab) -> Unit,
    musicPlaying: Boolean,
    labels: Boolean,
    navPos: String,
    vm: AppViewModel
) {
    var dragging by remember { mutableStateOf(false) }
    var dx by remember { mutableFloatStateOf(0f) }
    var dy by remember { mutableFloatStateOf(0f) }
    var pressed by remember { mutableStateOf<Tab?>(null) }
    val labelProgress = remember { Animatable(0f) }
    LaunchedEffect(labels) { labelProgress.animateTo(if (labels) 1f else 0f, tween(250)) }

    val align = when (navPos) {
        "left" -> Alignment.CenterStart
        "right" -> Alignment.CenterEnd
        "top" -> Alignment.TopCenter
        else -> Alignment.BottomCenter
    }
    val topPad = if (navPos == "top") 8.dp else 0.dp

    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 8.dp).windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))) {
        GlassBox(
            Modifier
                .width(if (dragging) 360.dp else 330.dp)
                .offset(x = dx.dp, y = if (navPos == "top") (-dy).dp else (-dy).dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = {
                            dragging = false
                            val newPos = when {
                                dx < -60f -> "left"
                                dx > 60f -> "right"
                                dy > 60f -> "top"
                                else -> "center"
                            }
                            vm.setNavPosition(newPos)
                            dx = 0f; dy = 0f
                        }
                    ) { change, drag ->
                        change.consume()
                        dx = (dx + drag.x).coerceIn(-140f, 140f)
                        dy = (dy + drag.y).coerceIn(0f, 140f)
                    }
                }
                .border(if (dragging) 1.dp else 0.dp, VibeBlue.copy(alpha = 0.9f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp), alpha = if (dragging) 0.22f else 0.12f
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp).padding(top = topPad), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                Tab.entries.forEach { t ->
                    val selected = current == t
                    val isMusic = t == Tab.Music
                    val showText = pressed == t || labelProgress.value > 0.5f
                    Column(
                        Modifier
                            .weight(1f)
                            .clickable { onSelect(t) }
                            .pointerInput(t) {
                                detectTapGestures(
                                    onPress = { pressed = t; tryAwaitRelease(); pressed = null },
                                    onTap = { onSelect(t) }
                                )
                            }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
                        androidx.compose.animation.AnimatedVisibility(visible = showText, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                            Text(t.label, fontSize = 10.sp, color = if (selected) TextPrimary else TextSecondary, maxLines = 1)
                        }
                    }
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
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val maxX = with(density) { 240.dp.toPx() }
    val maxY = with(density) { 320.dp.toPx() }
    GlassBox(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .offset(x = (dragX / density.density).dp, y = (-dragY / density.density).dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        dragX = if (dragX > 0f) maxX else -maxX
                        dragY = if (dragY > 0f) maxY else 0f
                    }
                ) { change, d ->
                    change.consume()
                    dragX = (dragX + d.x).coerceIn(-maxX, maxX)
                    dragY = (dragY + d.y).coerceIn(0f, maxY)
                }
            }
            .clickable { onOpen() },
        shape = RoundedCornerShape(20.dp), alpha = 0.14f
    ) {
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
fun HomeScreen(vm: AppViewModel, query: String, searchMode: Boolean, setSearch: (Boolean) -> Unit, setQuery: (String) -> Unit, onUpload: () -> Unit, onOpenPlayer: () -> Unit, onVibeMusic: () -> Unit = {}) {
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
                IconButton(onClick = onVibeMusic) { Icon(Icons.Default.GraphicEq, null, tint = VibeBlue) }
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
    val uid = me
    val liked by (if (uid != null) vm.repo.observeLiked(video.id, uid) else flowOf(false)).collectAsState(initial = false)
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
        val uid2 = me; val liked by (if (uid2 != null) vm.repo.observeLiked(v.id, uid2) else flowOf(false)).collectAsState(initial = false)
        val uid = me; val sub by (if (uid != null && uid != v.ownerId) vm.repo.observeSubscribed(uid, v.ownerId) else flowOf(false)).collectAsState(initial = false)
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
                    if (uid != null && uid != v.ownerId) SmallGlassBtn(if (sub) "Вы подписаны" else "Подписаться") { vm.toggleSubscribe(v.ownerId, sub) }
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
    
    
    val shuffle by vm.shuffle.collectAsState()
    val repeatMode by vm.repeat.collectAsState()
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
    val followingIds by (if (me != null) vm.repo.observeFollowingIds(me!!) else flowOf<List<String>>(emptyList())).collectAsState(initial = emptyList<String>())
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
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SettingsDialog(vm: AppViewModel, onWinter: () -> Unit, onDismiss: () -> Unit) {
    val dark by vm.darkTheme.collectAsState()
    val autoplay by vm.autoplay.collectAsState()
    val notifs by vm.notifications.collectAsState()
    val quality by vm.quality.collectAsState()
    val theme by vm.themeMode.collectAsState()
    val bgCol by vm.bgColor.collectAsState()
    val accCol by vm.accentColor.collectAsState()
    val aurora by vm.aurora.collectAsState()
    val labels by vm.showLabels.collectAsState()
    val pStyle by vm.playerStyle.collectAsState()
    val bgPlay by vm.bgPlay.collectAsState()
    val modes = listOf("system" to "По времени", "day" to "День", "morning" to "Утро", "evening" to "Вечер", "night" to "Ночь", "winter" to "Зима")
    val themes = listOf("#080412", "#0B1A2E", "#1A1030", "#101810", "#1C0E1E")
    val accents = listOf("#7B61FF", "#4FD1FF", "#FF6B9A", "#FFD166", "#6FFFD4")
    AlertDialog(onDismissRequest=onDismiss, containerColor=Color(0xFF17102A), confirmButton={}, title={Text("Настройки", color=TextPrimary)}, text={
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                GlassBox(Modifier.fillMaxWidth(), alpha = 0.16f, shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("НОВОЕ ОБНОВЛЕНИЕ", color = Color(0xFF7FE7FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Зимняя тема", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Голубой фон, снежинки, северное сияние и снег на плеере.", color = TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        GlassActionButton("Открыть зимнюю тему", highlight = true, modifier = Modifier.fillMaxWidth()) { onWinter() }
                    }
                }
            }
            item { Text("Тема и цвета", color = TextPrimary, fontWeight = FontWeight.SemiBold) }
            item { LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(modes) { (id, name) -> GlassButtonBg(Modifier.clickable { vm.setThemeMode(id) }, shape = RoundedCornerShape(10.dp), highlight = theme == id) { Box(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) { Text(name, color = TextPrimary, fontSize = 12.sp) } } } } }
            item { Text("Цвет фона", color = TextSecondary, fontSize = 12.sp) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { themes.forEach { c -> Box(Modifier.size(34.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(c))).clickable { vm.setBgColor(c) }.border(if (bgCol == c) 2.dp else 0.dp, VibeBlue, CircleShape)) } } }
            item { Text("Цвет акцента", color = TextSecondary, fontSize = 12.sp) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { accents.forEach { c -> Box(Modifier.size(34.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(c))).clickable { vm.setAccentColor(c) }.border(if (accCol == c) 2.dp else 0.dp, Color.White, CircleShape)) } } }
            item { SettingSwitch("Северное сияние ночью (60-70%)", aurora) { vm.setAurora(it) } }
            item { SettingSwitch("Подписи кнопок внизу", labels) { vm.setShowLabels(it) } }
            item { SettingSwitch("Тёмная тема", dark) { vm.setDark(it) } }
            item { SettingSwitch("Фоновая игра при выключенном экране", bgPlay) { vm.setBgPlay(it) } }
            item { SettingSwitch("Автовоспроизведение", autoplay) { vm.setAutoplay(it) } }
            item { Text("Стиль плеера", color = TextPrimary, fontWeight = FontWeight.SemiBold) }
            item { LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(listOf("vibe" to "Vibe", "youtube_music" to "YouTube Music", "minimal" to "Минимал")) { (id, name) -> GlassButtonBg(Modifier.clickable { vm.setPlayerStyle(id) }, shape = RoundedCornerShape(10.dp), highlight = pStyle == id) { Box(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) { Text(name, color = TextPrimary, fontSize = 12.sp) } } } } }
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

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerDialog(vm: AppViewModel, onDismiss: () -> Unit, winter: Boolean = false) {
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
    val comments by (vid?.let { vm.repo.observeComments(it.id) } ?: flowOf<List<com.vibetube.app.data.model.CommentEntity>>(emptyList())).collectAsState(initial = emptyList<com.vibetube.app.data.model.CommentEntity>())
    var comment by remember { mutableStateOf("") }
    var controls by remember { mutableStateOf(true) }
    var fullscreen by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var quality by remember { mutableStateOf("Auto") }
    var disliked by remember(vid) { mutableStateOf(vid?.let { vm.isDisliked(it.id) } ?: false) }
    var seeking by remember { mutableStateOf(false) }
    var seekW by remember { mutableFloatStateOf(1f) }

    AlertDialog(onDismissRequest=onDismiss, containerColor=Color(0xFF120A22), confirmButton={}, modifier=Modifier.fillMaxSize(), title={}, text={
        LazyColumn(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (fullscreen) 620.dp else 230.dp)
                        .clip(RoundedCornerShape(if (fullscreen) 0.dp else 18.dp))
                        .background(Color.Black)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { controls = !controls },
                                onDoubleTap = { o ->
                                    val third = size.width / 3
                                    when {
                                        o.x < third -> vm.player.seekTo((pos - 10000).coerceAtLeast(0))
                                        o.x > third * 2 -> vm.player.seekTo((pos + 10000).coerceAtMost(dur))
                                        else -> vm.player.toggle()
                                    }
                                }
                            )
                        }
                ) {
                    VideoSurface(vm)
                    if (winter) SnowCap(Modifier.fillMaxWidth().height(10.dp), fall = !controls)
                    androidx.compose.animation.AnimatedVisibility(visible = controls, enter = fadeIn(), exit = fadeOut()) {
                        Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                GlassButtonBg(Modifier.clickable { onDismiss() }, shape = CircleShape) { Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) } }
                                Row {
                                    GlassButtonBg(Modifier.clickable { speed = if (speed >= 2f) 0.5f else speed + 0.25f; vm.player.player.setPlaybackParameters(androidx.media3.common.PlaybackParameters(speed)) }, shape = RoundedCornerShape(10.dp)) { Box(Modifier.padding(8.dp)) { Text("${speed}x", color = Color.White, fontSize = 12.sp) } }
                                    Spacer(Modifier.width(6.dp))
                                    GlassButtonBg(Modifier.clickable { quality = when (quality) { "Auto" -> "720p"; "720p" -> "1080p"; else -> "Auto" }; vm.player.player.videoScalingMode = if (quality == "Auto") androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT else androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING }, shape = RoundedCornerShape(10.dp)) { Box(Modifier.padding(8.dp)) { Text(quality, color = Color.White, fontSize = 12.sp) } }
                                    Spacer(Modifier.width(6.dp))
                                    GlassButtonBg(Modifier.clickable { fullscreen = !fullscreen }, shape = CircleShape) { Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) { Icon(if (fullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen, null, tint = Color.White) } }
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(fmtTime(pos), color = Color.White, fontSize = 11.sp)
                                Box(Modifier.weight(1f).height(if (seeking) 26.dp else 14.dp).padding(horizontal = 6.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.18f)).onSizeChanged { seekW = it.width.toFloat() }.pointerInput(Unit) {
                                    detectTapGestures(onPress = { o ->
                                        seeking = true
                                        val p = (o.x / size.width).coerceIn(0f, 1f)
                                        vm.player.seekTo((p * dur).toLong())
                                        tryAwaitRelease(); seeking = false
                                    })
                                }, contentAlignment = Alignment.Center) {
                                    Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(VibeBlue.copy(alpha = 0.7f)))
                                    Box(Modifier.offset(x = (((if (dur > 0) pos.toFloat() / dur else 0f) * seekW) / androidx.compose.ui.platform.LocalDensity.current.density).dp).size(if (seeking) 20.dp else 12.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color.White, VibeBlue))))
                                }
                                Text(fmtTime(dur), color = Color.White, fontSize = 11.sp)
                                IconButton(onClick = { vm.player.toggle() }) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White) }
                            }
                        }
                    }
                }
            }
            if (!fullscreen) {
                item { Text(now.title, color=TextPrimary, fontSize=20.sp, fontWeight=FontWeight.Bold) }
                item { Text("${author?.nickname ?: ""} • ${vid?.views ?: 0} просмотров • ${vid?.let { fmtDate(it.createdAt) } ?: ""}", color=TextSecondary, fontSize=12.sp) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (vid != null && uid != null) {
                            LikeButton(liked, likes, Modifier.height(40.dp)) { vm.toggleLike(vid!!, liked) }
                            GlassButtonBg(Modifier.clickable { disliked = !disliked; vid?.let { vm.setDislike(it.id, disliked) } }, shape = RoundedCornerShape(12.dp)) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (disliked) Icons.Default.ThumbDown else Icons.Outlined.ThumbDown, null, tint = if (disliked) Color(0xFFFF9A4D) else TextSecondary)
                                    Text("Дизлайк", color = if (disliked) Color(0xFFFF9A4D) else TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        GlassActionButton(if (playing) "Пауза" else "Играть", highlight=true, modifier=Modifier.weight(1f)) { vm.player.toggle() }
                    }
                }
                item {
                    if (vid != null && uid != null && uid != vid!!.ownerId) {
                        GlassActionButton(if (sub) "Вы подписаны" else "Подписаться", modifier=Modifier.fillMaxWidth()) { vm.toggleSubscribe(vid!!.ownerId, sub) }
                    }
                }
                item { Text(vid?.description ?: "", color=TextSecondary) }
                item { Text("Комментарии", color=TextPrimary, fontWeight=FontWeight.SemiBold, fontSize=18.sp) }
                item {
                    GlassField(comment, {comment=it}, "Написать комментарий")
                    Spacer(Modifier.height(8.dp))
                    GlassActionButton("Отправить", highlight=true, modifier=Modifier.fillMaxWidth()) {
                        val id = vid?.id ?: return@GlassActionButton
                        if (comment.isNotBlank()) { vm.addComment(id, comment); comment="" }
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
                item { TextButton(onClick=onDismiss){ Text("Свернуть в мини-плеер", color=VibeBlue) } }
            }
        }
    })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinterApplyDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, containerColor = Color(0xFF06182E), confirmButton = {}, modifier = Modifier.fillMaxSize(), title = {}, text = {
        Box(Modifier.fillMaxSize()) {
            WinterBackdrop(Modifier.fillMaxSize())
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(40.dp))
                    Text("ЗИМНЯЯ ТЕМА", color = Color(0xFFBEEBFF), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("VibeTube", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Снег, сияние, холодный свет", color = Color(0xFF9FD8FF), fontSize = 16.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Снежинки падают случайно: то маленькие, то большие. Ночью их меньше, а иногда появляется северное сияние.", color = Color(0xFFBEEBFF).copy(alpha = 0.8f), fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    GlassActionButton("Применить", highlight = true, modifier = Modifier.fillMaxWidth()) {
                        vm.setThemeMode("winter"); vm.setBgColor("#071228"); vm.setAccentColor("#7FE7FF"); vm.setAurora(true); onDismiss()
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onDismiss) { Text("Отмена", color = Color(0xFF9FD8FF)) }
                }
            }
        }
    })
}

/** Отдельный Vibe Music: тёмная тема без градиента, музыка, обложки, эквалайзер и эффекты. */
@Composable
fun VibeMusicScreen(vm: AppViewModel, palette: VibePalette, onBack: () -> Unit) {
    val tracks by vm.myMusic.collectAsState()
    val playlists by vm.myPlaylists.collectAsState()
    val now by vm.player.nowPlaying.collectAsState()
    val playing by vm.player.isPlaying.collectAsState()
    val pos by vm.player.position.collectAsState()
    val dur by vm.player.duration.collectAsState()
    var eq by remember { mutableStateOf(false) }
    val pickAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { vm.addMusicFromUri(it, it.lastPathSegment?.substringAfterLast('/') ?: "Трек") }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFF0A0A0E))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TextPrimary) }
            Text("Vibe Music", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { eq = !eq }) { Icon(Icons.Default.GraphicEq, null, tint = VibeBlue) }
        }
        // Обложка и основной плеер
        GlassBox(Modifier.fillMaxWidth().padding(horizontal = 16.dp), alpha = 0.06f) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(200.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF14141A)), contentAlignment = Alignment.Center) {
                    if (now.coverUri != null) AsyncImage(now.coverUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(Icons.Default.Album, null, tint = Color(0xFF3A3A44), modifier = Modifier.size(90.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(now.title.ifBlank { "Ничего не играет" }, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(now.subtitle, color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                val prog = if (dur > 0) pos.toFloat() / dur else 0f
                Slider(value = prog, onValueChange = { vm.player.seekTo((it * dur).toLong()) }, colors = SliderDefaults.colors(thumbColor = VibeBlue, activeTrackColor = VibePurple))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    IconButton(onClick = { vm.setShuffle(!vm.shuffle.value) }) { Icon(Icons.Default.Shuffle, null, tint = TextPrimary) }
                    IconButton(onClick = { vm.player.toggle() }) { Icon(if (playing) Icons.Default.PauseCircle else Icons.Default.PlayCircle, null, tint = VibeBlue, modifier = Modifier.size(52.dp)) }
                    IconButton(onClick = { val n = when (vm.repeat.value) { "off" -> "all"; "all" -> "one"; else -> "off" }; vm.setRepeat(n) }) { Icon(Icons.Default.Repeat, null, tint = TextPrimary) }
                }
            }
        }
        if (eq) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.padding(horizontal = 16.dp)) { EqualizerCard(vm) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.padding(horizontal = 16.dp)) {
            GlassActionButton("Добавить MP3", highlight = true, modifier = Modifier.weight(1f)) { pickAudio.launch(arrayOf("audio/*")) }
        }
        Spacer(Modifier.height(10.dp))
        Text("Плейлисты: ${playlists.size} • Треков: ${tracks.size}", color = TextSecondary, modifier = Modifier.padding(horizontal = 16.dp))
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            items(tracks, key = { it.id }) { t ->
                GlassBox(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { vm.playMusic(t) }) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, null, tint = if (now.id == t.id) VibeBlue else TextSecondary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) { Text(t.title, color = TextPrimary); Text(t.artist, color = TextSecondary, fontSize = 12.sp) }
                        IconButton(onClick = { vm.removeMusic(t.id) }) { Icon(Icons.Default.Delete, null, tint = TextSecondary) }
                    }
                }
            }
        }
    }
}
