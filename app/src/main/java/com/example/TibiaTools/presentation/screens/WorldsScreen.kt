package com.example.TibiaTools.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.TibiaTools.domain.model.RegularWorld
import com.example.TibiaTools.domain.model.WorldsData
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.components.RounderCardListContent
import com.example.TibiaTools.presentation.components.SearchTextField
import com.example.TibiaTools.presentation.components.SingleChipSelector
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelWorlds
import org.koin.androidx.compose.koinViewModel

@Composable
fun WorldsScreen(
    modifier: Modifier = Modifier,
    viewModel: ViewModelWorlds = koinViewModel()
) {
    val worldsState by viewModel.worldsState.collectAsStateWithLifecycle()

    WorldsScreenContent(
        modifier = modifier,
        worldsState = worldsState,
        onRetry = { viewModel.loadWorlds() }
    )
}

@Composable
fun WorldsScreenContent(
    modifier: Modifier = Modifier,
    worldsState: ViewModelWorlds.UIWorldsState,
    onRetry: () -> Unit = {}
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPvp by rememberSaveable { mutableStateOf("All") }

    val pvpOptions = listOf("All", "Open PvP", "Optional PvP", "Retro Open PvP", "Hardcore PvP", "Retro Hardcore PvP")

    val allWorlds = remember(worldsState) {
        (worldsState as? ViewModelWorlds.UIWorldsState.Success)?.worldsData?.regularWorlds?.sorted() ?: emptyList()
    }
    val filteredWorlds = remember(allWorlds, searchQuery, selectedPvp) {
        allWorlds.filter { world ->
            val matchesSearch = searchQuery.isBlank() ||
                    world.name.contains(searchQuery, ignoreCase = true) ||
                    world.location.contains(searchQuery, ignoreCase = true)

            val matchesPvp = selectedPvp == "All" ||
                    world.pvpType.equals(selectedPvp, ignoreCase = true) ||
                    world.pvpType.contains(selectedPvp, ignoreCase = true)

            matchesSearch && matchesPvp
        }
    }
    val maxPlayers = remember(filteredWorlds) {
        filteredWorlds.maxOfOrNull { it.playersOnline }?.coerceAtLeast(1) ?: 1000
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Worlds",
                    style = MaterialTheme.typography.displayLargeEmphasized,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            stickyHeader {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(vertical = 4.dp)
                ) {
                    SearchTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        label = "Filter worlds",
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Icon"
                            )
                        }
                    )

                    SingleChipSelector(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        options = pvpOptions,
                        onClick = { selectedPvp = it }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            when (worldsState) {
                is ViewModelWorlds.UIWorldsState.Loading -> {
                    item {
                        Loader()
                    }
                }

                is ViewModelWorlds.UIWorldsState.Error -> {
                    item {
                        ErrorMessage(
                            modifier = Modifier.fillMaxWidth(),
                            message = "Could not load worlds list.",
                            onRetry = onRetry
                        )
                    }
                }

                is ViewModelWorlds.UIWorldsState.Success -> {
                    itemsIndexed(
                        items = filteredWorlds,
                        key = { index: Int, item: RegularWorld -> "${item.name}_$index" }
                    ) { index: Int, world: RegularWorld ->
                        RounderCardListContent(
                            index = index,
                            lasIndex = filteredWorlds.lastIndex,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {
                            WorldCardItem(
                                world = world,
                                maxPlayers = maxPlayers,
                                showDivider = index < filteredWorlds.lastIndex
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                is ViewModelWorlds.UIWorldsState.Idle -> {}
            }
        }
    }
}

@Composable
fun WorldCardItem(
    modifier: Modifier = Modifier,
    world: RegularWorld,
    maxPlayers: Int,
    showDivider: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Top row: Green dot + World Name & Player count
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(
                            color = if (world.status.equals("online", ignoreCase = true) || world.playersOnline > 0) {
                                Color(0xFF3FB872)
                            } else {
                                Color(0xFF7A838A)
                            },
                            shape = CircleShape
                        )
                )

                Text(
                    text = world.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = world.playersOnline.toString(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Middle row: Load progress bar
        val progress = (world.playersOnline.toFloat() / maxPlayers.toFloat()).coerceIn(0.01f, 1.0f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = CircleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom row: PvP Type · Location + BattlEye shield icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${world.pvpType}  ·  ${world.location}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (world.isBattleyeProtected) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "BattlEye Protected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }

    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        )
    }
}

@Preview(name = "Worlds Screen Preview Dark", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun WorldsScreenPreviewDark() {
    TibiaToolsTheme(darkTheme = true) {
        WorldsScreenContent(
            worldsState = ViewModelWorlds.UIWorldsState.Success(
                worldsData = WorldsData(
                    regularWorlds = listOf(
                        RegularWorld(
                            name = "Secura",
                            status = "online",
                            playersOnline = 893,
                            location = "Europe",
                            pvpType = "Optional PvP",
                            isBattleyeProtected = true
                        ),
                        RegularWorld(
                            name = "Antica",
                            status = "online",
                            playersOnline = 865,
                            location = "Europe",
                            pvpType = "Open PvP",
                            isBattleyeProtected = true
                        ),
                        RegularWorld(
                            name = "Nevia",
                            status = "online",
                            playersOnline = 615,
                            location = "Europe",
                            pvpType = "Optional PvP",
                            isBattleyeProtected = true
                        ),
                        RegularWorld(
                            name = "Celesta",
                            status = "online",
                            playersOnline = 504,
                            location = "Europe",
                            pvpType = "Optional PvP",
                            isBattleyeProtected = true
                        ),
                        RegularWorld(
                            name = "Ustebra",
                            status = "online",
                            playersOnline = 444,
                            location = "South America",
                            pvpType = "Optional PvP",
                            isBattleyeProtected = true
                        )
                    )
                )
            )
        )
    }
}
