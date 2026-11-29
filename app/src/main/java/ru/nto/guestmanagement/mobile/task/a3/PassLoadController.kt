package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassScreenState

private const val DEFAULT_ERROR = "Не удалось загрузить пропуск"

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = _state.asStateFlow()

    private var started = false
    private var loading = false

    fun start() {
        if (started || loading) return
        started = true
        load()
    }

    fun refresh() {
        val current = _state.value
        if (loading || current !is PassScreenState.Content) return
        _state.value = current.copy(isRefreshing = true)
        load()
    }

    fun retry() {
        if (loading || _state.value !is PassScreenState.InitialError) return
        _state.value = PassScreenState.InitialLoading
        load()
    }

    private fun load() {
        loading = true
        scope.launch {
            val result = repository.load()
            loading = false
            _state.value = nextState(result)
        }
    }

    private fun nextState(result: Result<PassData>): PassScreenState {
        val current = _state.value
        return result.fold(
            onSuccess = { data -> PassScreenState.Content(data, isRefreshing = false, isOffline = false) },
            onFailure = { error ->
                if (current is PassScreenState.Content) {
                    current.copy(isRefreshing = false, isOffline = true)
                } else {
                    PassScreenState.InitialError(error.message?.takeIf { it.isNotBlank() } ?: DEFAULT_ERROR)
                }
            },
        )
    }
}
