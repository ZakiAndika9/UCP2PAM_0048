package com.example.ucp2pam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ucp2pam.R
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun BrandHeader() {
    Surface(color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card))) {
        Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.hero_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.welcome_caption), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun Feedback(message: Int, success: Boolean = false) {
    Surface(
        color = if (success) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (success) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_field))
    ) {
        Text(stringResource(message), Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.spacing_medium)),
            style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun PasswordField(value: String, onChange: (String) -> Unit, label: Int, enabled: Boolean) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(value, onChange, label = { Text(stringResource(label)) },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            TextButton(onClick = { visible = !visible }, enabled = enabled) {
                Text(stringResource(if (visible) R.string.hide_password else R.string.show_password))
            }
        }, singleLine = true, enabled = enabled, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_field)))
}

@Composable
internal fun StatusBadge(status: String) {
    Surface(color = if (status == "terjual") MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.large) {
        Text(stringResource(if (status == "terjual") R.string.status_sold else R.string.status_available),
            Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_medium),
                vertical = dimensionResource(R.dimen.spacing_small)), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
internal fun rupiah(value: Long): String {
    val locale = stringResource(R.string.currency_locale)
    val fractionDigits = androidx.compose.ui.res.integerResource(R.integer.currency_fraction_digits)
    val formatter = remember(locale, fractionDigits) {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag(locale)).apply {
            maximumFractionDigits = fractionDigits
            minimumFractionDigits = fractionDigits
        }
    }
    return formatter.format(value)
}

@Composable
internal fun AnimalIdentity(name: String, type: String) {
    Row(verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_field))) {
            Box(Modifier.size(dimensionResource(R.dimen.badge_size)), contentAlignment = Alignment.Center) {
                Text(type.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleLarge)
            Text(type, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
