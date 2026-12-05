package com.mechat.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch

private const val BASE_ICON_URL = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/"

private data class MainTab(
    val label: String,
    val imageUrl: String
)

private val tabs = listOf(
    MainTab("Home", "${BASE_ICON_URL}public/IMG_20261205_165847.png"),
    MainTab("Discover", "${BASE_ICON_URL}public/IMG_20261205_165923.png"),
    MainTab("Message", "${BASE_ICON_URL}public/IMG_20261205_165954.png"),
    MainTab("Me", "${BASE_ICON_URL}public/IMG_20261205_170015.png")
)

// Grayscale filter for unselected colorless icons
private val ColorlessFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

// Top bar: Champagne-gold + grey mix
private val TopBarBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFE5D7B8),
        Color(0xFFE3DED2),
        Color(0xFFECE7DB)
    )
)
private val TopBarBorderColor = Color(0xFFCBB178)

// Bottom bar: Warm cream-gold gradient
private val BottomBarBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFFDF7),
        Color(0xFFF3E2BC)
    )
)
private val BottomBarBorderColor = Color(0xFFECE1C8)
private val BottomSelectedColor = Color(0xFF9C691C)
private val BottomUnselectedColor = Color(0xFFA8997E)

@Composable
fun Homepage() {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    var selectedHomeSubTab by remember { mutableIntStateOf(0) } // 0 = Chatroom, 1 = Mine

    Scaffold(
        containerColor = Color(0xFFF6F6F8),
        topBar = {
            if (pagerState.currentPage == 0) {
                HomeTopHeader(
                    selectedSubTab = selectedHomeSubTab,
                    onSubTabSelect = { selectedHomeSubTab = it },
                    onSearchClick = { /* TODO: Open search */ },
                    onCreateRoomClick = { /* TODO: Open create/my room */ }
                )
            } else {
                SimpleTopHeader(title = tabs[pagerState.currentPage].label)
            }
        },
        bottomBar = {
            CustomBottomNavBar(
                selectedIndex = pagerState.currentPage,
                onSelect = { index ->
                    scope.launch { pagerState.animateScrollToPage(index) }
                }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> HomeContent(selectedSubTab = selectedHomeSubTab)
                1 -> DiscoverPage()
                2 -> MessagePage()
                3 -> MePage()
            }
        }
    }
}

@Composable
private fun CustomBottomNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BottomBarBrush)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BottomBarBorderColor)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                BottomImageNavItem(
                    tab = tab,
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomImageNavItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    val scale = remember { Animatable(if (selected) 1.15f else 0.90f) }
    val shineProgress = remember { Animatable(-1f) }

    LaunchedEffect(selected) {
        if (selected) {
            // Choti se badi (zoom-up bounce on select)
            scale.snapTo(0.70f)
            launch {
                scale.animateTo(
                    targetValue = 1.15f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            // Shine sweep strictly clipped to icon pixels
            shineProgress.snapTo(-0.5f)
            launch {
                shineProgress.animateTo(
                    targetValue = 1.7f,
                    animationSpec = tween(
                        durationMillis = 580,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        } else {
            shineProgress.snapTo(-1f)
            scale.animateTo(
                targetValue = 0.90f,
                animationSpec = tween(durationMillis = 160)
            )
        }
    }

    val imageRequest = remember(tab.imageUrl) {
        ImageRequest.Builder(context)
            .data(tab.imageUrl)
            .crossfade(false)
            .build()
    }

    Column(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = tab.label,
                contentScale = ContentScale.Fit,
                colorFilter = if (selected) null else ColorlessFilter,
                alpha = if (selected) 1f else 0.72f,
                modifier = Modifier
                    .size(28.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        // Offscreen layer keeps BlendMode.SrcAtop strictly inside icon pixels
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        val p = shineProgress.value
                        if (selected && p in -0.5f..1.65f) {
                            val w = size.width
                            val h = size.height
                            val sweepX = w * p
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.85f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sweepX - w * 0.45f, 0f),
                                    end = Offset(sweepX + w * 0.12f, h)
                                ),
                                blendMode = BlendMode.SrcAtop
                            )
                        }
                    }
            )
        }

        Text(
            text = tab.label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) BottomSelectedColor else BottomUnselectedColor,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeTopHeader(
    selectedSubTab: Int,
    onSubTabSelect: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onCreateRoomClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBrush)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Chatroom",
                    fontSize = if (selectedSubTab == 0) 21.sp else 17.sp,
                    fontWeight = if (selectedSubTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (selectedSubTab == 0) Color(0xFF181613) else Color(0xFF837D73),
                    modifier = Modifier.clickable { onSubTabSelect(0) }
                )
                Text(
                    text = "Mine",
                    fontSize = if (selectedSubTab == 1) 21.sp else 17.sp,
                    fontWeight = if (selectedSubTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (selectedSubTab == 1) Color(0xFF181613) else Color(0xFF837D73),
                    modifier = Modifier.clickable { onSubTabSelect(1) }
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GoldenSearchIconButton(onClick = onSearchClick)
                GoldenHousePlusIconButton(onClick = onCreateRoomClick)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(TopBarBorderColor)
        )
    }
}

@Composable
private fun SimpleTopHeader(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBrush)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2620)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(TopBarBorderColor)
        )
    }
}

