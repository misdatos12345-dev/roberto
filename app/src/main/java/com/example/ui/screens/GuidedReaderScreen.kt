package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BlackHoleVisualType
import com.example.data.GlossaryTerm
import com.example.data.StageCategory
import com.example.ui.BlackHoleUiState
import com.example.ui.components.AnnotatedExplanationText
import com.example.ui.components.BlackHoleCanvas

@Composable
fun GuidedReaderScreen(
    uiState: BlackHoleUiState,
    onSelectStep: (Int) -> Unit,
    onPreviousStep: () -> Unit,
    onNextStep: () -> Unit,
    onCompressionChange: (Float) -> Unit,
    onProximityChange: (Float) -> Unit,
    onTermClick: (GlossaryTerm) -> Unit,
    modifier: Modifier = Modifier
) {
    val section = uiState.currentSection
    val stageLabel = stringResource(id = section.category.labelRes)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    DiagramStageCard(
                        uiState = uiState,
                        onCompressionChange = onCompressionChange,
                        onProximityChange = onProximityChange,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    StageHeaderRow(
                        currentCategory = section.category,
                        stepIndex = uiState.currentStepIndex,
                        totalSteps = uiState.sections.size,
                        stageLabel = stageLabel
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ExplanationTextCard(
                        uiState = uiState,
                        onTermClick = onTermClick
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    StepNavigationBar(
                        currentStep = uiState.currentStepIndex,
                        totalSteps = uiState.sections.size,
                        visitedSteps = uiState.visitedSteps,
                        canGoPrevious = uiState.canGoPrevious,
                        canGoNext = uiState.canGoNext,
                        onSelectStep = onSelectStep,
                        onPreviousStep = onPreviousStep,
                        onNextStep = onNextStep
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    StageHeaderRow(
                        currentCategory = section.category,
                        stepIndex = uiState.currentStepIndex,
                        totalSteps = uiState.sections.size,
                        stageLabel = stageLabel
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    DiagramStageCard(
                        uiState = uiState,
                        onCompressionChange = onCompressionChange,
                        onProximityChange = onProximityChange,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ExplanationTextCard(
                        uiState = uiState,
                        onTermClick = onTermClick
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    StepNavigationBar(
                        currentStep = uiState.currentStepIndex,
                        totalSteps = uiState.sections.size,
                        visitedSteps = uiState.visitedSteps,
                        canGoPrevious = uiState.canGoPrevious,
                        canGoNext = uiState.canGoNext,
                        onSelectStep = onSelectStep,
                        onPreviousStep = onPreviousStep,
                        onNextStep = onNextStep
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun StageHeaderRow(
    currentCategory: StageCategory,
    stepIndex: Int,
    totalSteps: Int,
    stageLabel: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stageLabel.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Text(
                text = stringResource(R.string.label_step_counter, stepIndex + 1, totalSteps),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4-stage progress segments matching: Qué es -> Composición -> Funcionamiento -> Consecuencias
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StageCategory.entries.forEach { category ->
                val isCompletedOrCurrent = category.ordinal <= currentCategory.ordinal
                val isCurrent = category == currentCategory
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                isCompletedOrCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun DiagramStageCard(
    uiState: BlackHoleUiState,
    onCompressionChange: (Float) -> Unit,
    onProximityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val section = uiState.currentSection
    val diagramDesc = stringResource(R.string.cd_black_hole_diagram, section.index + 1)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.48f)
                    .clip(MaterialTheme.shapes.large)
            ) {
                BlackHoleCanvas(
                    visualType = section.visualType,
                    compressionProgress = uiState.compressionProgress,
                    proximityToHorizon = uiState.proximityToHorizon,
                    description = diagramDesc
                )

                if (section.visualType == BlackHoleVisualType.TIME_DILATION) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.weight(0.32f))
                        Text(
                            text = stringResource(R.string.label_clock_near),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(0.34f)
                        )
                        Text(
                            text = stringResource(R.string.label_clock_far),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(0.34f)
                        )
                    }
                }
            }

            when (section.visualType) {
                BlackHoleVisualType.STELLAR_COMPRESSION -> {
                    InteractiveControlBar(
                        title = stringResource(R.string.label_control_compression),
                        leftLabel = stringResource(R.string.label_compression_star),
                        rightLabel = stringResource(R.string.label_compression_hole),
                        value = uiState.compressionProgress,
                        onValueChange = onCompressionChange,
                        sliderTag = "compression_slider"
                    )
                }

                BlackHoleVisualType.TIDAL_STRETCHING -> {
                    val stretchWord = when {
                        uiState.proximityToHorizon < 0.35f -> stringResource(R.string.label_stretch_low)
                        uiState.proximityToHorizon < 0.72f -> stringResource(R.string.label_stretch_medium)
                        else -> stringResource(R.string.label_stretch_high)
                    }
                    InteractiveControlBar(
                        title = stringResource(R.string.label_stretch_factor, stretchWord),
                        leftLabel = stringResource(R.string.label_distance_far),
                        rightLabel = stringResource(R.string.label_distance_near),
                        value = uiState.proximityToHorizon,
                        onValueChange = onProximityChange,
                        sliderTag = "proximity_slider"
                    )
                }

                BlackHoleVisualType.TIME_DILATION -> {
                    InteractiveControlBar(
                        title = stringResource(R.string.label_control_distance),
                        leftLabel = stringResource(R.string.label_distance_far),
                        rightLabel = stringResource(R.string.label_distance_near),
                        value = uiState.proximityToHorizon,
                        onValueChange = onProximityChange,
                        sliderTag = "proximity_slider"
                    )
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun InteractiveControlBar(
    title: String,
    leftLabel: String,
    rightLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    sliderTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTag)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ExplanationTextCard(
    uiState: BlackHoleUiState,
    onTermClick: (GlossaryTerm) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        AnimatedContent(
            targetState = uiState.currentSection,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
            },
            label = "explanation_section_transition"
        ) { section ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                section.sentences.forEachIndexed { idx, sentence ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        AnnotatedExplanationText(
                            text = sentence,
                            glossaryTerms = uiState.glossaryTerms,
                            highlightTerms = uiState.highlightTerms,
                            onTermClick = onTermClick,
                            style = MaterialTheme.typography.bodyLarge,
                            textColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (uiState.highlightTerms) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_tap_term_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepNavigationBar(
    currentStep: Int,
    totalSteps: Int,
    visitedSteps: Set<Int>,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onSelectStep: (Int) -> Unit,
    onPreviousStep: () -> Unit,
    onNextStep: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Direct step selector dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in 0 until totalSteps) {
                val isSelected = index == currentStep
                val isVisited = index in visitedSteps
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectStep(index) }
                        .testTag("step_dot_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = if (isSelected) 22.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isVisited -> MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPreviousStep,
                enabled = canGoPrevious,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (canGoPrevious) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("previous_step_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_previous_step),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_previous),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = onNextStep,
                enabled = canGoNext,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("next_step_button")
            ) {
                Text(
                    text = stringResource(R.string.action_next),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.cd_next_step),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
