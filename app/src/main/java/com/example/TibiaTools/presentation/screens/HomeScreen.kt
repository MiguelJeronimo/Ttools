package com.example.TibiaTools.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.TibiaTools.domain.model.BoostableBossesData
import com.example.TibiaTools.domain.model.CreaturesData
import com.example.TibiaTools.domain.model.News
import com.example.TibiaTools.domain.model.NewsResponse
import com.example.TibiaTools.domain.model.WorldsData
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelHome
import com.example.TibiaTools.utils.RashidLocation
import org.koin.androidx.compose.koinViewModel
import com.example.TibiaTools.utils.RashidLocator
import java.util.Calendar

data class QuickToolItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onWorldsClick: () -> Unit = {},
    onToolClick: (String) -> Unit = {},
    onNewsClick: (News) -> Unit = {},
    homeViewModel: ViewModelHome = koinViewModel()
) {
    val worldsState by homeViewModel.worlds.collectAsStateWithLifecycle()
    val playersOnlineState by homeViewModel.playersOnline.collectAsStateWithLifecycle()
    val rashidState by homeViewModel.rashid.collectAsStateWithLifecycle()
    val creatureBossState by homeViewModel.creatureBoss.collectAsStateWithLifecycle()
    val boostedBossState by homeViewModel.boostedBoss.collectAsStateWithLifecycle()
    val newsState by homeViewModel.news.collectAsStateWithLifecycle()

    HomeContent(
        modifier = modifier,
        worldsState = worldsState,
        playersOnlineState = playersOnlineState,
        rashidState = rashidState,
        creatureBossState = creatureBossState,
        boostedBossState = boostedBossState,
        newsState = newsState,
        onMenuClick = onMenuClick,
        onSearchClick = onSearchClick,
        onWorldsClick = onWorldsClick,
        onToolClick = onToolClick,
        onNewsClick = onNewsClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    worldsState: ViewModelHome.UIState<WorldsData>,
    playersOnlineState: ViewModelHome.UIState<WorldsData>,
    rashidState: ViewModelHome.UIState<RashidLocation>,
    creatureBossState: ViewModelHome.UIState<CreaturesData>,
    boostedBossState: ViewModelHome.UIState<BoostableBossesData>,
    newsState: ViewModelHome.UIState<NewsResponse>,
    onMenuClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onWorldsClick: () -> Unit = {},
    onToolClick: (String) -> Unit = {},
    onNewsClick: (News) -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Card - Players Online
            item {
                when (playersOnlineState) {
                    is ViewModelHome.UIState.Loader -> {
                        Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                            Loader()
                        }
                    }
                    is ViewModelHome.UIState.Success -> {
                        val data = (playersOnlineState as ViewModelHome.UIState.Success<WorldsData>).data
                        PlayersOnlineHeroCard(
                            totalOnline = data.playersOnline,
                            totalWorlds = data.regularWorlds.size,
                            onWorldsClick = onWorldsClick
                        )
                    }
                    else -> {
                        PlayersOnlineHeroCard(
                            totalOnline = 0,
                            totalWorlds = 0,
                            onWorldsClick = onWorldsClick
                        )
                    }
                }
            }

            // 2. Rashid Today Card
            item {
                when (rashidState) {
                    is ViewModelHome.UIState.Loader -> {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                            Loader()
                        }
                    }
                    is ViewModelHome.UIState.Success -> {
                        val rashidLoc = (rashidState as ViewModelHome.UIState.Success<RashidLocation>).data
                        RashidTodayCard(
                            city = rashidLoc.city,
                            tavern = rashidLoc.tavern,
                            imageUrl = rashidLoc.imageUrl
                        )
                    }
                    else -> {
                        val rashidLoc = RashidLocator.getCurrentRashidLocation()
                        RashidTodayCard(
                            city = rashidLoc.city,
                            tavern = rashidLoc.tavern,
                            imageUrl = rashidLoc.imageUrl
                        )
                    }
                }
            }

            // 3. Boosted Creature & Boss Section (2 Columns)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        when (creatureBossState) {
                            is ViewModelHome.UIState.Loader -> {
                                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                                    Loader()
                                }
                            }
                            is ViewModelHome.UIState.Success -> {
                                val creature = (creatureBossState as ViewModelHome.UIState.Success<CreaturesData>).data.boosted
                                BoostedCard(
                                    category = "BOOSTED CREATURE",
                                    name = creature?.name ?: "Dragon",
                                    imageUrl = creature?.image_url ?: "https://static.tibia.com/images/library/dragon.gif",
                                    categoryColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                BoostedCard(
                                    category = "BOOSTED CREATURE",
                                    name = "Dragon",
                                    imageUrl = "https://static.tibia.com/images/library/dragon.gif",
                                    categoryColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (boostedBossState) {
                            is ViewModelHome.UIState.Loader -> {
                                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                                    Loader()
                                }
                            }
                            is ViewModelHome.UIState.Success -> {
                                val boss = (boostedBossState as ViewModelHome.UIState.Success<BoostableBossesData>).data.boosted
                                BoostedCard(
                                    category = "BOOSTED BOSS",
                                    name = boss?.name ?: "Ferumbras",
                                    imageUrl = boss?.image_url ?: "https://static.tibia.com/images/library/ferumbras.gif",
                                    categoryColor = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                BoostedCard(
                                    category = "BOOSTED BOSS",
                                    name = "Ferumbras",
                                    imageUrl = "https://static.tibia.com/images/library/ferumbras.gif",
                                    categoryColor = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 4. Quick Tools Section
            item {
                QuickToolsSection(onToolClick = onToolClick)
            }

            // 5. Latest News Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Latest news",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "News",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 6. News List
            when (newsState) {
                is ViewModelHome.UIState.Loader -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            Loader()
                        }
                    }
                }
                is ViewModelHome.UIState.Success -> {
                    val newsList = (newsState as ViewModelHome.UIState.Success<NewsResponse>).data.news ?: emptyList()
                    items(newsList) { newsItem ->
                        NewsCard(
                            news = newsItem,
                            onClick = { onNewsClick(newsItem) }
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun PlayersOnlineHeroCard(
    totalOnline: Int,
    totalWorlds: Int,
    onWorldsClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onWorldsClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = "Players Online",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "PLAYERS ONLINE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = String.format("%,d", if (totalOnline > 0) totalOnline else 17445),
                        style = MaterialTheme.typography.displayMediumEmphasized.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Across $totalWorlds game worlds",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RashidTodayCard(
    city: String,
    tavern: String = "",
    imageUrl: String = "https://static.wikia.nocookie.net/tibia/images/f/f5/Rashid.gif/revision/latest?cb=20101109180920&path-prefix=es"
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Rashid",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Rashid today",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                )
                Text(
                    text = city,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                if (tavern.isNotBlank()) {
                    Text(
                        text = tavern,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = getTodayDayName(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun BoostedCard(
    category: String,
    name: String,
    imageUrl: String,
    categoryColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = category,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun QuickToolsSection(onToolClick: (String) -> Unit = {}) {
    val tools = listOf(
        QuickToolItem("Exp Share", Icons.Default.Group, "exp_share"),
        QuickToolItem("Blessing", Icons.Default.Star, "blessing"),
        QuickToolItem("Stamina", Icons.Default.Schedule, "stamina")
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Quick tools",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            tools.forEach { tool ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onToolClick(tool.route) }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = tool.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tool.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewsCard(news: News, onClick: () -> Unit = {}) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = news.category ?: "General",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = news.date ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            Text(
                text = news.news ?: "",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun getTodayDayName(): String {
    val calendar = Calendar.getInstance()
    val day = calendar.get(Calendar.DAY_OF_WEEK)
    return when (day) {
        Calendar.SUNDAY -> "Sun"
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        Calendar.SATURDAY -> "Sat"
        else -> ""
    }
}

@Preview(name = "Home Light Preview", showBackground = true)
@Composable
fun HomeScreenPreview() {
    TibiaToolsTheme(darkTheme = false) {
        HomeContent(
            modifier = Modifier.fillMaxSize(),
            worldsState = ViewModelHome.UIState.Success(WorldsData(playersOnline = 18200)),
            playersOnlineState = ViewModelHome.UIState.Success(WorldsData(playersOnline = 18200)),
            rashidState = ViewModelHome.UIState.Success(RashidLocation("Edron", "Mirabell's Tavern")),
            creatureBossState = ViewModelHome.UIState.Success(CreaturesData()),
            boostedBossState = ViewModelHome.UIState.Success(BoostableBossesData()),
            newsState = ViewModelHome.UIState.Success(NewsResponse(news = emptyList()))
        )
    }
}

@Preview(name = "Home Dark Preview", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HomeScreenDarkPreview() {
    TibiaToolsTheme(darkTheme = false) {
        HomeContent(
            modifier = Modifier.fillMaxSize(),
            worldsState = ViewModelHome.UIState.Success(WorldsData(playersOnline = 18200)),
            playersOnlineState = ViewModelHome.UIState.Success(WorldsData(playersOnline = 18200)),
            rashidState = ViewModelHome.UIState.Success(RashidLocation("Edron", "Mirabell's Tavern")),
            creatureBossState = ViewModelHome.UIState.Success(CreaturesData()),
            boostedBossState = ViewModelHome.UIState.Success(BoostableBossesData()),
            newsState = ViewModelHome.UIState.Success(NewsResponse(news = emptyList()))
        )
    }
}
