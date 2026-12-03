package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioItem
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CloudPurple
import com.example.ui.theme.FontPrimary
import com.example.ui.theme.FontSecondary
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanDim
import com.example.ui.theme.HoloPink
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardLight
import com.example.ui.theme.SlateDark
import com.example.ui.theme.SlateDark
import com.example.util.AdManager
import com.example.util.FileUtil
import com.example.util.ShareUtil
import com.example.viewmodel.AudioExtractorViewModel
import com.example.viewmodel.PendingVideo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioExtractorScreen(viewModel: AudioExtractorViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    var showFullPrivacyPolicy by remember { mutableStateOf(false) }
    val allItems by viewModel.allAudioItems.collectAsState()
    val context = LocalContext.current

    // Observe keep screen on preference
    val keepScreenOnSetting by viewModel.settingsKeepScreenOn.collectAsState()
    val isCurrentlyExtracting by viewModel.isProcessing.collectAsState()

    // Manage Screen Keep Wake dynamically based on preference and active processing
    val activity = remember(context) {
        var currentContext = context
        while (currentContext is android.content.ContextWrapper) {
            if (currentContext is android.app.Activity) {
                break
            }
            currentContext = currentContext.baseContext
        }
        currentContext as? android.app.Activity
    }
    LaunchedEffect(keepScreenOnSetting, isCurrentlyExtracting) {
        val window = activity?.window
        if (window != null) {
            if (keepScreenOnSetting && isCurrentlyExtracting) {
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SlateDark,
        bottomBar = {
            Column {
                AdManager.BannerAdView()
                NavigationBar(
                    containerColor = SlateCard,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("app_navigation_bar")
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.VideoLibrary, contentDescription = "Convert") },
                        label = { Text("Convert", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HoloCyan,
                            selectedTextColor = HoloCyan,
                            unselectedIconColor = FontSecondary,
                            unselectedTextColor = FontSecondary,
                            indicatorColor = SlateCardLight
                        ),
                        modifier = Modifier.testTag("nav_convert_tab")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.LibraryMusic, contentDescription = "Library") },
                        label = { Text("Library", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HoloCyan,
                            selectedTextColor = HoloCyan,
                            unselectedIconColor = FontSecondary,
                            unselectedTextColor = FontSecondary,
                            indicatorColor = SlateCardLight
                        ),
                        modifier = Modifier.testTag("nav_library_tab")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                        label = { Text("Settings", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HoloCyan,
                            selectedTextColor = HoloCyan,
                            unselectedIconColor = FontSecondary,
                            unselectedTextColor = FontSecondary,
                            indicatorColor = SlateCardLight
                        ),
                        modifier = Modifier.testTag("nav_settings_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showFullPrivacyPolicy) {
                DetailedPrivacyPolicyScreen(onBack = { showFullPrivacyPolicy = false })
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp)
                ) {
                    // Header Details
                    AppHeaderSection()

                    Spacer(modifier = Modifier.height(8.dp))

                    when (selectedTab) {
                        0 -> ConvertView(viewModel)
                        1 -> LibraryView(viewModel)
                        2 -> SettingsView(viewModel, onViewPrivacyClick = { showFullPrivacyPolicy = true })
                    }
                }
            }

            // Global hovering mini-player panel for playbacks
            val playingItem by viewModel.currentPlayingItem.collectAsState()
            AnimatedVisibility(
                visible = playingItem != null,
                enter = fadeIn() + fadeIn(animationSpec = tween(300)),
                exit = fadeOut() + fadeOut(animationSpec = tween(300)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                playingItem?.let { item ->
                    MusicMiniPlayer(item, viewModel)
                }
            }
        }
    }
}

@Composable
fun AppHeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // High-quality custom app logo representing video audio extraction
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(HoloCyan, HoloPink)
                        )
                    )
                    .padding(1.5.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SlateDark),
                contentAlignment = Alignment.Center
            ) {
                // Customized Equalizer Soundwave Design Overlay with Film Frame notches
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    val barWidth = 3.dp.toPx()
                    val gap = 2.dp.toPx()
                    val heights = listOf(0.4f, 0.7f, 1.0f, 0.6f, 0.3f)
                    val xStart = (size.width - (heights.size * barWidth + (heights.size - 1) * gap)) / 2f
                    
                    // Draw mini filmstrip perforations on left and right
                    val perfSize = 2.dp.toPx()
                    drawRect(
                        color = FontSecondary.copy(alpha = 0.3f),
                        topLeft = androidx.compose.ui.geometry.Offset(1.dp.toPx(), 4.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(perfSize, perfSize)
                    )
                    drawRect(
                        color = FontSecondary.copy(alpha = 0.3f),
                        topLeft = androidx.compose.ui.geometry.Offset(1.dp.toPx(), size.height - 6.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(perfSize, perfSize)
                    )
                    drawRect(
                        color = FontSecondary.copy(alpha = 0.3f),
                        topLeft = androidx.compose.ui.geometry.Offset(size.width - 1.dp.toPx() - perfSize, 4.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(perfSize, perfSize)
                    )
                    drawRect(
                        color = FontSecondary.copy(alpha = 0.3f),
                        topLeft = androidx.compose.ui.geometry.Offset(size.width - 1.dp.toPx() - perfSize, size.height - 6.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(perfSize, perfSize)
                    )

                    // Draw glowing waveform bars in the center
                    heights.forEachIndexed { index, heightMultiplier ->
                        val barHeight = size.height * 0.7f * heightMultiplier
                        val x = xStart + index * (barWidth + gap)
                        val y = (size.height - barHeight) / 2f
                        
                        val color = when (index) {
                            0, 1 -> HoloCyan
                            2 -> Color.White
                            else -> HoloPink
                        }
                        
                        drawRoundRect(
                            color = color,
                            topLeft = androidx.compose.ui.geometry.Offset(x, y),
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "AUDIO EXTRACTOR PRO",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = FontPrimary,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Video to MP3 Converter",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = FontSecondary,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun VintageReelToReelDeck(isPlaying: Boolean) {
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition()
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    var needleAngleLeft by remember { mutableStateOf(-125f) }
    var needleAngleRight by remember { mutableStateOf(-120f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                needleAngleLeft = -135f + (0..65).random().toFloat()
                needleAngleRight = -130f + (0..55).random().toFloat()
                kotlinx.coroutines.delay(110)
            }
        } else {
            needleAngleLeft = -138f
            needleAngleRight = -138f
        }
    }

    val smoothedNeedleLeft by animateFloatAsState(
        targetValue = if (isPlaying) needleAngleLeft else -138f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 100f)
    )
    val smoothedNeedleRight by animateFloatAsState(
        targetValue = if (isPlaying) needleAngleRight else -138f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 100f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper section containing the analog gauges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left VU Meter Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        
                        // Draw dial backing
                        drawArc(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2BFF7A00), Color.Transparent),
                                center = Offset(w / 2f, h),
                                radius = h * 0.9f
                            ),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true
                        )

                        // Scale Arc
                        drawArc(
                            color = FontSecondary.copy(alpha = 0.5f),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(w * 0.15f, h * 0.25f),
                            size = Size(w * 0.7f, w * 0.7f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Draw ticks
                        for (i in 0..10) {
                            val angle = 210f + (i * 12f)
                            val rad = Math.toRadians(angle.toDouble())
                            val cos = Math.cos(rad).toFloat()
                            val sin = Math.sin(rad).toFloat()
                            val rStart = w * 0.32f
                            val rEnd = w * 0.35f
                            drawLine(
                                color = if (i > 8) Color(0xFFFF3333) else FontSecondary,
                                start = Offset(w / 2f + rStart * cos, h * 0.9f + rStart * sin),
                                end = Offset(w / 2f + rEnd * cos, h * 0.9f + rEnd * sin),
                                strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.dp.toPx()
                            )
                        }

                        // Pivot screw
                        drawCircle(
                            color = FontSecondary,
                            radius = 5.dp.toPx(),
                            center = Offset(w / 2f, h * 0.9f)
                        )

                        // Draw Needle line
                        val needleAngleRad = Math.toRadians(smoothedNeedleLeft.toDouble())
                        val needleLen = h * 0.75f
                        drawLine(
                            color = Color(0xFFFF7A00),
                            start = Offset(w / 2f, h * 0.9f),
                            end = Offset(
                                w / 2f + (needleLen * Math.cos(needleAngleRad)).toFloat(),
                                h * 0.9f + (needleLen * Math.sin(needleAngleRad)).toFloat()
                            ),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    Text(
                        text = "VU LEFT",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontSecondary,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp)
                    )
                }
            }

            // Right VU Meter Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Draw dial backing
                        drawArc(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2BFF7A00), Color.Transparent),
                                center = Offset(w / 2f, h),
                                radius = h * 0.9f
                            ),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true
                        )

                        // Scale Arc
                        drawArc(
                            color = FontSecondary.copy(alpha = 0.5f),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(w * 0.15f, h * 0.25f),
                            size = Size(w * 0.7f, w * 0.7f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Draw ticks
                        for (i in 0..10) {
                            val angle = 210f + (i * 12f)
                            val rad = Math.toRadians(angle.toDouble())
                            val cos = Math.cos(rad).toFloat()
                            val sin = Math.sin(rad).toFloat()
                            val rStart = w * 0.32f
                            val rEnd = w * 0.35f
                            drawLine(
                                color = if (i > 8) Color(0xFFFF3333) else FontSecondary,
                                start = Offset(w / 2f + rStart * cos, h * 0.9f + rStart * sin),
                                end = Offset(w / 2f + rEnd * cos, h * 0.9f + rEnd * sin),
                                strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.dp.toPx()
                            )
                        }

                        // Pivot screw
                        drawCircle(
                            color = FontSecondary,
                            radius = 5.dp.toPx(),
                            center = Offset(w / 2f, h * 0.9f)
                        )

                        // Draw Needle line
                        val needleAngleRad = Math.toRadians(smoothedNeedleRight.toDouble())
                        val needleLen = h * 0.75f
                        drawLine(
                            color = Color(0xFFFF7A00),
                            start = Offset(w / 2f, h * 0.9f),
                            end = Offset(
                                w / 2f + (needleLen * Math.cos(needleAngleRad)).toFloat(),
                                h * 0.9f + (needleLen * Math.sin(needleAngleRad)).toFloat()
                            ),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    Text(
                        text = "VU RIGHT",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontSecondary,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Center section: Physical Reels Spinning
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left spool
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(96.dp)) {
                    val r = size.minDimension / 2f
                    // Double ringed copper rim
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SlateCardLight, SlateCard, HoloCyanDim)
                        ),
                        radius = r
                    )
                    drawCircle(
                        color = BorderColor,
                        radius = r - 2.dp.toPx(),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = HoloCyan.copy(alpha = 0.5f),
                        radius = r - 10.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Draw three structural metallic cut-out spoke lines rotated
                    val currentAngle = if (isPlaying) rotationAngle else 0f
                    for (i in 0 until 3) {
                        val angle = currentAngle + (i * 120f)
                        val rad = Math.toRadians(angle.toDouble())
                        drawLine(
                            color = HoloCyan,
                            start = center,
                            end = Offset(
                                center.x + (r - 12.dp.toPx()) * Math.cos(rad).toFloat(),
                                center.y + (r - 12.dp.toPx()) * Math.sin(rad).toFloat()
                            ),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = HoloCyan,
                            radius = 5.dp.toPx(),
                            center = Offset(
                                center.x + (r - 24.dp.toPx()) * Math.cos(rad).toFloat(),
                                center.y + (r - 24.dp.toPx()) * Math.sin(rad).toFloat()
                            )
                        )
                    }

                    // Center brass pin
                    drawCircle(
                        color = HoloPink,
                        radius = 8.dp.toPx()
                    )
                    drawCircle(
                        color = SlateDark,
                        radius = 3.dp.toPx()
                    )
                }
            }

            // Right Spool
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(96.dp)) {
                    val r = size.minDimension / 2f
                    // Double ringed copper rim
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SlateCardLight, SlateCard, HoloCyanDim)
                        ),
                        radius = r
                    )
                    drawCircle(
                        color = BorderColor,
                        radius = r - 2.dp.toPx(),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = HoloCyan.copy(alpha = 0.5f),
                        radius = r - 10.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Draw three structural metallic cut-out spoke lines rotated
                    val currentAngle = if (isPlaying) -rotationAngle else 0f
                    for (i in 0 until 3) {
                        val angle = currentAngle + (i * 120f)
                        val rad = Math.toRadians(angle.toDouble())
                        drawLine(
                            color = HoloCyan,
                            start = center,
                            end = Offset(
                                center.x + (r - 12.dp.toPx()) * Math.cos(rad).toFloat(),
                                center.y + (r - 12.dp.toPx()) * Math.sin(rad).toFloat()
                            ),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = HoloCyan,
                            radius = 5.dp.toPx(),
                            center = Offset(
                                center.x + (r - 24.dp.toPx()) * Math.cos(rad).toFloat(),
                                center.y + (r - 24.dp.toPx()) * Math.sin(rad).toFloat()
                            )
                        )
                    }

                    // Center brass pin
                    drawCircle(
                        color = HoloPink,
                        radius = 8.dp.toPx()
                    )
                    drawCircle(
                        color = SlateDark,
                        radius = 3.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
fun ConvertView(viewModel: AudioExtractorViewModel) {
    val selectedVideos by viewModel.selectedVideos.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val targetFormat by viewModel.targetFormat.collectAsState()
    val allItems by viewModel.allAudioItems.collectAsState()
    val activeConversions by viewModel.activeConversions.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    val systemChooserPicker = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK && result.data != null) {
                val data = result.data
                val uris = mutableListOf<Uri>()
                data?.data?.let { uris.add(it) }
                data?.clipData?.let { clipData ->
                    for (i in 0 until clipData.itemCount) {
                        clipData.getItemAt(i).uri?.let { uris.add(it) }
                    }
                }
                uris.forEach { viewModel.addVideo(it) }
            }
        }
    )

    val documentLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris: List<Uri> ->
            uris.forEach { viewModel.addVideo(it) }
        }
    )

    val nativePhotoPicker = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris: List<Uri> ->
            uris.forEach { viewModel.addVideo(it) }
        }
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK && result.data != null) {
                val data = result.data
                val uris = mutableListOf<Uri>()
                data?.data?.let { uris.add(it) }
                data?.clipData?.let { clipData ->
                    for (i in 0 until clipData.itemCount) {
                        clipData.getItemAt(i).uri?.let { uris.add(it) }
                    }
                }
                uris.forEach { viewModel.addVideo(it) }
            }
        }
    )

    var showImportDialog by remember { mutableStateOf(false) }

    if (showImportDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = {
                Text(
                    text = "Permanent Import Options",
                    fontWeight = FontWeight.Bold,
                    color = FontPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Choose your preferred video source. These options are permanently present every time:",
                        color = FontSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Option 1: Gallery / Photos
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showImportDialog = false
                                try {
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_PICK,
                                        android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                                    ).apply {
                                        putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                                    }
                                    galleryLauncher.launch(
                                        android.content.Intent.createChooser(intent, "Gallery / Google Photos")
                                    )
                                } catch (e: Exception) {
                                    android.util.Log.e("AudioExtractor", "Launch gallery failed", e)
                                    val fallbackIntent = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply {
                                        type = "video/*"
                                        addCategory(android.content.Intent.CATEGORY_OPENABLE)
                                        putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                                    }
                                    systemChooserPicker.launch(android.content.Intent.createChooser(fallbackIntent, "Select Video File"))
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = SlateCardLight),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VideoLibrary,
                                contentDescription = "Gallery / Photos",
                                tint = HoloCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Google Photos & Gallery",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = FontPrimary
                                )
                                Text(
                                    text = "Opens default Gallery and Photos apps directly",
                                    fontSize = 11.sp,
                                    color = FontSecondary
                                )
                            }
                        }
                    }

                    // Option 2: System Files Organizer
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showImportDialog = false
                                try {
                                    documentLauncher.launch(arrayOf("video/*"))
                                } catch (e: Exception) {
                                    android.util.Log.e("AudioExtractor", "Launch document picker failed", e)
                                    val fallbackIntent = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply {
                                        type = "video/*"
                                        addCategory(android.content.Intent.CATEGORY_OPENABLE)
                                        putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                                    }
                                    systemChooserPicker.launch(android.content.Intent.createChooser(fallbackIntent, "Select Video File"))
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = SlateCardLight),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = "Files / Downloads",
                                tint = HoloPink,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "System Files Browser",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = FontPrimary
                                )
                                Text(
                                    text = "Explore downloads, internal folders, Drive, or SD Card",
                                    fontSize = 11.sp,
                                    color = FontSecondary
                                )
                            }
                        }
                    }

                    // Option 3: Modern Android Media Picker
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showImportDialog = false
                                try {
                                    nativePhotoPicker.launch(
                                        androidx.activity.result.PickVisualMediaRequest(
                                            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.VideoOnly
                                        )
                                    )
                                } catch (e: Exception) {
                                    android.util.Log.e("AudioExtractor", "Launch native picker failed", e)
                                    val fallbackIntent = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply {
                                        type = "video/*"
                                        addCategory(android.content.Intent.CATEGORY_OPENABLE)
                                        putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                                    }
                                    systemChooserPicker.launch(android.content.Intent.createChooser(fallbackIntent, "Select Video File"))
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = SlateCardLight),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LibraryMusic,
                                contentDescription = "Modern Photo Picker",
                                tint = HoloCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Modern Album Selector",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = FontPrimary
                                )
                                Text(
                                    text = "Clean album visual selector of device videos",
                                    fontSize = 11.sp,
                                    color = FontSecondary
                                )
                            }
                        }
                    }

                    // Option 4: Broad App Chooser
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showImportDialog = false
                                try {
                                    val targetIntent = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply {
                                        type = "video/*"
                                        addCategory(android.content.Intent.CATEGORY_OPENABLE)
                                        putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                                    }
                                    systemChooserPicker.launch(android.content.Intent.createChooser(targetIntent, "Select Video File"))
                                } catch (e: Exception) {
                                    android.util.Log.e("AudioExtractor", "Launch chooser failed", e)
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = SlateCardLight),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = "App Chooser",
                                tint = HoloPink,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "All Apps Chooser Menu",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = FontPrimary
                                )
                                Text(
                                    text = "Shows the system dialogue listing all apps side-by-side",
                                    fontSize = 11.sp,
                                    color = FontSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showImportDialog = false }
                ) {
                    Text("Close", color = HoloCyan, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SlateDark,
            tonalElevation = 6.dp
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Skeuomorphic Import Card inside copper wire and dark mesh background
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (!isProcessing) {
                        showImportDialog = true
                    }
                }
                .testTag("upload_zone_card"),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(HoloCyan, BorderColor, HoloPink, BorderColor)
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SlateCard, SlateDark)
                        )
                    )
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Video file reel icon
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(SlateCardLight)
                        .padding(1.dp)
                        .clip(CircleShape)
                        .background(SlateDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoLibrary,
                        contentDescription = "Import Video File",
                        tint = HoloCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tap to import video clips",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FontPrimary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Supported format lists as real physically labeled tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Supports:",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontSecondary,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    listOf(".mp4", ".mov", ".mkv", ".avi", ".webm").forEach { format ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(SlateCardLight)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = format,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = FontPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Target Settings selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target Audio Format",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = FontPrimary
            )

            // Dynamic metallic key selection capsules
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("MP3", "M4A", "FLAC").forEach { format ->
                    val selected = targetFormat == format
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) {
                                    Brush.linearGradient(
                                        colors = listOf(HoloCyan, HoloCyanDim)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(SlateCardLight, SlateCard)
                                    )
                                }
                            )
                            .clickable { viewModel.setTargetFormat(format) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("format_${format.lowercase()}_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = format,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (selected) SlateDark else FontPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions and list selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Selected Files (${selectedVideos.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = FontPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selectedVideos.isNotEmpty()) {
                    Text(
                        text = "Clear Queue",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HoloCyan,
                        modifier = Modifier
                            .clickable { viewModel.clearSelection() }
                            .padding(4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (selectedVideos.isEmpty() && !isProcessing && allItems.none { it.status == "PROCESSING" || it.status == "QUEUED" }) {
                // Empty state containing the gorgeous Vintage Reel-to-Reel Audio Recorder Machine
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    VintageReelToReelDeck(isPlaying = isPlaying)
                    
                    Text(
                        text = "Queue is Empty",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontPrimary,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = if (isPlaying) "Playing from Library..." else "Waiting to extract your media...",
                        fontSize = 11.sp,
                        color = FontSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pending list items
                    itemsIndexed(selectedVideos) { idx, video ->
                        PendingVideoCard(video, onCancel = { viewModel.removeVideo(idx) })
                    }

                    // Active conversions inside database
                    val inProgressItems = allItems.filter { it.status == "PROCESSING" || it.status == "QUEUED" }
                    items(inProgressItems, key = { it.id }) { item ->
                        ActiveConversionCard(item, activeConversions[item.id] ?: item.progress)
                    }
                }
            }
        }

        // High gloss heavy copper Plate Button
        Button(
            onClick = { viewModel.startBatchProcessing() },
            enabled = selectedVideos.isNotEmpty() && !isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(vertical = 4.dp)
                .testTag("extract_batch_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = HoloCyanDim,
                disabledContainerColor = SlateCard
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 8.dp
            )
        ) {
            Text(
                text = if (isProcessing) "PROCESSING..." else "EXTRACT AUDIO (${selectedVideos.size} CLIPS)",
                color = if (selectedVideos.isNotEmpty() && !isProcessing) FontPrimary else FontSecondary,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PendingVideoCard(video: PendingVideo, onCancel: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.VideoLibrary,
                contentDescription = "Video Icon",
                tint = HoloCyan,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = FontPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.sizeText,
                    fontSize = 11.sp,
                    color = FontSecondary
                )
            }
            IconButton(onClick = onCancel, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Remove video",
                    tint = FontSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ActiveConversionCard(item: AudioItem, progress: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCardLight),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.AudioFile,
                    contentDescription = "Extracting Icon",
                    tint = HoloCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.sourceVideoName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (item.status == "QUEUED") "Waiting in Queue..." else "Exporting high-quality ${item.format}...",
                        fontSize = 11.sp,
                        color = FontSecondary
                    )
                }
                Text(
                    text = "$progress%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = HoloCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = HoloCyan,
                trackColor = SlateDark
            )
        }
    }
}

