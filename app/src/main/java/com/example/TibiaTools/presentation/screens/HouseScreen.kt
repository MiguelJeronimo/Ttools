package com.example.TibiaTools.presentation.screens

import android.util.Log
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SquareFoot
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
import com.example.TibiaTools.domain.model.HouseDetail
import com.example.TibiaTools.domain.model.HouseRental
import com.example.TibiaTools.domain.model.HouseStatus
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelHouseInformation
import com.example.TibiaTools.utils.ex.toShortMoneyFormater
import org.koin.androidx.compose.koinViewModel


@Composable
fun HouseScreen(
    modifier: Modifier = Modifier,
    world: String? = null,
    houseId: String? = null,
    viewModel: ViewModelHouseInformation = koinViewModel(),
    onCharacterClick: (characterName: String) -> Unit = {}
){
    LaunchedEffect(world, houseId) {
        viewModel.setHouse(world?:"", houseId?: "")
    }
    val state = viewModel.house.collectAsStateWithLifecycle()
    HouseScreen(
        modifier = modifier,
        state = state.value,
        onRetry = {
            viewModel.setHouse(world?:"", houseId?: "")
        },
        onCharacterClick = onCharacterClick
    )
}


@Composable
fun HouseScreen(
    modifier: Modifier = Modifier,
    state: ViewModelHouseInformation.UIStateHouse,
    onRetry: () -> Unit = {},
    onCharacterClick: (characterName: String) -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            when(state){
                is ViewModelHouseInformation.UIStateHouse.Idle->{}
                is ViewModelHouseInformation.UIStateHouse.Loading->{Loader()}
                is ViewModelHouseInformation.UIStateHouse.Error->{
                    ErrorMessage(
                        onRetry = onRetry
                    )
                }
                is ViewModelHouseInformation.UIStateHouse.Success-> {
                    Log.i("HousesScreen", "STATE: $state")
                    val house = state.house
                    Text(
                        text = house?.name.takeIf { !it.isNullOrBlank() } ?: "Castle Shop 1",
                        style = MaterialTheme.typography.displayMediumEmphasized.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Tarjeta del Mapa con la imagen y el badge de Rented
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Badge de Estado (Rented)
                            Box(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AsyncImage(
                                    model = house?.img.takeIf { !it.isNullOrBlank() } ?: "https://static.tibia.com/images/library/map_placeholder.png",
                                    contentDescription = house?.name ?: "House Map",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().align(Alignment.Center)
                                )
                                Surface(
                                    modifier = Modifier.padding(16.dp).align(Alignment.TopStart),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Key,
                                            contentDescription = "Rented",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (house?.status?.isRented == true) "Rented" else "Available",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Pie de tarjeta con el Mundo y la Ciudad
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = "World",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = house?.world.takeIf { !it.isNullOrBlank() } ?: "Antica",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationCity,
                                        contentDescription = "Town",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = house?.town.takeIf { !it.isNullOrBlank() } ?: "Edron",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }

                    // Cuadrícula de estadísticas de la casa (2x2)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HouseStatCard(
                                modifier = Modifier.weight(1f),
                                label = "Type",
                                value = house?.type.takeIf { !it.isNullOrBlank() } ?: "House",
                                icon = Icons.Default.Home,
                                iconTint = MaterialTheme.colorScheme.primary
                            )
                            HouseStatCard(
                                modifier = Modifier.weight(1f),
                                label = "Beds",
                                value = house?.beds?.toString() ?: "1",
                                icon = Icons.Default.Bed,
                                iconTint = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HouseStatCard(
                                modifier = Modifier.weight(1f),
                                label = "Size (sqm)",
                                value = house?.size?.toString() ?: "42",
                                icon = Icons.Default.SquareFoot,
                                iconTint = MaterialTheme.colorScheme.tertiary
                            )
                            HouseStatCard(
                                modifier = Modifier.weight(1f),
                                label = "Rent / month",
                                value = "${house?.rent?.toString()?.toShortMoneyFormater() ?: "400k"} gp",
                                icon = Icons.Default.AccountBalanceWallet,
                                iconTint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Sección del Propietario (Owner)
                    val rental = house?.rental
                    val ownerName = rental?.owner
                    if (ownerName != null){
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Owner",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth().clickable(
                                        onClick = {
                                            Log.i("HousesScreen", "Rental: $rental")
                                            onCharacterClick(ownerName)
                                        }
                                    ),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ownerName.take(1).uppercase(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ownerName,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = rental.paidUntil.takeIf { !it.isNullOrBlank() } ?: "Paid until Dec 30, 2026",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = 13.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Owner Info",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                                    Text(
                                        text = if (house.status?.isRented == true) "This house is currently rented." else "This house is currently available.",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun HouseStatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color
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
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = iconTint.copy(alpha = 0.2f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(name = "HouseScreen Light Preview", showBackground = true)
@Composable
fun HouseScreenPreview() {
    TibiaToolsTheme(darkTheme = false) {
        HouseScreen(
            modifier = Modifier.fillMaxSize(),
            state = ViewModelHouseInformation.UIStateHouse.Success(
                house = HouseDetail(
                    name = "Castle Shop 1",
                    world = "Antica",
                    town = "Edron",
                    type = "House",
                    img = "https://static.tibia.com/images/houses/house_35001.png",
                    beds = 1,
                    size = 42,
                    rent = 400000,
                    status = HouseStatus(isRented = true),
                    rental = HouseRental(owner = "Dakalistys", paidUntil = "Paid until Dec 30, 2026")
                )
            )
        )
    }
}

@Preview(name = "HouseScreen Dark Preview", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HouseScreenDarkPreview() {
    TibiaToolsTheme(darkTheme = true) {
        HouseScreen(
            modifier = Modifier.fillMaxSize(),
            state = ViewModelHouseInformation.UIStateHouse.Success(
                house = HouseDetail(
                    name = "Castle Shop 1",
                    world = "Antica",
                    img = "https://static.tibia.com/images/houses/house_35001.png",
                    town = "Edron",
                    type = "House",
                    beds = 1,
                    size = 42,
                    rent = 400000,
                    status = HouseStatus(isRented = true),
                    rental = HouseRental(owner = "Dakalistys", paidUntil = "Paid until Dec 30, 2026")
                )
            )
        )
    }
}
