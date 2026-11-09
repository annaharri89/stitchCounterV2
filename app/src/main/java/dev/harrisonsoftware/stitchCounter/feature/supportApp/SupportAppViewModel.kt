package dev.harrisonsoftware.stitchCounter.feature.supportApp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.harrisonsoftware.stitchCounter.data.repo.AppPreferencesRepository
import dev.harrisonsoftware.stitchCounter.domain.model.AppTheme
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SupportAppViewModel @Inject constructor(
    private val appPreferencesRepository: AppPreferencesRepository
) : ViewModel() {

    private val _hasSupported = MutableStateFlow(false)
    val hasSupported: StateFlow<Boolean> = _hasSupported.asStateFlow()

    private val _selectedTheme = MutableStateFlow(AppTheme.FOREST_FIBER)
    val selectedTheme: StateFlow<AppTheme> = _selectedTheme.asStateFlow()

    private val _projectSortOrder = MutableStateFlow(ProjectSortOrder.ASCENDING)
    val projectSortOrder: StateFlow<ProjectSortOrder> = _projectSortOrder.asStateFlow()

    init {
        observeSupportState()
        observeTheme()
        observeProjectSortOrder()
    }

    private fun observeSupportState() {
        viewModelScope.launch {
            appPreferencesRepository.hasSupported.collect { supported ->
                _hasSupported.value = supported
            }
        }
    }

    private fun observeTheme() {
        viewModelScope.launch {
            appPreferencesRepository.selectedTheme.collect { theme ->
                _selectedTheme.value = theme
            }
        }
    }

    private fun observeProjectSortOrder() {
        viewModelScope.launch {
            appPreferencesRepository.projectSortOrder.collect { order ->
                _projectSortOrder.value = order
            }
        }
    }

    fun toggleSupported() {
        viewModelScope.launch {
            val newValue = !_hasSupported.value
            appPreferencesRepository.setHasSupported(newValue)
        }
    }

    fun setProjectSortOrder(order: ProjectSortOrder) {
        viewModelScope.launch {
            appPreferencesRepository.setProjectSortOrder(order)
        }
    }
}
