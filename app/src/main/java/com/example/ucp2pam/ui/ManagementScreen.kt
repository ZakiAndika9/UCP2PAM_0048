package com.example.ucp2pam.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ucp2pam.R
import com.example.ucp2pam.data.Hewan

@Composable
fun ManagementScreen(state: TernakUiState, viewModel: TernakViewModel) {
    val controller = rememberNavController()
    var handledSave by rememberSaveable { mutableIntStateOf(state.savedVersion) }
    LaunchedEffect(state.savedVersion) {
        if (handledSave != state.savedVersion) {
            handledSave = state.savedVersion
            controller.popBackStack("animals", false)
        }
    }
    val back: () -> Unit = {
        if (!state.loading) {
            controller.popBackStack("animals", false)
            viewModel.clearSelection()
        }
    }
    NavHost(controller, startDestination = "animals") {
        composable("animals") {
            CatalogScreen(state, viewModel::refresh, viewModel::logout,
                onAdd = { viewModel.clearSelection(); controller.navigate("create") },
                onDetail = { id -> controller.navigate("detail/$id") })
        }
        composable("create") {
            BackHandler { back() }
            PageWithBack(R.string.add_animal, !state.loading, back) {
                AnimalForm(state, null, onSave = { viewModel.saveAnimal(it, true) }, onBack = back)
            }
        }
        composable("edit") {
            BackHandler { back() }
            state.selected?.let { animal ->
                PageWithBack(R.string.edit_animal, !state.loading, back) {
                    AnimalForm(state, animal, onSave = { viewModel.saveAnimal(it, false) }, onBack = back)
                }
            }
        }
        composable("detail/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toIntOrNull()
            LaunchedEffect(id) {
                viewModel.clearSelection()
                if (id != null) viewModel.loadAnimal(id)
            }
            BackHandler { back() }
            PageWithBack(R.string.detail_animal, !state.loading, back) {
                AnimalDetail(state, onEdit = { controller.navigate("edit") },
                    onDelete = viewModel::deleteAnimal, onBack = back)
            }
        }
    }
}

@Composable
private fun AnimalDetail(
    state: TernakUiState, onEdit: () -> Unit, onDelete: (Int) -> Unit, onBack: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }
    val back = onBack
    run {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spacing_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
        ) {

            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let { Feedback(it) }
            state.selected?.let { animal ->
                AnimalIdentity(animal.nama, animal.jenis)
                StatusBadge(animal.status)
                HorizontalDivider()
                Text(stringResource(R.string.animal_birth, animal.tanggalLahir ?: stringResource(R.string.unknown_birth)))
                Text(rupiah(animal.harga), style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text(stringResource(if (animal.status == "terjual") R.string.status_sold else R.string.status_available))
                Button(onClick = onEdit, enabled = !state.loading) {
                    Text(stringResource(R.string.edit_animal))
                }
                OutlinedButton(onClick = { confirmDelete = true }, enabled = !state.loading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text(stringResource(R.string.delete_animal))
                }
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_animal)) },
            text = { Text(stringResource(R.string.delete_confirmation)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    state.selected?.let { onDelete(it.id) }
                }) { Text(stringResource(R.string.delete_animal)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnimalForm(
    state: TernakUiState, animal: Hewan?, onSave: (Hewan) -> Unit, onBack: () -> Unit
) {
    var name by rememberSaveable(animal?.id) { mutableStateOf(animal?.nama.orEmpty()) }
    var type by rememberSaveable(animal?.id) { mutableStateOf(animal?.jenis.orEmpty()) }
    var birth by rememberSaveable(animal?.id) { mutableStateOf(animal?.tanggalLahir.orEmpty()) }
    var price by rememberSaveable(animal?.id) { mutableStateOf(animal?.harga?.toString().orEmpty()) }
    var status by rememberSaveable(animal?.id) { mutableStateOf(animal?.status ?: "tersedia") }
    var submitted by rememberSaveable(animal?.id) { mutableStateOf(false) }
    val errors = AnimalValidation.check(name, type, birth, price, status, animal?.id ?: 0, animal == null)
    var pickingDate by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState()
    if (pickingDate) {
        DatePickerDialog(onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { millis ->
                        birth = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).apply {
                            timeZone = java.util.TimeZone.getTimeZone("UTC")
                        }.format(java.util.Date(millis))
                    }
                    pickingDate = false
                }, enabled = dateState.selectedDateMillis != null) { Text(stringResource(R.string.save)) }
            }, dismissButton = {
                TextButton(onClick = { pickingDate = false }) { Text(stringResource(R.string.cancel)) }
            }) { DatePicker(state = dateState) }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.TopCenter) {
    Column(
        Modifier.widthIn(max = dimensionResource(R.dimen.content_max_width)).fillMaxWidth()
            .imePadding().verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.spacing_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
    ) {

        Text(stringResource(R.string.form_caption), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.animal_information), style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.animal_name)) },
            isError = submitted && errors.name != null,
            supportingText = { if (submitted) errors.name?.let { Text(stringResource(it)) } },
            singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(type, { type = it }, label = { Text(stringResource(R.string.animal_type)) },
            isError = submitted && errors.type != null,
            supportingText = { if (submitted) errors.type?.let { Text(stringResource(it)) } },
            singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(birth, { birth = it }, label = { Text(stringResource(R.string.birth_input)) },
            isError = submitted && errors.birth != null,
            supportingText = { Text(stringResource(if (submitted) errors.birth ?: R.string.date_hint else R.string.date_hint)) },
            singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth())
        OutlinedButton(onClick = { pickingDate = true }, enabled = !state.loading) {
            Text(stringResource(R.string.choose_date))
        }
        HorizontalDivider()
        Text(stringResource(R.string.sale_information), style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(price, { price = it }, label = { Text(stringResource(R.string.price_input)) },
            isError = submitted && errors.price != null,
            supportingText = { Text(stringResource(if (submitted) errors.price ?: R.string.price_hint else R.string.price_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
            FilterChip(selected = status == "tersedia", onClick = { status = "tersedia" },
                enabled = !state.loading, label = { Text(stringResource(R.string.status_available)) })
            FilterChip(selected = status == "terjual", onClick = { status = "terjual" },
                enabled = !state.loading, label = { Text(stringResource(R.string.status_sold)) })
        }
        state.error?.let { Feedback(it) }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        Button(onClick = {
            submitted = true
            if (errors.valid) {
                onSave(Hewan(animal?.id ?: 0, name.trim(), type.trim(), birth, price.toLong(), status))
            }
        }, enabled = !state.loading, modifier = Modifier.fillMaxWidth().heightIn(min = dimensionResource(R.dimen.button_height))) {
            Text(stringResource(R.string.save))
        }
        Text(stringResource(R.string.save_hint), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    }
}
