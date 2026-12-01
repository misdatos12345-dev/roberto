package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.BlackHoleRepository
import com.example.data.ExplanationSection
import com.example.data.GlossaryTerm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppDestination {
    GUIDED,
    FULL_TEXT,
    GLOSSARY
}

data class BlackHoleUiState(
    val currentDestination: AppDestination = AppDestination.GUIDED,
    val sections: List<ExplanationSection> = BlackHoleRepository.sections,
    val glossaryTerms: List<GlossaryTerm> = BlackHoleRepository.glossaryTerms,
    val currentStepIndex: Int = 0,
    val visitedSteps: Set<Int> = setOf(0),
    val compressionProgress: Float = 0.72f,
    val proximityToHorizon: Float = 0.65f,
    val highlightTerms: Boolean = true,
    val selectedTerm: GlossaryTerm? = null
) {
    val currentSection: ExplanationSection
        get() = sections[currentStepIndex.coerceIn(0, sections.lastIndex)]

    val canGoPrevious: Boolean
        get() = currentStepIndex > 0

    val canGoNext: Boolean
        get() = currentStepIndex < sections.lastIndex
}

class BlackHoleViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BlackHoleUiState())
    val uiState: StateFlow<BlackHoleUiState> = _uiState.asStateFlow()

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun selectStep(index: Int) {
        _uiState.update { state ->
            val clamped = index.coerceIn(0, state.sections.lastIndex)
            state.copy(
                currentStepIndex = clamped,
                visitedSteps = state.visitedSteps + clamped
            )
        }
    }

    fun goToNextStep() {
        val current = _uiState.value.currentStepIndex
        selectStep(current + 1)
    }

    fun goToPreviousStep() {
        val current = _uiState.value.currentStepIndex
        selectStep(current - 1)
    }

    fun jumpToStepFromGlossary(stepIndex: Int) {
        _uiState.update { state ->
            val clamped = stepIndex.coerceIn(0, state.sections.lastIndex)
            state.copy(
                currentDestination = AppDestination.GUIDED,
                currentStepIndex = clamped,
                visitedSteps = state.visitedSteps + clamped,
                selectedTerm = null
            )
        }
    }

    fun updateCompression(progress: Float) {
        _uiState.update { it.copy(compressionProgress = progress.coerceIn(0f, 1f)) }
    }

    fun updateProximity(proximity: Float) {
        _uiState.update { it.copy(proximityToHorizon = proximity.coerceIn(0f, 1f)) }
    }

    fun toggleTermHighlights() {
        _uiState.update { it.copy(highlightTerms = !it.highlightTerms) }
    }

    fun openTermDefinition(term: GlossaryTerm) {
        _uiState.update { it.copy(selectedTerm = term) }
    }

    fun dismissTermDefinition() {
        _uiState.update { it.copy(selectedTerm = null) }
    }
}
