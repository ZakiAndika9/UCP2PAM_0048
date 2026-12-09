package com.example.ucp2pam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ucp2pam.R

@Composable
internal fun CatalogScreen(
    state: TernakUiState, onRefresh: () -> Unit, onLogout: () -> Unit,
    onAdd: () -> Unit, onDetail: (Int) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("all") }
    val animals = state.animals.filter {
        (it.nama.contains(query, true) || it.jenis.contains(query, true)) &&
            (filter == "all" || it.status == filter)
    }
    val gap = dimensionResource(R.dimen.spacing_medium)
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    if (confirmLogout) {
        AlertDialog(onDismissRequest = { confirmLogout = false },
            icon = { Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_logout), null,
                tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(R.string.logout_title)) },
            text = { Text(stringResource(R.string.logout_message)) },
            confirmButton = {
                Button(onClick = { confirmLogout = false; onLogout() }, enabled = !state.loading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text(stringResource(R.string.logout_confirm))
                }
            }, dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text(stringResource(R.string.cancel)) }
            })
    }
    Column(Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(Modifier.fillMaxWidth().padding(gap), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.catalog), style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedButton(onClick = { confirmLogout = true }, enabled = !state.loading,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_logout), contentDescription = null)
                    Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
                    Text(stringResource(R.string.logout))
                }
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(gap),
            verticalArrangement = Arrangement.spacedBy(gap)) {
        item {
            Surface(color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card))) {
                Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.spacing_large)),
                    verticalArrangement = Arrangement.spacedBy(gap)) {
                    Text(stringResource(R.string.dashboard_caption), style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Statistic(R.string.total_animals, state.animals.size)
                        Statistic(R.string.status_available, state.animals.count { it.status == "tersedia" })
                        Statistic(R.string.status_sold, state.animals.count { it.status == "terjual" })
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                Button(onClick = onAdd, enabled = !state.loading,
                    modifier = Modifier.weight(1f).heightIn(min = dimensionResource(R.dimen.button_height))) {
                    Text(stringResource(R.string.add_animal))
                }
                OutlinedButton(onClick = onRefresh, enabled = !state.loading,
                    modifier = Modifier.heightIn(min = dimensionResource(R.dimen.button_height))) {
                    Text(stringResource(R.string.refresh))
                }
            }
        }
        item {
            OutlinedTextField(query, { query = it }, label = { Text(stringResource(R.string.search)) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_field)),
                trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { query = "" }) {
                    Text(stringResource(R.string.clear_search))
                } })
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                listOf("all" to R.string.all_filter, "tersedia" to R.string.status_available,
                    "terjual" to R.string.status_sold).forEach { (value, label) ->
                    FilterChip(selected = filter == value, onClick = { filter = value },
                        label = { Text(stringResource(label)) })
                }
            }
        }
        if (state.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        state.error?.let { message -> item { Feedback(message) } }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.catalog_section), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.animal_count, animals.size), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (!state.loading && animals.isEmpty()) item {
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(dimensionResource(R.dimen.spacing_large)),
                    verticalArrangement = Arrangement.spacedBy(gap)) {
                    Text(stringResource(R.string.empty_catalog), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.empty_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(animals, key = { it.id }) { animal ->
            AnimalCatalogCard(animal, !state.loading) { onDetail(animal.id) }
        }
        }
    }
}

@Composable
private fun AnimalCatalogCard(animal: com.example.ucp2pam.data.Hewan, enabled: Boolean, onDetail: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(dimensionResource(R.dimen.spacing_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))) {
            AnimalIdentity(animal.nama, animal.jenis)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text(rupiah(animal.harga), style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
                StatusBadge(animal.status)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(stringResource(R.string.animal_birth, animal.tanggalLahir ?: stringResource(R.string.unknown_birth)),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onDetail, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.detail_animal))
            }
        }
    }
}

@Composable
private fun Statistic(label: Int, count: Int) {
    Column {
        Text(count.toString(), style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary)
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
    }
}
