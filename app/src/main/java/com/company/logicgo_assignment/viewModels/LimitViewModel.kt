package com.company.logicgo_assignment.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.logicgo_assignment.model.AppCategory
import com.company.logicgo_assignment.room.CategoryLimitEntity
import com.company.logicgo_assignment.room.CategoryLimitDao
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class LimitViewModel @Inject constructor(
    private val dao: CategoryLimitDao
) : ViewModel() {

    private val _limits = MutableStateFlow<Map<AppCategory, Int>>(emptyMap())
    val limits: StateFlow<Map<AppCategory, Int>> = _limits

    init {
        loadLimits()
    }

    fun loadLimits() {
        viewModelScope.launch {
            val data = dao.getAllLimits()
            _limits.value = AppCategory.entries.associateWith { cat ->
                data.find { it.categoryName == cat.name }?.limitMinutes ?: 60 // default 60 min
            }
        }
    }

    fun updateLimit(category: AppCategory, minutes: Int) {
        viewModelScope.launch {
            val valid = minutes.coerceIn(5, 24*60) // 5min to 24hr
            dao.saveLimit(CategoryLimitEntity(category.name, valid))
            _limits.value = _limits.value.toMutableMap().toMap().plus(category to valid)
        }
    }

    fun resetLimits() {
        viewModelScope.launch {
            dao.resetAll()
            _limits.value = AppCategory.entries.associateWith { 60 } // default 60 min
        }
    }
}
