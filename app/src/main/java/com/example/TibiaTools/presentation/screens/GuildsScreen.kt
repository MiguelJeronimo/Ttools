package com.example.TibiaTools.presentation.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ShieldMoon
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.TibiaTools.domain.model.GuildActive
import com.example.TibiaTools.domain.model.GuildsData
import com.example.TibiaTools.domain.model.RegularWorld
import com.example.TibiaTools.domain.model.WorldsData
import com.example.TibiaTools.domain.model.WorldsResponse
import com.example.TibiaTools.presentation.components.CustomLinearWavyProgressIndicator
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.components.FilterData
import com.example.TibiaTools.presentation.components.FilterList
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.components.RounderCardListContent
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelGuilds
import org.koin.androidx.compose.koinViewModel


@Composable
fun GuildsScreen(
    modifier: Modifier = Modifier,
    viewModel: ViewModelGuilds = koinViewModel(),
    onSelectGuild: (name: String)->Unit = {},
){
    val worlds by viewModel.worlds.collectAsStateWithLifecycle()
    val guilds by viewModel.guilds.collectAsStateWithLifecycle()

    GuildsScreen(
        modifier = modifier,
        onSelectGuild = onSelectGuild,
        onSelectWorld = {
            viewModel.setWorld(it.text)
        },
        worldState = worlds,
        guildsState = guilds,
        onRetry = viewModel::onRetry
    )
}
@Composable
fun GuildsScreen(
    modifier: Modifier = Modifier,
    onSelectWorld:(option: FilterData) -> Unit = {},
    onSelectGuild: (name: String)->Unit = {},
    worldState: ViewModelGuilds.UIStateWords,
    guildsState: ViewModelGuilds.UIStateGuilds,
    onRetry: () -> Unit = {}
){
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
    ) { innerPadding->
        val context = LocalContext.current
        val count = when (guildsState) {
            is ViewModelGuilds.UIStateGuilds.Success -> guildsState.guilds?.active?.count() ?: 0
            else -> 0
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()){
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Guilds",
                        style = MaterialTheme.typography.displayMediumEmphasized,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                }
            }
            stickyHeader {
                when(worldState){
                    is ViewModelGuilds.UIStateWords.Idle->{}
                    is ViewModelGuilds.UIStateWords.Loading -> {
                        CustomLinearWavyProgressIndicator()
                    }
                    is ViewModelGuilds.UIStateWords.Error -> {
                        Toast.makeText(context, "Sorry, worlds cannot be loaded.", Toast.LENGTH_SHORT).show()
                    }
                    else->{}
                }
                val worlds = if (worldState is ViewModelGuilds.UIStateWords.Success) worldState.worlds else null
                val options = worlds?.worlds?.regularWorlds?.mapIndexed { index, world ->
                    FilterData(
                        id = index,
                        text = world.name
                    )
                } ?: emptyList()
                FilterList(
                    modifier = Modifier.fillMaxWidth(),
                    label = "Select world",
                    options = options,
                    onSelectOption = onSelectWorld
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$count Guilds active",
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
            when(guildsState){
                is ViewModelGuilds.UIStateGuilds.Idle -> {
                    item {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                            Text(
                                text = "Select a world to see the guilds",
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
                is ViewModelGuilds.UIStateGuilds.Loading -> {
                    item { Loader() }
                }
                is ViewModelGuilds.UIStateGuilds.Error -> {
                    item {
                        ErrorMessage(
                            onRetry = onRetry
                        )
                    }
                }
                is ViewModelGuilds.UIStateGuilds.Success -> {
                    val guilds = guildsState.guilds?.active ?: emptyList()
                    Log.i("GuildsScreen", "Selected world: ${guilds}")
                    items(guilds){ guild ->
                        GuildCard(
                            modifier = Modifier.padding(vertical = 8.dp).clickable(onClick = { onSelectGuild(guild.name) }),
                            title = guild.name,
                            subtitle = guild.description,
                            icon = guild.logoUrl
                        )
                    }
                }
            }

        }
    }
}



@Composable
fun GuildCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: String,
){
    RounderCardListContent(modifier = modifier) {
         Row(
            Modifier.fillMaxWidth().padding(15.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
             Box(
                 modifier = Modifier
                     .size(44.dp)
                     .background(
                         color = MaterialTheme.colorScheme.primaryContainer,
                         shape = CircleShape
                     ).align(Alignment.CenterVertically),
                 contentAlignment = Alignment.Center
             ) {
                 if (icon.isBlank()) {
                     Icon(
                         imageVector = Icons.Default.ShieldMoon,
                         contentDescription = "Spell Type",
                         tint = MaterialTheme.colorScheme.secondary,
                         modifier = Modifier.size(22.dp)
                     )
                 } else {
                     AsyncImage(
                         model = icon,
                         contentDescription = "$title Logo",
                         modifier = Modifier.size(44.dp)
                     )
                 }
             }
             Column(modifier = Modifier.weight(1f)) {
                 Text(
                     text = title,
                     style = MaterialTheme.typography.titleMedium,
                     color = MaterialTheme.colorScheme.onSurface,
                     maxLines = 1,
                     overflow = TextOverflow.Ellipsis
                 )
                 Text(
                     text = subtitle.ifBlank { "No description available" },
                     style = MaterialTheme.typography.bodyMedium,
                     color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                     maxLines = 2,
                     overflow = TextOverflow.Ellipsis
                 )
             }
             Icon(
                 modifier = Modifier.size(22.dp).align(Alignment.CenterVertically),
                 imageVector = Icons.Default.KeyboardArrowRight,
                 contentDescription = "Guild Info",
                 tint = MaterialTheme.colorScheme.secondary,
             )
        }
    }
}


@Preview(name = "GuildsScreen Light Preview", showBackground = true)
@Composable
fun GuildsScreenPreview(){
    TibiaToolsTheme(darkTheme = false) {
        GuildsScreen(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            onSelectWorld = {},
            onSelectGuild = {},
            worldState = ViewModelGuilds.UIStateWords.Success(
                worlds = WorldsResponse(
                    worlds = WorldsData(
                        regularWorlds = listOf(
                            RegularWorld(name = "Antica", pvpType = "Open PvP"),
                            RegularWorld(name = "Secura", pvpType = "Optional PvP"),
                            RegularWorld(name = "Wintera", pvpType = "Open PvP")
                        )
                    )
                )
            ),
            guildsState = ViewModelGuilds.UIStateGuilds.Success(
                guilds = GuildsData(
                    active = listOf(
                        GuildActive(name = "Stark of Tron", description = "Active community guild in Antica"),
                        GuildActive(name = "Red Rose", description = "Oldest active guild")
                    )
                )
            ),
            onRetry = {}
        )
    }
}

@Preview(name = "GuildsScreen Dark Preview", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun GuildsScreenDarkPreview(){
    TibiaToolsTheme(darkTheme = true) {
        GuildsScreen(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            onSelectWorld = {},
            onSelectGuild = {},
            worldState = ViewModelGuilds.UIStateWords.Success(
                worlds = WorldsResponse(
                    worlds = WorldsData(
                        regularWorlds = listOf(
                            RegularWorld(name = "Antica", pvpType = "Open PvP"),
                            RegularWorld(name = "Secura", pvpType = "Optional PvP"),
                            RegularWorld(name = "Wintera", pvpType = "Open PvP")
                        )
                    )
                )
            ),
            guildsState = ViewModelGuilds.UIStateGuilds.Success(
                guilds = GuildsData(
                    active = listOf(
                        GuildActive(name = "Stark of Tron", description = "Active community guild in Antica"),
                        GuildActive(name = "Red Rose", description = "Oldest active guild")
                    )
                )
            ),
            onRetry = {}
        )
    }
}
