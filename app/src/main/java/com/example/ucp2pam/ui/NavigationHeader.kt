package com.example.ucp2pam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.ucp2pam.R

/** Fixed page chrome, outside scrollable content. Insets supplied by root Scaffold. */
@Composable
internal fun NavigationHeader(title: Int, enabled: Boolean, onBack: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.spacing_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))) {
            FilledTonalIconButton(onClick = onBack, enabled = enabled) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(stringResource(title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
internal fun PageWithBack(title: Int, enabled: Boolean, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        NavigationHeader(title, enabled, onBack)
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}