@Composable
private fun GoldenSearchIconButton(
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFECB6),
                        Color(0xFFE7AA44),
                        Color(0xFFF6CB70)
                    )
                )
            )
            .border(1.2.dp, Color(0xFF9C7232), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            drawCircle(
                color = Color(0x66FFF8DC),
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = w * 0.04f)
            )

            val iconColor = Color(0xFF8B4B06)
            drawCircle(
                color = iconColor,
                radius = w * 0.185f,
                center = Offset(w * 0.45f, h * 0.45f),
                style = Stroke(width = w * 0.085f)
            )
            drawLine(
                color = iconColor,
                start = Offset(w * 0.59f, h * 0.59f),
                end = Offset(w * 0.73f, h * 0.73f),
                strokeWidth = w * 0.095f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun GoldenHousePlusIconButton(
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFECB6),
                        Color(0xFFE5A53E),
                        Color(0xFFF6CB72)
                    )
                )
            )
            .border(1.2.dp, Color(0xFF9C7232), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            drawCircle(
                color = Color(0x66FFF8DC),
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = w * 0.04f)
            )

            val housePath = Path().apply {
                moveTo(w * 0.50f, h * 0.24f)
                lineTo(w * 0.75f, h * 0.44f)
                lineTo(w * 0.75f, h * 0.68f)
                quadraticTo(w * 0.75f, h * 0.74f, w * 0.68f, h * 0.74f)
                lineTo(w * 0.32f, h * 0.74f)
                quadraticTo(w * 0.25f, h * 0.74f, w * 0.25f, h * 0.68f)
                lineTo(w * 0.25f, h * 0.44f)
                close()
            }

            drawPath(
                path = housePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF8C4403),
                        Color(0xFFC26D0A)
                    )
                )
            )

            val plusColor = Color(0xFFFFF8E1)
            val stroke = w * 0.075f
            drawLine(
                color = plusColor,
                start = Offset(w * 0.50f, h * 0.44f),
                end = Offset(w * 0.50f, h * 0.64f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = plusColor,
                start = Offset(w * 0.40f, h * 0.54f),
                end = Offset(w * 0.60f, h * 0.54f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HomeContent(selectedSubTab: Int) {
    if (selectedSubTab == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "My Rooms",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF6B655C)
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BluePromoBanner(onClick = { /* TODO: Banner action */ })

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RankingShowcaseCard(
                title = "Rich",
                titleColor = Color(0xFFFFF1BD),
                gradientColors = listOf(
                    Color(0xFFB58628),
                    Color(0xFF724B12),
                    Color(0xFF3E2405)
                ),
                borderColor = Color(0xFFE7C268),
                spotlightColor = Color(0x55FFD86B),
                modifier = Modifier.weight(1f),
                onClick = { /* TODO: Open Rich leaderboard */ }
            )

            RankingShowcaseCard(
                title = "Room",
                titleColor = Color(0xFFE9FFE6),
                gradientColors = listOf(
                    Color(0xFF32A83B),
                    Color(0xFF186B24),
                    Color(0xFF0A3812)
                ),
                borderColor = Color(0xFF7BE079),
                spotlightColor = Color(0x448BFF7E),
                modifier = Modifier.weight(1f),
                onClick = { /* TODO: Open Room leaderboard */ }
            )
        }
    }
}

@Composable
private fun BluePromoBanner(onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF071B5E),
                        Color(0xFF0E44BA),
                        Color(0xFF1675EB),
                        Color(0xFF09246E)
                    )
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF56C8FF),
                        Color(0xFFB3E5FC),
                        Color(0xFF3898FF)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x6640C4FF), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.50f),
                    radius = h * 0.95f
                ),
                radius = h * 0.95f,
                center = Offset(w * 0.82f, h * 0.50f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x442979FF), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.25f),
                    radius = h * 0.80f
                ),
                radius = h * 0.80f,
                center = Offset(w * 0.18f, h * 0.25f)
            )

            val shinePath = Path().apply {
                moveTo(w * 0.52f, 0f)
                lineTo(w * 0.66f, 0f)
                lineTo(w * 0.48f, h)
                lineTo(w * 0.34f, h)
                close()
            }
            drawPath(path = shinePath, color = Color(0x1AFFFFFF))

            val dots = listOf(
                Offset(w * 0.12f, h * 0.22f) to 3.2f,
                Offset(w * 0.64f, h * 0.20f) to 3.6f,
                Offset(w * 0.72f, h * 0.78f) to 2.8f,
                Offset(w * 0.92f, h * 0.26f) to 3.5f,
                Offset(w * 0.55f, h * 0.82f) to 2.5f
            )
            dots.forEach { (pt, r) ->
                drawCircle(color = Color(0xCCFFFFFF), radius = r, center = pt)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x3800E5FF))
                        .border(0.8.dp, Color(0x9980D8FF), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LIVE CARNIVAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB3EEFF),
                        letterSpacing = 0.8.sp
                    )
                }

                Text(
                    text = "ROYAL BLUE PARTY",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.4.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF00B0FF),
                                    Color(0xFF2962FF)
                                )
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Join Voice Rooms • Win VIP Rewards",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFF8DC)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF40C4FF),
                                Color(0xFF1565C0),
                                Color(0xFF0A226B)
                            )
                        )
                    )
                    .border(2.dp, Color(0xFFFFD54F), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VIP",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFF1A8)
                )
            }
        }
    }
}

