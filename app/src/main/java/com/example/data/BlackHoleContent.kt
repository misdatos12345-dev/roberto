package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class StageCategory(@StringRes val labelRes: Int) {
    WHAT_IS(R.string.stage_what_is),
    COMPOSITION(R.string.stage_composition),
    MECHANISM(R.string.stage_mechanism),
    CONSEQUENCES(R.string.stage_consequences)
}

enum class BlackHoleVisualType {
    GRAVITY_AND_LIGHT,
    SINGULARITY_AND_MASS,
    EVENT_HORIZON,
    STELLAR_COMPRESSION,
    ACCRETION_DISK,
    TIDAL_STRETCHING,
    TIME_DILATION,
    SCIENTIFIC_DETECTION
}

data class GlossaryTerm(
    val id: String,
    val term: String,
    val definition: String,
    val introducedAtStepIndex: Int
)

data class ExplanationSection(
    val index: Int,
    val category: StageCategory,
    val visualType: BlackHoleVisualType,
    val sentences: List<String>,
    val definedTermIds: List<String> = emptyList()
) {
    val paragraphText: String
        get() = sentences.joinToString(separator = " ")
}

object BlackHoleRepository {

    val glossaryTerms: List<GlossaryTerm> = listOf(
        GlossaryTerm(
            id = "gravedad",
            term = "gravedad",
            definition = "La gravedad es la fuerza que atrae a todos los objetos.",
            introducedAtStepIndex = 0
        ),
        GlossaryTerm(
            id = "singularidad",
            term = "singularidad",
            definition = "La singularidad es la región central con toda la masa del agujero negro.",
            introducedAtStepIndex = 1
        ),
        GlossaryTerm(
            id = "masa",
            term = "masa",
            definition = "La masa es la cantidad de materia de un objeto.",
            introducedAtStepIndex = 1
        ),
        GlossaryTerm(
            id = "horizonte_de_sucesos",
            term = "horizonte de sucesos",
            definition = "El horizonte de sucesos es la frontera exterior del agujero negro.",
            introducedAtStepIndex = 2
        ),
        GlossaryTerm(
            id = "disco_de_acrecion",
            term = "disco de acreción",
            definition = "El disco de acreción es un anillo de materia caliente que emite luz.",
            introducedAtStepIndex = 4
        )
    )

    val sections: List<ExplanationSection> = listOf(
        ExplanationSection(
            index = 0,
            category = StageCategory.WHAT_IS,
            visualType = BlackHoleVisualType.GRAVITY_AND_LIGHT,
            sentences = listOf(
                "Un agujero negro es una región del espacio con gravedad muy alta.",
                "La gravedad es la fuerza que atrae a todos los objetos.",
                "La gravedad del agujero negro impide la salida de la materia y la luz."
            ),
            definedTermIds = listOf("gravedad")
        ),
        ExplanationSection(
            index = 1,
            category = StageCategory.COMPOSITION,
            visualType = BlackHoleVisualType.SINGULARITY_AND_MASS,
            sentences = listOf(
                "El agujero negro tiene una singularidad en su centro.",
                "La singularidad es la región central con toda la masa del agujero negro.",
                "La masa es la cantidad de materia de un objeto."
            ),
            definedTermIds = listOf("singularidad", "masa")
        ),
        ExplanationSection(
            index = 2,
            category = StageCategory.COMPOSITION,
            visualType = BlackHoleVisualType.EVENT_HORIZON,
            sentences = listOf(
                "El agujero negro tiene un horizonte de sucesos alrededor de la singularidad.",
                "El horizonte de sucesos es la frontera exterior del agujero negro.",
                "Ningún objeto sale del agujero negro después de cruzar el horizonte de sucesos."
            ),
            definedTermIds = listOf("horizonte_de_sucesos")
        ),
        ExplanationSection(
            index = 3,
            category = StageCategory.MECHANISM,
            visualType = BlackHoleVisualType.STELLAR_COMPRESSION,
            sentences = listOf(
                "Algunas estrellas con mucha masa agotan la energía de su centro.",
                "La gravedad de cada estrella comprime su masa hacia el centro.",
                "Esta compresión crea un agujero negro."
            )
        ),
        ExplanationSection(
            index = 4,
            category = StageCategory.MECHANISM,
            visualType = BlackHoleVisualType.ACCRETION_DISK,
            sentences = listOf(
                "El agujero negro atrae la materia cercana hacia el horizonte de sucesos.",
                "La materia cercana gira alrededor del agujero negro en un disco de acreción.",
                "El disco de acreción es un anillo de materia caliente que emite luz."
            ),
            definedTermIds = listOf("disco_de_acrecion")
        ),
        ExplanationSection(
            index = 5,
            category = StageCategory.CONSEQUENCES,
            visualType = BlackHoleVisualType.TIDAL_STRETCHING,
            sentences = listOf(
                "La gravedad del agujero negro aumenta a menor distancia del horizonte de sucesos.",
                "La gravedad atrae más el extremo cercano de un objeto que el extremo lejano.",
                "Esta diferencia de gravedad estira el objeto."
            )
        ),
        ExplanationSection(
            index = 6,
            category = StageCategory.CONSEQUENCES,
            visualType = BlackHoleVisualType.TIME_DILATION,
            sentences = listOf(
                "La gravedad del agujero negro cambia el ritmo del tiempo.",
                "Un reloj cercano al horizonte de sucesos avanza más despacio que un reloj lejano.",
                "Una persona cercana al horizonte de sucesos envejece más despacio que una persona lejana."
            )
        ),
        ExplanationSection(
            index = 7,
            category = StageCategory.CONSEQUENCES,
            visualType = BlackHoleVisualType.SCIENTIFIC_DETECTION,
            sentences = listOf(
                "Los científicos no observan el interior del agujero negro de forma directa.",
                "Los científicos detectan el agujero negro por la luz del disco de acreción.",
                "Los científicos también detectan el agujero negro por el movimiento de las estrellas cercanas."
            )
        )
    )

    val fullPureText: String = sections.joinToString(separator = "\n\n") { it.paragraphText }

    fun findTermById(id: String): GlossaryTerm? = glossaryTerms.firstOrNull { it.id == id }
}
