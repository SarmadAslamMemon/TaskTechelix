package com.task.tasktec.presentation.contactlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.tasktec.domain.usecase.GetRostersUseCase
import com.task.tasktec.domain.util.Resource
import com.task.tasktec.presentation.contactlist.state.ContactListUiState
import com.task.tasktec.presentation.mapper.toUiModel
import com.task.tasktec.presentation.model.ClassRosterUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactListViewModel @Inject constructor(
    private val getRostersUseCase: GetRostersUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val _allRosters = MutableStateFlow<List<ClassRosterUiModel>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)

    val state: StateFlow<ContactListUiState> = combine(
        _allRosters, searchQuery, _isLoading, _error
    ) { rosters, query, isLoading, error ->
        when {
            isLoading -> ContactListUiState(isLoading = true)
            error != null -> ContactListUiState(error = error)
            else -> {
                val filtered = if (query.isBlank()) rosters
                else rosters.filter { roster ->
                    roster.name.contains(query, ignoreCase = true) ||
                    roster.contacts.any { it.name.contains(query, ignoreCase = true) }
                }
                ContactListUiState(rosters = filtered)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ContactListUiState(isLoading = true)
    )

    init {
        loadRosters()
    }

    fun loadRosters() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = getRostersUseCase()) {
                is Resource.Success -> _allRosters.value = result.data.map { it.toUiModel() }
                is Resource.Error   -> _error.value = result.message
            }
            _isLoading.value = false
        }
    }

    fun search(query: String) {
        searchQuery.value = query
    }
}