@Composable
private fun RankingShowcaseCard(
    title: String,
    titleColor: Color,
    gradientColors: List<Color>,
    borderColor: Color,
    spotlightColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = 14.dp,
        bottomEnd = 14.dp
    )

    Box(
        modifier = modifier
            .height(116.dp)
            .shadow(4.dp, cardShape)
            .clip(cardShape)
            .background(Brush.verticalGradient(gradientColors))
            .border(1.2.dp, borderColor.copy(alpha = 0.75f), cardShape)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(spotlightColor, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.25f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.5f, size.height * 0.25f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                letterSpacing = 0.4.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                PodiumAvatarSlot(
                    rank = 2,
                    avatarSize = 38.dp,
                    ringColors = listOf(Color(0xFFE3F2FD), Color(0xFF64B5F6), Color(0xFF1E88E5)),
                    badgeBg = Color(0xFF2979FF),
                    showCrown = false
                )
                PodiumAvatarSlot(
                    rank = 1,
                    avatarSize = 48.dp,
                    ringColors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFC67C00)),
                    badgeBg = Color(0xFFFFA000),
                    showCrown = true,
                    modifier = Modifier.offset(y = (-4).dp)
                )
                PodiumAvatarSlot(
                    rank = 3,
                    avatarSize = 38.dp,
                    ringColors = listOf(Color(0xFFFFE0B2), Color(0xFFD8844A), Color(0xFF8D4E24)),
                    badgeBg = Color(0xFFBF662B),
                    showCrown = false
                )
            }
        }
    }
}

@Composable
private fun PodiumAvatarSlot(
    rank: Int,
    avatarSize: Dp,
    ringColors: List<Color>,
    badgeBg: Color,
    showCrown: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showCrown) {
            Canvas(modifier = Modifier.size(width = 20.dp, height = 11.dp)) {
                val w = size.width
                val h = size.height
                val crownPath = Path().apply {
                    moveTo(w * 0.08f, h * 0.92f)
                    lineTo(w * 0.16f, h * 0.25f)
                    lineTo(w * 0.36f, h * 0.62f)
                    lineTo(w * 0.50f, h * 0.06f)
                    lineTo(w * 0.64f, h * 0.62f)
                    lineTo(w * 0.84f, h * 0.25f)
                    lineTo(w * 0.92f, h * 0.92f)
                    close()
                }
                drawPath(
                    path = crownPath,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFF59D), Color(0xFFFFB300))
                    )
                )
            }
        }

        Box(contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(ringColors))
                    .padding(2.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF221A14)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Rank $rank",
                    tint = Color(0xDDFFF4D6),
                    modifier = Modifier.size(avatarSize * 0.55f)
                )
            }

            Box(
                modifier = Modifier
                    .offset(y = 4.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.dp, Color(0xFFFFF8DC), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}
