package com.lastwave.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lastwave.app.data.admin.AdminApi
import com.lastwave.app.data.admin.AdminResult
import com.lastwave.app.data.admin.AdminStats
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Holds the admin name for this screen only. It is never written to disk: the
 * name is the shared secret the server checks, so it should not outlive the
 * session.
 */
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val api: AdminApi,
) : ViewModel() {

    data class UiState(
        val locked: Boolean = true,
        val name: String = "",
        val loading: Boolean = false,
        val error: String? = null,
        val stats: AdminStats? = null,
        val sending: Boolean = false,
        val sent: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    fun unlock(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || _state.value.loading) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val result = api.stats(trimmed)) {
                is AdminResult.Ok -> _state.value = _state.value.copy(
                    locked = false,
                    name = trimmed,
                    loading = false,
                    stats = result.value,
                )
                AdminResult.Unauthorized -> _state.value = _state.value.copy(
                    loading = false,
                    error = "Wrong name.",
                )
                is AdminResult.Failed -> _state.value = _state.value.copy(
                    loading = false,
                    error = result.message,
                )
            }
        }
    }

    fun refresh() {
        val current = _state.value
        if (current.locked || current.loading) return
        _state.value = current.copy(loading = true)
        viewModelScope.launch {
            when (val result = api.stats(current.name)) {
                is AdminResult.Ok -> _state.value = _state.value.copy(loading = false, stats = result.value)
                AdminResult.Unauthorized -> lock()
                is AdminResult.Failed -> _state.value = _state.value.copy(loading = false, error = result.message)
            }
        }
    }

    fun send(message: String, level: String) {
        val current = _state.value
        if (current.locked || current.sending || message.isBlank()) return
        _state.value = current.copy(sending = true, sent = false, error = null)
        viewModelScope.launch {
            when (val result = api.notify(current.name, message.trim(), level)) {
                is AdminResult.Ok -> {
                    _state.value = _state.value.copy(sending = false, sent = true)
                    refresh()
                }
                AdminResult.Unauthorized -> lock()
                is AdminResult.Failed -> _state.value = _state.value.copy(
                    sending = false,
                    error = result.message,
                )
            }
        }
    }

    fun clearNotice() {
        val current = _state.value
        if (current.locked) return
        _state.value = current.copy(error = null)
        viewModelScope.launch {
            when (api.clear(current.name)) {
                is AdminResult.Ok -> refresh()
                AdminResult.Unauthorized -> lock()
                is AdminResult.Failed -> _state.value = _state.value.copy(error = "Could not clear.")
            }
        }
    }

    fun lock() {
        _state.value = UiState()
    }
}
