package com.example.TibiaTools.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.YoutubeSearchedFor
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.TibiaTools.presentation.components.MainBottonBar
import com.example.TibiaTools.presentation.components.MainDrawerMenu
import com.example.TibiaTools.presentation.routes.AppRoute
import com.example.TibiaTools.presentation.routes.HomeRoutes
import com.example.TibiaTools.presentation.routes.Options
import com.example.TibiaTools.presentation.screens.AboutScreen
import com.example.TibiaTools.presentation.screens.CreatureProfileScreen
import com.example.TibiaTools.presentation.screens.GuildProfile
import com.example.TibiaTools.presentation.screens.GuildsScreen
import com.example.TibiaTools.presentation.screens.HighScoresScreen
import com.example.TibiaTools.presentation.screens.HomeScreen
import com.example.TibiaTools.presentation.screens.HouseScreen
import com.example.TibiaTools.presentation.screens.HousesScreen
import com.example.TibiaTools.presentation.screens.LibraryScreen
import com.example.TibiaTools.presentation.screens.SearchPlayerScreen
import com.example.TibiaTools.presentation.screens.SpellProfileScreen
import com.example.TibiaTools.presentation.screens.TibiaMapsScreen
import com.example.TibiaTools.presentation.screens.ToolsScreen
import com.example.TibiaTools.presentation.screens.WorldsScreen
import com.example.TibiaTools.utils.ex.back
import com.example.TibiaTools.utils.ex.navigateTo
import kotlinx.coroutines.launch

private val FadeUpEasing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.1f)

