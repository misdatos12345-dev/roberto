package com.example.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import com.example.data.GlossaryTerm

@Composable
fun AnnotatedExplanationText(
    text: String,
    glossaryTerms: List<GlossaryTerm>,
    highlightTerms: Boolean,
    onTermClick: (GlossaryTerm) -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val highlightColor = MaterialTheme.colorScheme.primary
    val highlightBackground = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)

    val sortedTerms = remember(glossaryTerms) {
        glossaryTerms.sortedByDescending { it.term.length }
    }

    val annotated = remember(text, sortedTerms, highlightTerms, highlightColor, highlightBackground) {
        if (!highlightTerms) {
            buildAnnotatedString { append(text) }
        } else {
            buildAnnotatedString {
                val lowerText = text.lowercase()
                var cursor = 0
                while (cursor < text.length) {
                    var matchedTerm: GlossaryTerm? = null
                    for (term in sortedTerms) {
                        val candidate = term.term.lowercase()
                        if (lowerText.startsWith(candidate, startIndex = cursor)) {
                            val beforeOk = cursor == 0 || !lowerText[cursor - 1].isLetter()
                            val endIdx = cursor + candidate.length
                            val afterOk = endIdx == lowerText.length || !lowerText[endIdx].isLetter()
                            if (beforeOk && afterOk) {
                                matchedTerm = term
                                break
                            }
                        }
                    }

                    if (matchedTerm != null) {
                        val endIdx = cursor + matchedTerm.term.length
                        val matchedSlice = text.substring(cursor, endIdx)
                        val linkStyle = TextLinkStyles(
                            style = SpanStyle(
                                color = highlightColor,
                                fontWeight = FontWeight.SemiBold,
                                background = highlightBackground,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                        val clickedTerm = matchedTerm
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = clickedTerm.id,
                                styles = linkStyle,
                                linkInteractionListener = { onTermClick(clickedTerm) }
                            )
                        ) {
                            append(matchedSlice)
                        }
                        cursor = endIdx
                    } else {
                        append(text[cursor])
                        cursor++
                    }
                }
            }
        }
    }

    Text(
        text = annotated,
        style = style.copy(color = textColor),
        modifier = modifier
    )
}
