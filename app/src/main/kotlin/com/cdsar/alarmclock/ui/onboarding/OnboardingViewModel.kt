package com.cdsar.alarmclock.ui.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.OnboardingStore
import com.cdsar.alarmclock.PermissionHelper
import com.cdsar.alarmclock.PermissionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PermissionRowState(
    val item: PermissionItem,
    val isGranted: Boolean,
)

data class OnboardingUiState(
    val rows: List<PermissionRowState> = emptyList(),
    val allGranted: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionHelper: PermissionHelper,
    private val onboardingStore: OnboardingStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(computeState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun refreshPermissions() {
        _uiState.value = computeState()
    }

    fun markComplete() {
        viewModelScope.launch { onboardingStore.markComplete() }
    }

    private fun computeState(): OnboardingUiState {
        val rows = permissionHelper.orderedItems.map { item ->
            PermissionRowState(item, item.isGranted(context))
        }
        return OnboardingUiState(rows = rows, allGranted = rows.all { it.isGranted })
    }
}