@Composable
fun LibraryView(viewModel: AudioExtractorViewModel) {
    val allItems by viewModel.allAudioItems.collectAsState()
    val playingItem by viewModel.currentPlayingItem.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    val completedItems = allItems.filter { it.status == "COMPLETED" || it.status == "UPLOADING" }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "My Audio Vault (${completedItems.size} Files)",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = FontPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (completedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.LibraryMusic,
                        contentDescription = "Empty Vault",
                        tint = BorderColor,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your audio vault is empty.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontSecondary
                    )
                    Text(
                        text = "Extract high-quality tracks inside 'Convert'",
                        fontSize = 12.sp,
                        color = FontSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(completedItems, key = { it.id }) { item ->
                    AudioItemRow(
                        item = item,
                        isPlayingCurrent = playingItem?.id == item.id && isPlaying,
                        onPlayClick = { viewModel.playAudio(item) },
                        onShareClick = { ShareUtil.shareAudioFile(viewModel.getApplication(), item.destinationPath) },
                        onDeleteClick = { viewModel.deleteAudio(item) },
                        onDownloadClick = {
                            viewModel.downloadToDevice(
                                item = item,
                                onSuccess = { msg ->
                                    android.widget.Toast.makeText(viewModel.getApplication(), msg, android.widget.Toast.LENGTH_LONG).show()
                                },
                                onFailure = { err ->
                                    android.widget.Toast.makeText(viewModel.getApplication(), err, android.widget.Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AudioItemRow(
    item: AudioItem,
    isPlayingCurrent: Boolean,
    onPlayClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audio_row_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlayingCurrent) SlateCardLight else SlateCard
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play Button Wrapper
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isPlayingCurrent) HoloCyan else SlateCardLight)
                    .clickable { onPlayClick() }
                    .testTag("play_button_${item.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlayingCurrent) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlayingCurrent) "Pause" else "Play",
                    tint = if (isPlayingCurrent) SlateDark else HoloCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.sourceVideoName.substringBeforeLast("."),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = FontPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(BorderColor)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.format,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = HoloCyan
                        )
                    }
                    Text(
                        text = FileUtil.formatSize(item.fileSize),
                        fontSize = 11.sp,
                        color = FontSecondary
                    )
                    Text(
                        text = "•",
                        fontSize = 11.sp,
                        color = FontSecondary
                    )
                    Text(
                        text = FileUtil.formatDuration(item.durationMs),
                        fontSize = 11.sp,
                        color = FontSecondary
                    )
                }
                Text(
                    text = "Extracted: " + FileUtil.formatTimestamp(item.timestamp),
                    fontSize = 10.sp,
                    color = FontSecondary.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Waveform animation when playing
            if (isPlayingCurrent) {
                LiveWaveformEqualizer(isPlaying = true)
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Download Action button
            IconButton(
                onClick = onDownloadClick,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("download_button_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = "Download audio",
                    tint = HoloCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Share Action button
            IconButton(onClick = onShareClick, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Share audio",
                    tint = FontSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Delete Action button
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete audio",
                    tint = HoloPink,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun LiveWaveformEqualizer(isPlaying: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (0..3).forEach { index ->
            val scale = remember { Animatable(0.2f) }
            LaunchedEffect(isPlaying) {
                if (isPlaying) {
                    while (true) {
                        scale.animateTo(
                            targetValue = (20..100).random() / 100f,
                            animationSpec = tween(
                                durationMillis = (120..350).random(),
                                easing = LinearEasing
                            )
                        )
                    }
                } else {
                    scale.animateTo(0.2f)
                }
            }
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(14.dp * scale.value)
                    .background(HoloCyan, RoundedCornerShape(1.dp))
            )
        }
    }
}



@Composable
fun MusicMiniPlayer(item: AudioItem, viewModel: AudioExtractorViewModel) {
    val isPlaying by viewModel.isPlaying.collectAsState()
    val position by viewModel.playbackPosition.collectAsState()
    val duration by viewModel.playbackDuration.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp)
            .padding(horizontal = 16.dp)
            .testTag("mini_player_dialog"),
        colors = CardDefaults.cardColors(containerColor = SlateCardLight),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = "Active Playing Disc",
                    tint = HoloCyan,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.sourceVideoName.substringBeforeLast("."),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = FontPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Reviewing Extracted Studio Audio",
                        fontSize = 11.sp,
                        color = FontSecondary
                    )
                }

                // Volume Indicator Wave
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Vol",
                    tint = HoloCyan,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Play / Pause toggler in player
                IconButton(
                    onClick = {
                        if (isPlaying) viewModel.pauseAudio() else viewModel.resumeAudio()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(HoloCyan, CircleShape)
                        .testTag("mini_player_toggle")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause playback" else "Play playback",
                        tint = SlateDark,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = { viewModel.stopAudio() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = "Stop player",
                        tint = FontSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Slider track seeking
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FileUtil.formatDuration(position.toLong()),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = FontSecondary,
                    modifier = Modifier.width(36.dp)
                )

                Slider(
                    value = if (duration > 0) position.toFloat() else 0f,
                    onValueChange = { viewModel.seekTo(it.toInt()) },
                    valueRange = 0f..(if (duration > 0) duration.toFloat() else 100f),
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .testTag("player_seek_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = HoloCyan,
                        activeTrackColor = HoloCyan,
                        inactiveTrackColor = SlateCard
                    )
                )

                Text(
                    text = FileUtil.formatDuration(duration.toLong()),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = FontSecondary,
                    modifier = Modifier
                        .width(36.dp)
                        .padding(start = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
        }
    }
}

@Composable
fun SettingsView(viewModel: AudioExtractorViewModel, onViewPrivacyClick: () -> Unit) {
    val context = LocalContext.current
    val notificationEnabled by viewModel.settingsNotifications.collectAsState()
    val keepScreenOnEnabled by viewModel.settingsKeepScreenOn.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_view_scroll"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Section: Operational Behaviors
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Row 1: Keep awake
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Keep Screen On during Extraction",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = FontPrimary
                            )
                            Text(
                                text = "Prevent device standby during long batch exports",
                                fontSize = 11.sp,
                                color = FontSecondary
                            )
                        }
                        Switch(
                            checked = keepScreenOnEnabled,
                            onCheckedChange = { viewModel.updateKeepScreenOn(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = HoloCyan,
                                checkedTrackColor = BorderColor,
                                uncheckedThumbColor = FontSecondary,
                                uncheckedTrackColor = SlateCardLight
                            ),
                            modifier = Modifier.testTag("switch_keepscreenon")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    androidx.compose.material3.HorizontalDivider(color = SlateCardLight)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Row 2: Completion notification
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "In-App Success Notifications",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = FontPrimary
                            )
                            Text(
                                text = "Receive completion toasts and audio signal chirps",
                                fontSize = 11.sp,
                                color = FontSecondary
                            )
                        }
                        Switch(
                            checked = notificationEnabled,
                            onCheckedChange = { viewModel.updateNotifications(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = HoloCyan,
                                checkedTrackColor = BorderColor,
                                uncheckedThumbColor = FontSecondary,
                                uncheckedTrackColor = SlateCardLight
                            ),
                            modifier = Modifier.testTag("switch_notifications")
                        )
                    }
                }
            }
        }

        // Section: Privacy and Legal Accordion (Cleaned and Minimal)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewPrivacyClick() }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Shield Privacy",
                            tint = HoloCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Privacy Policy",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = FontPrimary
                            )
                        }
                    }
                    Text(
                        text = "VIEW POLICY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HoloCyan
                    )
                }
            }
        }

        // Section: Contact Support
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Questions or feedback? Reach developer support directly:",
                        fontSize = 11.sp,
                        color = FontSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SlateCardLight)
                            .clickable {
                                val emailIntent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                                    data = android.net.Uri.parse("mailto:developeraisteps@gmail.com")
                                    putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("developeraisteps@gmail.com"))
                                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Feedback for ExtractAudio PRO")
                                    putExtra(android.content.Intent.EXTRA_TEXT, "Hello,\n\nI am writing to share feedback about ExtractAudio: Video to MP3 PRO.\n\n")
                                }
                                try {
                                    context.startActivity(emailIntent)
                                } catch (e: Exception) {
                                    val fallbackIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "message/rfc822"
                                        putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("developeraisteps@gmail.com"))
                                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Feedback for ExtractAudio PRO")
                                        putExtra(android.content.Intent.EXTRA_TEXT, "Hello,\n\nI am writing to share feedback about ExtractAudio: Video to MP3 PRO.\n\n")
                                    }
                                    try {
                                        context.startActivity(android.content.Intent.createChooser(fallbackIntent, "Send feedback using..."))
                                    } catch (ex: Exception) {
                                        android.widget.Toast.makeText(context, "No email apps found", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = "Email",
                            tint = HoloCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "developeraisteps@gmail.com",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = FontPrimary
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Version 1.0",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = FontSecondary
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun DetailedPrivacyPolicyScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Flat Title bar with Back Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SlateCardLight)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back to Settings",
                    tint = HoloCyan
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "PRIVACY POLICY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = FontPrimary
                )
            }
        }

        // Detailed Content Panel
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(SlateCard)
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(HoloCyan.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield Icon",
                        tint = HoloCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Privacy Policy",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FontPrimary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "All video processing and audio extraction are conducted 100% locally on your device. We do not collect, store, or share any of your personal data, video files, or extracted audio tracks.",
                    fontSize = 14.sp,
                    color = FontSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = HoloCyan),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "I ACCEPT AND UNDERSTAND",
                color = SlateDark,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

