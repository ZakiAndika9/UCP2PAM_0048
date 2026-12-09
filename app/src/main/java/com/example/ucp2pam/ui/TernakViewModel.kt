package com.example.ucp2pam.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.R
import com.example.ucp2pam.data.ApiException
import com.example.ucp2pam.data.Hewan
import com.example.ucp2pam.data.TernakRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class TernakUiState(
    val authenticated: Boolean = false,
    val loading: Boolean = false,
    val animals: List<Hewan> = emptyList(),
    val error: Int? = null,
    val registrationComplete: Boolean = false,
    val selected: Hewan? = null,
    val savedVersion: Int = 0
)

class TernakViewModel(private val repository: TernakRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(TernakUiState())
    val state = mutableState.asStateFlow()
    private var sessionVersion = 0

    fun login(email: String, password: String) {
        if (state.value.loading) return
        if (email.isBlank() || password.isBlank()) {
            mutableState.update { it.copy(error = R.string.error_input) }
            return
        }
        if (!validEmail(email)) {
            mutableState.update { it.copy(error = R.string.error_email) }
            return
        }
        if (!validPassword(password, 1)) {
            mutableState.update { it.copy(error = R.string.error_password_length) }
            return
        }
        mutableState.update { it.copy(loading = true, error = null, registrationComplete = false) }
        viewModelScope.launch {
            try {
                repository.login(email.trim(), password)
                mutableState.update { it.copy(authenticated = true, loading = false) }
                refresh()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.update { it.copy(loading = false, error =
                    if (error is ApiException && error.statusCode in listOf(400, 422)) R.string.error_input
                    else errorResource(error)) }
            }
        }
    }

    fun clearAuthFeedback() {
        if (!state.value.loading) {
            mutableState.update { it.copy(error = null, registrationComplete = false) }
        }
    }

    fun register(username: String, email: String, password: String, confirmation: String) {
        if (state.value.loading) return
        val validationError = when {
            username.trim().codePointCount(0, username.trim().length) !in 3..255 || username.trim().any { it.isWhitespace() } ->
                R.string.error_username
            !validEmail(email) ->
                R.string.error_email
            !validPassword(password, 8) -> R.string.error_password_length
            password != confirmation -> R.string.error_password_confirmation
            else -> null
        }
        if (validationError != null) {
            mutableState.update { it.copy(error = validationError, registrationComplete = false) }
            return
        }
        mutableState.update { it.copy(loading = true, error = null, registrationComplete = false) }
        viewModelScope.launch {
            try {
                repository.register(username.trim(), email.trim(), password)
                mutableState.update { it.copy(loading = false, registrationComplete = true) }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                val message = if (error is ApiException && error.statusCode in listOf(400, 409, 422)) {
                    R.string.error_registration
                } else errorResource(error)
                mutableState.update { it.copy(loading = false, error = message) }
            }
        }
    }

    fun refresh() {
        if (!state.value.authenticated || state.value.loading) return
        val version = sessionVersion
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val animals = repository.getHewan()
                if (version == sessionVersion) {
                    mutableState.update { it.copy(animals = animals, loading = false) }
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (version != sessionVersion) return@launch
                if (error is ApiException && error.statusCode in listOf(401, 403)) {
                    logout()
                    mutableState.update { it.copy(error = R.string.error_session) }
                } else {
                    mutableState.update { it.copy(loading = false, error = errorResource(error)) }
                }
            }
        }
    }

    fun loadAnimal(id: Int) {
        animalRequest { version ->
            val animal = repository.getHewan(id)
            if (version == sessionVersion) mutableState.update { it.copy(selected = animal) }
        }
    }

    fun clearSelection() {
        mutableState.update { it.copy(selected = null, error = null) }
    }

    fun saveAnimal(animal: Hewan, creating: Boolean) {
        if (!state.value.authenticated || state.value.loading) return
        if (!AnimalValidation.check(animal, creating).valid) {
            mutableState.update { it.copy(error = R.string.error_animal_input) }
            return
        }
        animalRequest { version ->
            repository.saveHewan(animal.copy(nama = animal.nama.trim(), jenis = animal.jenis.trim()), creating)
            if (version == sessionVersion) mutableState.update {
                it.copy(animals = if (creating) it.animals else it.animals.map { old ->
                    if (old.id == animal.id) animal else old
                }, selected = null, savedVersion = it.savedVersion + 1)
            }
            val animals = repository.getHewan()
            if (version == sessionVersion) mutableState.update { it.copy(animals = animals) }
        }
    }

    fun deleteAnimal(id: Int) {
        animalRequest { version ->
            repository.deleteHewan(id)
            if (version == sessionVersion) mutableState.update {
                it.copy(animals = it.animals.filterNot { animal -> animal.id == id },
                    selected = null, savedVersion = it.savedVersion + 1)
            }
            val animals = repository.getHewan()
            if (version == sessionVersion) mutableState.update { it.copy(animals = animals) }
        }
    }

    private fun animalRequest(action: suspend (Int) -> Unit) {
        if (!state.value.authenticated || state.value.loading) return
        val version = sessionVersion
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                action(version)
                if (version == sessionVersion) mutableState.update { it.copy(loading = false) }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (version != sessionVersion) return@launch
                if (error is ApiException && error.statusCode in listOf(401, 403)) {
                    logout()
                    mutableState.update { it.copy(error = R.string.error_session) }
                } else {
                    mutableState.update { it.copy(loading = false, error = errorResource(error)) }
                }
            }
        }
    }

    fun logout() {
        sessionVersion++
        repository.logout()
        mutableState.value = TernakUiState()
    }

    companion object {
        fun validEmail(value: String): Boolean {
            val email = value.trim()
            val parts = email.split('@')
            return email.length <= 254 && parts.size == 2 && parts[0].length in 1..64 &&
                !parts[0].startsWith('.') && !parts[0].endsWith('.') && !parts[0].contains("..") &&
                Regex("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+$").matches(parts[0]) &&
                parts[1].contains('.') && parts[1].split('.').all {
                    it.length in 1..63 && Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?$").matches(it)
                } && parts[1].substringAfterLast('.').length >= 2
        }

        fun validPassword(value: String, minimum: Int): Boolean = value.isNotBlank() &&
            value.codePointCount(0, value.length) >= minimum && value.toByteArray(Charsets.UTF_8).size <= 72

        fun validAnimal(animal: Hewan): Boolean = AnimalValidation.check(animal).valid
    }

    private fun errorResource(error: Exception): Int = when (error) {
        is ApiException -> when (error.statusCode) {
            401 -> R.string.error_credentials
            403 -> R.string.error_forbidden
            404 -> R.string.error_not_found
            400, 422 -> R.string.error_animal_input
            else -> R.string.error_server
        }
        is IOException -> R.string.error_network
        else -> R.string.error_server
    }
}
