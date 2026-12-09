package com.example.ucp2pam.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ucp2pam.R
import java.text.NumberFormat
import java.util.Locale

private object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CATALOG = "catalog"
}

@Composable
fun TernakApp(viewModel: TernakViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val controller = rememberNavController()
    val entry by controller.currentBackStackEntryAsState()
    LaunchedEffect(state.authenticated, entry) {
        val route = entry?.destination?.route ?: return@LaunchedEffect
        val destination = if (state.authenticated) Routes.CATALOG else Routes.LOGIN
        if (route == destination || (!state.authenticated && route == Routes.REGISTER)) return@LaunchedEffect
        controller.navigate(destination) {
            popUpTo(controller.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    LaunchedEffect(state.registrationComplete) {
        if (state.registrationComplete) controller.popBackStack(Routes.LOGIN, inclusive = false)
    }
    Scaffold { padding ->
        NavHost(controller, Routes.LOGIN, Modifier.padding(padding)) {
            composable(Routes.LOGIN) {
                if (!state.authenticated) LoginScreen(state, viewModel::login) {
                    viewModel.clearAuthFeedback()
                    controller.navigate(Routes.REGISTER) { launchSingleTop = true }
                }
            }
            composable(Routes.REGISTER) {
                val backToLogin: () -> Unit = {
                    if (!state.loading) {
                        viewModel.clearAuthFeedback()
                        controller.popBackStack()
                    }
                }
                BackHandler { backToLogin() }
                if (!state.authenticated) PageWithBack(R.string.register, !state.loading, backToLogin) {
                    RegisterScreen(state, viewModel::register, backToLogin)
                }
            }
            composable(Routes.CATALOG) {
                if (state.authenticated) ManagementScreen(state, viewModel)
            }
        }
    }
}

@Composable
private fun LoginScreen(
    state: TernakUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    // Password intentionally excluded from saved instance state.
    var password by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = dimensionResource(R.dimen.content_max_width))
                .fillMaxWidth().verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.spacing_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
        ) {
            BrandHeader()
            Text(stringResource(R.string.login_heading), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.login_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (state.registrationComplete) {
                Feedback(R.string.registration_success, success = true)
            }
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text(stringResource(R.string.email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth()
            )
            PasswordField(password, { password = it }, R.string.password, !state.loading)
            state.error?.let { Feedback(it) }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Button(
                onClick = { onLogin(email, password) }, enabled = !state.loading,
                modifier = Modifier.fillMaxWidth().heightIn(min = dimensionResource(R.dimen.button_height))
            ) { Text(stringResource(R.string.login)) }
            TextButton(onClick = onRegister, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.create_account))
            }
        }
    }
}


@Composable
private fun RegisterScreen(
    state: TernakUiState,
    onRegister: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    // Credentials stay in memory, never in saved instance state.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = dimensionResource(R.dimen.content_max_width))
                .fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spacing_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
        ) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
                Text(stringResource(R.string.app_name), Modifier.padding(dimensionResource(R.dimen.spacing_medium)),
                    color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            }
            Text(stringResource(R.string.register_subtitle))
            OutlinedTextField(
                value = username, onValueChange = { username = it },
                label = { Text(stringResource(R.string.username)) },
                singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text(stringResource(R.string.email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, enabled = !state.loading, modifier = Modifier.fillMaxWidth()
            )
            PasswordField(password, { password = it }, R.string.password, !state.loading)
            Text(stringResource(R.string.password_hint), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            PasswordField(confirmation, { confirmation = it }, R.string.confirm_password, !state.loading)
            state.error?.let { Feedback(it) }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Button(
                onClick = { onRegister(username, email, password, confirmation) },
                enabled = !state.loading, modifier = Modifier.fillMaxWidth().heightIn(min = dimensionResource(R.dimen.button_height))
            ) { Text(stringResource(R.string.register)) }
            TextButton(onClick = onBack, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.back_to_login))
            }
        }
    }
}