private fun fadeInUp(offsetPx: Int): ContentTransform =
    (fadeIn(tween(380, easing = LinearOutSlowInEasing)) +
            slideInVertically(
                animationSpec = tween(380, easing = FadeUpEasing),
                initialOffsetY = { offsetPx },
            )) togetherWith ExitTransition.None

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen() {
    val backStack = rememberNavBackStack(HomeRoutes.Home())
    val expressiveScheme = MotionScheme.expressive()

    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val currentRoute = backStack.toList().lastOrNull() as? AppRoute
    val isVisibleBottonBar = currentRoute?.showBottomBar == true

    MainDrawerMenu(
        drawerState = drawerState,
        gesturesEnabled = isVisibleBottonBar,
        onBlessClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Tools(selectedToolId = 3, showBottomBar = false))
        },
        onSharedExperienceClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Tools(selectedToolId = 1, showBottomBar = false))
        },
        onStaminaClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Tools(selectedToolId = 2, showBottomBar = false))
        },
        onPlayerClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Players(showBottomBar = false))
        },
        onHighScoresClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Ranks(showBottomBar = false))
        },
        onGuildsClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Guilds(showBottomBar = false))
        },
        onHousesClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Houses(showBottomBar = false))
        },
        onWorldsClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Worlds(showBottomBar = false))
        },
        onCreaturesClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Library(selectedTab = "CREATURES", showBottomBar = false))
        },
        onSpellsClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.Library(selectedTab = "SPELLS", showBottomBar = false))
        },
        onMapsClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.TibiaMaps(showBottomBar = false))
        },
        onAboutClick = {
            scope.launch { drawerState.close() }
            backStack.navigateTo(HomeRoutes.About(showBottomBar = false))
        }
    ) {
        Scaffold(
            bottomBar = {
                if (isVisibleBottonBar) {
                    MainBottonBar(
                        onNavigate = { option ->
                            Log.d("Navigation", "OPTIONS: $option")
                            when (option) {
                                Options.HOME.name -> {
                                    backStack.navigateTo(HomeRoutes.Home())
                                }

                                Options.TOOLS.name -> {
                                    backStack.navigateTo(HomeRoutes.Tools(showBottomBar = true))
                                }

                                Options.PLAYERS.name -> {
                                    backStack.navigateTo(HomeRoutes.Players(showBottomBar = true))
                                }

                                Options.RANKS.name -> {
                                    backStack.navigateTo(HomeRoutes.Ranks(showBottomBar = true))
                                }

                                Options.LIBRARY.name -> {
                                    backStack.navigateTo(HomeRoutes.Library(showBottomBar = true))
                                }
                            }
                        }
                    )
                }
            },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "TibiaTools",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            Log.d("Menu", "onClick main menu")
                            scope.launch {
                                if (isVisibleBottonBar){
                                    if (drawerState.isClosed) {
                                        drawerState.open()
                                    } else {
                                        drawerState.close()
                                    }
                                } else {
                                    backStack.back()
                                }
                            }
                        }) {
                            Icon(
                                imageVector = if (isVisibleBottonBar) Icons.Default.Menu else Icons.Default.ArrowBackIosNew,
                                contentDescription = "Menu"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { backStack.navigateTo(HomeRoutes.Players(showBottomBar = false)) }) {
                            Icon(
                                imageVector = Icons.Default.YoutubeSearchedFor,
                                contentDescription = "Search"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            val offsetPx = with(LocalDensity.current) { 18.dp.roundToPx() }

            NavDisplay(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryProvider = { keyScreen ->
                    when (keyScreen) {
                        is HomeRoutes.Home -> NavEntry(keyScreen) {
                            HomeScreen(
                                modifier = Modifier.fillMaxSize(),
                                onMenuClick = { },
                                onSearchClick = { },
                                onWorldsClick = {
                                    backStack.navigateTo(HomeRoutes.Worlds(showBottomBar = false))
                                },
                                onToolClick = { tool ->
                                    val selectedToolId = when (tool) {
                                        "exp_share" -> 1
                                        "stamina" -> 2
                                        "blessing" -> 3
                                        else -> 1
                                    }
                                    backStack.navigateTo(HomeRoutes.Tools(selectedToolId = selectedToolId, showBottomBar = false))
                                },
                                onNewsClick = { }
                            )
                        }
                        is HomeRoutes.Tools -> NavEntry(keyScreen) {
                            ToolsScreen(
                                modifier = Modifier.fillMaxSize(),
                                selectedToolId = keyScreen.selectedToolId,
                                onBackClick = { backStack.back() }
                            )
                        }
                        is HomeRoutes.Players -> NavEntry(keyScreen) {
                            SearchPlayerScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                characterName = keyScreen.characterName,
                            )
                        }
                        is HomeRoutes.Ranks -> NavEntry(keyScreen) {
                            HighScoresScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                            )
                        }
                        is HomeRoutes.Library -> NavEntry(keyScreen) {
                            LibraryScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                initialTabName = keyScreen.selectedTab,
                                onSpell = {
                                    backStack.navigateTo(HomeRoutes.SpellProfile(spellId = it))
                                },
                                onCreature = {
                                    backStack.navigateTo(HomeRoutes.CreatureProfile(name = it))
                                }
                            )
                        }

                        is HomeRoutes.SpellProfile -> NavEntry(keyScreen) {
                            SpellProfileScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                id = keyScreen.spellId,
                            )
                        }

                        is HomeRoutes.CreatureProfile -> NavEntry(keyScreen){
                            CreatureProfileScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                race = keyScreen.name
                            )
                        }
                        is HomeRoutes.Guilds-> NavEntry(keyScreen){
                            GuildsScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                onSelectGuild = {
                                    backStack.navigateTo(HomeRoutes.Guild(showBottomBar = false, guildName = it))
                                }
                            )
                        }
                        is HomeRoutes.Guild-> NavEntry(keyScreen){
                            GuildProfile(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                guildName = keyScreen.guildName,
                                onCharacter = {
                                    backStack.navigateTo(HomeRoutes.Players(characterName = it, showBottomBar = false))
                                }
                            )
                        }
                        is HomeRoutes.Houses -> NavEntry(keyScreen) {
                            HousesScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                onSelectHouse = { house, world ->
                                    backStack.navigateTo(
                                        HomeRoutes.HouseProfile(
                                            showBottomBar = false,
                                            houseId = house.houseId,
                                            world = world
                                        )
                                    )
                                }
                            )
                        }
                        is HomeRoutes.HouseProfile-> NavEntry(keyScreen) {
                            HouseScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                world =  keyScreen.world,
                                houseId = keyScreen.houseId.toString(),
                                onCharacterClick = { characterName ->
                                    backStack.navigateTo(HomeRoutes.Players(characterName = characterName, showBottomBar = false))
                                }
                            )
                        }
                        is HomeRoutes.About -> NavEntry(keyScreen) {
                            AboutScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                            )
                        }
                        is HomeRoutes.TibiaMaps -> NavEntry(keyScreen) {
                            TibiaMapsScreen(
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is HomeRoutes.Worlds -> NavEntry(keyScreen) {
                            WorldsScreen(
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> error("Unknown screen: $keyScreen")
                    }
                },
                transitionSpec = { fadeInUp(offsetPx) },
                popTransitionSpec = { fadeInUp(offsetPx) },
                predictivePopTransitionSpec = {
                    EnterTransition.None togetherWith
                            (fadeOut() + slideOutVertically(targetOffsetY = { offsetPx }))
                },
            )
        }
    }
}
