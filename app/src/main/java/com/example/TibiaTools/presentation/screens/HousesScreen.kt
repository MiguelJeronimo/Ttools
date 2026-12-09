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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.TibiaTools.domain.model.HouseListItem
import com.example.TibiaTools.presentation.components.CustomLinearWavyProgressIndicator
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.components.FilterData
import com.example.TibiaTools.presentation.components.FilterList
import com.example.TibiaTools.presentation.components.Loader
import com.example.TibiaTools.presentation.components.RounderCardListContent
import com.example.TibiaTools.presentation.components.SingleChipSelector
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme
import com.example.TibiaTools.presentation.viewmodel.ViewModelHouses
import com.example.TibiaTools.utils.RawResourceReader
import com.example.TibiaTools.utils.ex.toShortMoneyFormater
import com.example.ttools.R
import org.koin.androidx.compose.koinViewModel


@Composable
fun HousesScreen(
    modifier: Modifier = Modifier,
    viewmodel: ViewModelHouses = koinViewModel(),
    onSelectHouse: (house: HouseListItem, world:String) -> Unit = {_,_->}
){
    val context = LocalContext.current
    val worlds = viewmodel.worlds.collectAsStateWithLifecycle()
    val houses = viewmodel.houses.collectAsStateWithLifecycle()

    val towns = RawResourceReader.readLines(context.resources.openRawResource(R.raw.data))

    val worldsState = rememberSaveable { mutableStateOf("") }
    val townsState = remember { mutableStateOf("") }

    HousesScreen(
        modifier = modifier,
        worlds = worlds.value,
        houses = houses.value,
        towns = towns,
        onSelectHouse = {
            Log.i("HousesScreen", "Selected house: ${it.name} in world: ${worldsState.value}")
            onSelectHouse(it, worldsState.value)
        },
        onSelectWorld = {
            viewmodel.setWorlds(it.text)
            worldsState.value = it.text
        },
        onSelectTown = {
            viewmodel.setTown(it)
            townsState.value = it
        },
        onRetry = {
            if (worldsState.value.isNotEmpty() && townsState.value.isNotEmpty()) {
                viewmodel.setWorlds(worldsState.value)
                viewmodel.setTown(townsState.value)
            }
        }
    )
}

@Composable
fun HousesScreen(
    modifier: Modifier = Modifier,
    worlds: ViewModelHouses.UIWorlds,
    houses: ViewModelHouses.UIHouses,
    towns: List<String> = emptyList(),
    onSelectWorld: (world:  FilterData) -> Unit = {},
    onSelectHouse: (house: HouseListItem) -> Unit = {},
    onSelectTown: (town: String) -> Unit = {},
    onRetry: () -> Unit = {}
){
    val context = LocalContext.current
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(
            left = 0.dp,
            right = 0.dp,
            top = 0.dp,
            bottom = 0.dp
        ),
    ) {innerPadding->
        LazyColumn(
            modifier = Modifier.padding(innerPadding)
        ) {
            item{
                Column(modifier = Modifier.fillMaxWidth()){
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Houses",
                        style = MaterialTheme.typography.displayMediumEmphasized,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                }
            }
            stickyHeader {
                when(worlds){
                    is ViewModelHouses.UIWorlds.Idle->{}
                    is ViewModelHouses.UIWorlds.Loading -> {
                        CustomLinearWavyProgressIndicator()
                    }
                    is ViewModelHouses.UIWorlds.Error -> {
                        Toast.makeText(context, "Sorry, worlds cannot be loaded.", Toast.LENGTH_SHORT).show()
                    }
                    else->{}
                }
                val worlds = if (worlds is ViewModelHouses.UIWorlds.Success) worlds.worlds else null
                val options = worlds?.mapIndexed { index, world ->
                    FilterData(
                        id = index,
                        text = world
                    )
                } ?: emptyList()
                Column(modifier = Modifier.fillMaxWidth()) {
                    FilterList(
                        modifier = Modifier.fillMaxWidth(),
                        label = "Select world",
                        options = options,
                        onSelectOption = onSelectWorld
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SingleChipSelector(
                        modifier = Modifier.fillMaxWidth(),
                        options = towns,
                        onClick = onSelectTown
                    )
                }
            }
            when(houses){
                is ViewModelHouses.UIHouses.Idle -> {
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
                is ViewModelHouses.UIHouses.Loading -> {item { Loader() }}
                is ViewModelHouses.UIHouses.Error -> {
                    item {
                        ErrorMessage(
                            onRetry = onRetry
                        )
                    }
                }
                is ViewModelHouses.UIHouses.Success -> {
                    val houses = houses.houses?.houseList?:emptyList()
                    items(items = houses){
                        HouseCard(
                            modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                                .clickable(
                                    onClick = {
                                        onSelectHouse(it)
                                    }
                                ),
                            house = it
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HouseCard(
    modifier: Modifier = Modifier,
    house: HouseListItem
){
    RounderCardListContent(modifier = modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(15.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    )
                    .align(Alignment.CenterVertically),
                contentAlignment = Alignment.Center
            ) {
                    Icon(
                        imageVector = Icons.Default.Warehouse,
                        contentDescription = "Spell Type",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = house.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${house.size} sqm · ${house.rent.toString().toShortMoneyFormater()} gp/month".ifBlank { "No description available" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                modifier = Modifier.align(Alignment.CenterVertically),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest
            ) {
                Text(
                    text = if (house.isRented) "Rented" else "Available",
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
}

@Preview(showBackground = true)
@Composable
fun HousesScreenPreview() {
    TibiaToolsTheme(darkTheme = true) {
        HousesScreen()
    }
}