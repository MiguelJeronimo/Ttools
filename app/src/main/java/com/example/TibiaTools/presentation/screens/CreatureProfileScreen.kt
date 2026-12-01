package com.example.TibiaTools.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.TibiaTools.domain.model.CreatureDetail
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelCreature
import org.koin.androidx.compose.koinViewModel

@Composable
fun CreatureProfileScreen(
    modifier: Modifier = Modifier,
    race: String,
    viewModel: ViewModelCreature = koinViewModel()
){
    LaunchedEffect(race) {
        viewModel.setCreature(creatureRace = race)
    }
    val state = viewModel.creature.collectAsStateWithLifecycle()
    CreatureProfileScreen(
        modifier = modifier,
        state = state.value
    )
}

data class CreatureFeature(
    val text: String,
    val icon: ImageVector,
    val isTrue: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatureProfileScreen(
    modifier: Modifier = Modifier,
    state: ViewModelCreature.UIState
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
    ) { innerPadding ->
        when(val data = state) {
            is ViewModelCreature.UIState.Idle -> {}
            is ViewModelCreature.UIState.Loader -> {
                Loader()
            }
            is ViewModelCreature.UIState.Error -> {
                ErrorMessage(
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                )
            }
            is ViewModelCreature.UIState.Success -> {
                val creature = data.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Título de la criatura
                    Text(
                        text = creature?.name ?: "Angry Sugar Fairies",
                        style = MaterialTheme.typography.displayMediumEmphasized.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Tarjeta principal con la imagen y el comportamiento/descripción
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Círculo contenedor para la imagen de la criatura
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = creature?.imageUrl.takeIf { !it.isNullOrBlank() } ?: "https://static.tibia.com/images/library/angrysugarfairy.gif",
                                    contentDescription = creature?.name ?: "Creature Image",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                )
                            }

                            // Texto de comportamiento
                            Text(
                                text = creature?.behaviour.takeIf { !it.isNullOrBlank() }
                                    ?: "They cannot be paralysed. Moreover, they are strong against death, energy, holy and ice damage. On the other hand, they are weak against earth and fire damage. These creatures can neither be summoned nor convinced. In addition, they are able to sense invisible creatures.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Cuadrícula de estadísticas (Hit Points, Experience, Summon, Convince)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CreatureStatCard(
                                modifier = Modifier.weight(1f),
                                label = "HIT POINTS",
                                value = creature?.hitpoints.takeIf { !it.isNullOrBlank() } ?: "3,000",
                                icon = Icons.Default.Favorite,
                                iconTint = MaterialTheme.colorScheme.error
                            )
                            CreatureStatCard(
                                modifier = Modifier.weight(1f),
                                label = "EXPERIENCE",
                                value = creature?.experiencePoints.takeIf { !it.isNullOrBlank() } ?: "3,100",
                                icon = Icons.Default.Star,
                                iconTint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CreatureStatCard(
                                modifier = Modifier.weight(1f),
                                label = "SUMMON",
                                value = if (creature?.beSummoned == true) "${creature.summonedMana} mana points" else "No",
                                icon = Icons.Default.Pets,
                                iconTint = MaterialTheme.colorScheme.tertiary
                            )
                            CreatureStatCard(
                                modifier = Modifier.weight(1f),
                                label = "CONVINCE",
                                value = if (creature?.beConvinced == true) "Yes" else "No",
                                icon = Icons.Default.Handshake,
                                iconTint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    // FlowRow de características booleanas (be_paralysed, see_invisible, is_lootable, etc.)
                    val features = listOf(
                        CreatureFeature(
                            text = if (creature?.seeInvisible == true) "Can see invisible" else "Can't see invisible",
                            icon = if (creature?.seeInvisible == true) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            isTrue = creature?.seeInvisible == true
                        ),
                        CreatureFeature(
                            text = if (creature?.beParalysed == true) "Paralysable" else "Can't be paralysed",
                            icon = if (creature?.beParalysed == true) Icons.Default.PanTool else Icons.Default.PanTool,
                            isTrue = creature?.beParalysed == true
                        ),
                        CreatureFeature(
                            text = if (creature?.isLootable == true) "Lootable" else "Not lootable",
                            icon = Icons.Default.CardGiftcard,
                            isTrue = creature?.isLootable == true
                        )
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        features.forEach { feature ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = feature.icon,
                                        contentDescription = feature.text,
                                        tint = if (feature.isTrue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = feature.text,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Weak to (Débil a)
                    val weaknesses = creature?.weakness.takeIf { !it.isNullOrEmpty() } ?: listOf("Earth", "Fire")
                    if (weaknesses.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Weak to",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                weaknesses.forEach { weakness ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.error
                                    ) {
                                        Text(
                                            text = weakness,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onError
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Strong against (Fuerte contra)
                    val strongs = creature?.strong.takeIf { !it.isNullOrEmpty() } ?: listOf("Death", "Energy", "Holy", "Ice")
                    if (strongs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Strong against",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                strongs.forEach { strong ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ) {
                                        Text(
                                            text = strong,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Loot (Botín)
                    val loots = creature?.lootList.takeIf { !it.isNullOrEmpty() } ?: listOf("platinum coins")
                    if (loots.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Loot",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                loots.forEach { loot ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ) {
                                        Text(
                                            text = loot,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Descripción / Lore
                    val description = creature?.description.takeIf { !it.isNullOrBlank() }
                        ?: "Sugar fairies are delicate creatures consisting of sugar crystals, wearing colourful dresses made of marzipan and spun candy floss. They are seen as benevolent but prankful, bringing small amounts of delight to those who seek them out. Sugar fairies are typically a peaceful type of creature, preferring to spread positivity and joy around them."

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun CreatureStatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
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

@Preview(name = "CreatureProfile Light Preview", showBackground = true)
@Composable
fun CreatureProfileScreenPreview() {
    TibiaToolsTheme(darkTheme = false) {
        CreatureProfileScreen(
            modifier = Modifier.fillMaxSize(),
            state = ViewModelCreature.UIState.Success(
                data = CreatureDetail(
                    name = "Angry Sugar Fairies",
                    imageUrl = "https://static.tibia.com/images/library/angrysugarfairy.gif",
                    behaviour = "They cannot be paralysed. Moreover, they are strong against death, energy, holy and ice damage. On the other hand, they are weak against earth and fire damage.",
                    hitpoints = "3,000",
                    experiencePoints = "3,100",
                    seeInvisible = true,
                    beParalysed = false,
                    isLootable = true,
                    beSummoned = false,
                    beConvinced = false,
                    weakness = listOf("Earth", "Fire"),
                    strong = listOf("Death", "Energy", "Holy", "Ice"),
                    lootList = listOf("platinum coins"),
                    description = "Sugar fairies are delicate creatures consisting of sugar crystals, wearing colourful dresses made of marzipan and spun candy floss."
                )
            )
        )
    }
}

@Preview(name = "CreatureProfile Dark Preview", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun CreatureProfileScreenDarkPreview() {
    TibiaToolsTheme(darkTheme = true) {
        CreatureProfileScreen(
            modifier = Modifier.fillMaxSize(),
            state = ViewModelCreature.UIState.Success(
                data = CreatureDetail(
                    name = "Angry Sugar Fairies",
                    imageUrl = "https://static.tibia.com/images/library/angrysugarfairy.gif",
                    behaviour = "They cannot be paralysed. Moreover, they are strong against death, energy, holy and ice damage. On the other hand, they are weak against earth and fire damage.",
                    hitpoints = "3,000",
                    experiencePoints = "3,100",
                    seeInvisible = true,
                    beParalysed = false,
                    isLootable = true,
                    beSummoned = false,
                    beConvinced = false,
                    weakness = listOf("Earth", "Fire"),
                    strong = listOf("Death", "Energy", "Holy", "Ice"),
                    lootList = listOf("platinum coins"),
                    description = "Sugar fairies are delicate creatures consisting of sugar crystals, wearing colourful dresses made of marzipan and spun candy floss."
                )
            )
        )
    }
}
