package com.example.TibiaTools.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme

data class FilterData(
 val id: Int,
 val text: String,
 val type: String? = null
)

@Composable
fun FilterList(
    modifier: Modifier = Modifier,
    label: String = "Filter",
    options: List<FilterData> = emptyList(),
    onSelectOption: (option: FilterData) -> Unit = {}
){
    var expanded by remember { mutableStateOf(false) }
    var selectedText by rememberSaveable { mutableStateOf("") }

    val rotationState by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "Arrow Rotation"
    )

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedText,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(text = label) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown Arrow",
                        modifier = Modifier.rotate(rotationState)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        DropdownMenu(
            modifier = Modifier.fillMaxWidth(),
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${option.text}${option.type?.let { " - $it" } ?: ""}"
                        )
                    },
                    onClick = {
                        selectedText = "${option.text}${option.type?.let { " - $it" } ?: ""}"
                        onSelectOption(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(name = "FilterList Light Preview", showBackground = true)
@Composable
fun FilterListPreview() {
    TibiaToolsTheme(darkTheme = false) {
        FilterList(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            label = "Category",
            options = listOf(
                FilterData(id = 1, text = "2024"),
                FilterData(id = 2, text = "2025"),
                FilterData(id = 3, text = "2026")
            )
        )
    }
}

@Preview(name = "FilterList Dark Preview", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun FilterListDarkPreview() {
    TibiaToolsTheme(darkTheme = true) {
        FilterList(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            label = "Category",
            options = listOf(
                FilterData(id = 1, text = "2024"),
                FilterData(id = 2, text = "2025"),
                FilterData(id = 3, text = "2026")
            )
        )
    }
}
