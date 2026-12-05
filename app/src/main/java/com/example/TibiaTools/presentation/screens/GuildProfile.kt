package com.example.TibiaTools.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.TibiaTools.domain.model.GuildDetail
import com.example.TibiaTools.domain.model.GuildMember
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.components.RounderCardListContent
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelGuildInformation
import org.koin.androidx.compose.koinViewModel


@Composable
fun GuildProfile(
    modifier: Modifier = Modifier,
    viewModel: ViewModelGuildInformation = koinViewModel(),
    guildName: String = "Abeyance",
    onCharacter: (name: String) -> Unit
){
    LaunchedEffect(guildName) {
        viewModel.setGuild(guildName)
    }
    val guildInfo by viewModel.guild.collectAsStateWithLifecycle()
    GuildProfile(
        modifier = modifier,
        guildState = guildInfo,
        onCharacter = onCharacter
    )
}


@Composable
fun GuildProfile(
    modifier: Modifier = Modifier,
    guildState: ViewModelGuildInformation.UIStateGuild,
    onCharacter: (name:String)-> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                vertical = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            when (guildState) {
                is ViewModelGuildInformation.UIStateGuild.Idle -> {}
                is ViewModelGuildInformation.UIStateGuild.Loading -> {
                    item { Loader() }
                }
                is ViewModelGuildInformation.UIStateGuild.Error -> {
                    item {
                        ErrorMessage(
                            onRetry = {  }
                        )
                    }
                }
                is ViewModelGuildInformation.UIStateGuild.Success -> {
                    val guild = guildState.guilds
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Nombre de la Guild
                        Text(
                            text = guild?.name?: "",
                            style = MaterialTheme.typography.displayMediumEmphasized.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tarjeta principal de información de la Guild
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!guild?.logoUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = guild.logoUrl,
                                            contentDescription = guild.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = "Guild Logo",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val worldText = guild?.world.takeIf { !it.isNullOrBlank() } ?: "Antica"
                                    val foundedText =
                                        guild?.founded.takeIf { !it.isNullOrBlank() } ?: "Sep 26, 2025"
                                    Text(
                                        text = "$worldText · Founded $foundedText",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = guild?.description.takeIf { !it.isNullOrBlank() }
                                            ?: "Abeyance is a Sorcerer-only guild recruiting players level 50 and above. Characters must not be bought or...",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Chips de estado (At war, Applications open)
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (guild?.inWar == true || guild == null) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.error
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Whatshot,
                                            contentDescription = "At war",
                                            tint = MaterialTheme.colorScheme.onError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "At war",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onError
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GroupAdd,
                                        contentDescription = "Applications open",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Applications open",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tarjetas de estadísticas (Members y Online Now)
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GuildStatCard(
                                    modifier = Modifier.weight(1f),
                                    label = "MEMBERS",
                                    value = guild?.membersTotal?.toString()
                                        ?: "${guild?.members?.size ?: 6}"
                                )
                                GuildStatCard(
                                    modifier = Modifier.weight(1f),
                                    label = "ONLINE NOW",
                                    value = guild?.playersOnline?.toString() ?: "${
                                        guild?.members?.count {
                                            it.status.equals(
                                                "online",
                                                true
                                            )
                                        } ?: 1
                                    }"
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    val members = guild?.members.takeIf { !it.isNullOrEmpty() } ?: listOf(
                        GuildMember(name = "Grithn", level = "801", vocation = "MS", status = "online", rank = "Leader", title = "Sirius"),
                        GuildMember(name = "Integra Fairbrook Wingate", level = "429", vocation = "MS", status = "offline", rank = "Member", title = "Vega"),
                        GuildMember(name = "Gosia gosposia", level = "63", vocation = "MS", status = "offline", rank = "Member", title = "Altair")
                    )
                    itemsIndexed(members) { index, member ->
                        val isLast = index == members.lastIndex
                        RounderCardListContent(
                            index = index,
                            lasIndex = members.lastIndex,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp).clickable(onClick = { onCharacter(member.name)}),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Indicador de estado online (verde) / offline (gris)
                                val isOnline =
                                    member.status.equals("online", true) || member.name == "Grithn"
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color = if (isOnline) Color(0xFF4CAF50) else Color(
                                                0xFF757575
                                            ),
                                            shape = CircleShape
                                        )
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Lv ${member.level} · ${member.vocation}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }

                                if (member.title.isNotBlank()) {

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ) {
                                        Text(
                                            text = member.title,
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            val first = index == 0
                            if (!first) {
                                HorizontalDivider()
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

            }

        }
    }
}

@Composable
fun GuildStatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(name = "GuildProfile Light Preview", showBackground = true)
@Composable
fun GuildProfilePreview() {
    TibiaToolsTheme(darkTheme = false) {
        GuildProfile(
            modifier = Modifier.fillMaxSize(),
            guildState = ViewModelGuildInformation.UIStateGuild.Success(
                guilds = GuildDetail(
                    name = "Abeyance",
                    world = "Antica",
                    founded = "Sep 26, 2025",
                    description = "Abeyance is a Sorcerer-only guild recruiting players level 50 and above.",
                    membersTotal = 3,
                    playersOnline = 1,
                    members = listOf(
                        GuildMember(name = "Grithn", level = "801", vocation = "MS", status = "online", rank = "Leader", title = "Sirius"),
                        GuildMember(name = "Integra Fairbrook Wingate", level = "429", vocation = "MS", status = "offline", rank = "Member", title = "Vega")
                    )
                )
            )
        )
    }
}

@Preview(name = "GuildProfile Dark Preview", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun GuildProfileDarkPreview() {
    TibiaToolsTheme(darkTheme = true) {
        GuildProfile(
            modifier = Modifier.fillMaxSize(),
            guildState = ViewModelGuildInformation.UIStateGuild.Success(
                guilds = GuildDetail(
                    name = "Abeyance",
                    world = "Antica",
                    founded = "Sep 26, 2025",
                    description = "Abeyance is a Sorcerer-only guild recruiting players level 50 and above.",
                    membersTotal = 3,
                    playersOnline = 1,
                    members = listOf(
                        GuildMember(name = "Grithn", level = "801", vocation = "MS", status = "online", rank = "Leader", title = "Sirius"),
                        GuildMember(name = "Integra Fairbrook Wingate", level = "429", vocation = "MS", status = "offline", rank = "Member", title = "Vega")
                    )
                )
            )
        )
    }
}
