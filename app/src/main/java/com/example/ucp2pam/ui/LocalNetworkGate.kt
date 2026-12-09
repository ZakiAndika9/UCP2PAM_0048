package com.example.ucp2pam.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ucp2pam.R
import java.net.URI

@Composable
fun LocalNetworkGate(baseUrl: String, content: @Composable () -> Unit) {
    val host = remember(baseUrl) { URI(baseUrl).host.orEmpty().lowercase() }
    val local = host == "localhost" || host == "::1" || host.startsWith("10.") ||
        host.startsWith("192.168.") || host.startsWith("169.254.") ||
        (16..31).any { host.startsWith("172.$it.") } || host.endsWith(".local")
    if (Build.VERSION.SDK_INT < 37 || !local) {
        content()
        return
    }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val permission = Manifest.permission.ACCESS_LOCAL_NETWORK
    fun granted() = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    var allowed by remember { mutableStateOf(granted()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        allowed = it
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) allowed = granted()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { if (!allowed) launcher.launch(permission) }
    if (allowed) {
        content()
    } else {
        Scaffold { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .padding(dimensionResource(R.dimen.spacing_large)),
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.local_network_title), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.local_network_explanation))
                Button(onClick = { launcher.launch(permission) }) {
                    Text(stringResource(R.string.allow_local_network))
                }
                TextButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")))
                }) { Text(stringResource(R.string.open_app_settings)) }
            }
        }
    }
}
