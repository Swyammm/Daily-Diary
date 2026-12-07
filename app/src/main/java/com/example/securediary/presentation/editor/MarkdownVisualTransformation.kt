package com.example.securediary.presentation.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.presentation.theme.getFontFamily

class MarkdownVisualTransformation(
    private val baseColor: Color = Color.Unspecified,
    private val baseFontSize: Float = 18f
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val n = raw.length

        // isTag[i] = true means this character is a syntax symbol that should be hidden
        val isTag = BooleanArray(n) { false }

        data class Span(val style: SpanStyle, val contentStart: Int, val contentEnd: Int)
        val spans = mutableListOf<Span>()

        var i = 0
        while (i < n) {
            when {
                // Inline Font Size Tag: <size:24>...text...</size>
                raw[i] == '<' && raw.startsWith("<size:", i) -> {
                    val closeOpen = raw.indexOf('>', i + 6)
                    val closeTag = "</size>"
                    if (closeOpen != -1) {
                        val endTagIdx = raw.indexOf(closeTag, closeOpen + 1)
                        val sizeVal = raw.substring(i + 6, closeOpen).toFloatOrNull()
                        if (sizeVal != null && endTagIdx != -1) {
                            for (k in i..closeOpen) isTag[k] = true
                            for (k in endTagIdx until (endTagIdx + closeTag.length)) isTag[k] = true
                            spans += Span(SpanStyle(fontSize = sizeVal.sp), closeOpen + 1, endTagIdx)
                            i = closeOpen + 1
                        } else i++
                    } else i++
                }

                // Inline Font Family/Style Tag: <font:HANDWRITTEN>...text...</font>
                raw[i] == '<' && raw.startsWith("<font:", i) -> {
                    val closeOpen = raw.indexOf('>', i + 6)
                    val closeTag = "</font>"
                    if (closeOpen != -1) {
                        val endTagIdx = raw.indexOf(closeTag, closeOpen + 1)
                        val fontName = raw.substring(i + 6, closeOpen)
                        val fontOption = try { FontFamilyOption.valueOf(fontName) } catch (_: Exception) { null }
                        if (fontOption != null && endTagIdx != -1) {
                            val family = getFontFamily(fontOption)
                            for (k in i..closeOpen) isTag[k] = true
                            for (k in endTagIdx until (endTagIdx + closeTag.length)) isTag[k] = true
                            spans += Span(SpanStyle(fontFamily = family), closeOpen + 1, endTagIdx)
                            i = closeOpen + 1
                        } else i++
                    } else i++
                }

                // Bold: **...**
                i + 1 < n && raw[i] == '*' && raw[i + 1] == '*' -> {
                    val close = raw.indexOf("**", i + 2)
                    if (close != -1) {
                        isTag[i] = true;     isTag[i + 1] = true
                        isTag[close] = true; isTag[close + 1] = true
                        spans += Span(SpanStyle(fontWeight = FontWeight.Bold), i + 2, close)
                        i = close + 2
                    } else i++
                }

                // Italic: *...* (single star only)
                raw[i] == '*' -> {
                    val close = findSingleStar(raw, i + 1)
                    if (close != -1) {
                        isTag[i] = true; isTag[close] = true
                        spans += Span(SpanStyle(fontStyle = FontStyle.Italic), i + 1, close)
                        i = close + 1
                    } else i++
                }

                // Underline: __...__
                i + 1 < n && raw[i] == '_' && raw[i + 1] == '_' -> {
                    val close = raw.indexOf("__", i + 2)
                    if (close != -1) {
                        isTag[i] = true;     isTag[i + 1] = true
                        isTag[close] = true; isTag[close + 1] = true
                        spans += Span(SpanStyle(textDecoration = TextDecoration.Underline), i + 2, close)
                        i = close + 2
                    } else i++
                }

                // Strikethrough: ~~...~~
                i + 1 < n && raw[i] == '~' && raw[i + 1] == '~' -> {
                    val close = raw.indexOf("~~", i + 2)
                    if (close != -1) {
                        isTag[i] = true;     isTag[i + 1] = true
                        isTag[close] = true; isTag[close + 1] = true
                        spans += Span(SpanStyle(textDecoration = TextDecoration.LineThrough), i + 2, close)
                        i = close + 2
                    } else i++
                }

                // Image markdown tag: ![alt](url) -> hide raw location text from editor text view
                raw[i] == '!' && i + 1 < n && raw[i + 1] == '[' -> {
                    val closeBracket = raw.indexOf(']', i + 2)
                    if (closeBracket != -1 && closeBracket + 1 < n && raw[closeBracket + 1] == '(') {
                        val closeParen = raw.indexOf(')', closeBracket + 2)
                        if (closeParen != -1) {
                            for (idx in i..closeParen) {
                                isTag[idx] = true
                            }
                            i = closeParen + 1
                        } else i++
                    } else i++
                }
                else -> i++
            }
        }

        // Build transformed string (tag chars are removed)
        val builder = AnnotatedString.Builder()
        val origToTrans = IntArray(n + 1)
        val transToOrig = mutableListOf<Int>()
        var t = 0
        for (k in 0 until n) {
            origToTrans[k] = t
            if (!isTag[k]) {
                builder.append(raw[k])
                transToOrig.add(k)
                t++
            }
        }
        origToTrans[n] = t
        transToOrig.add(n) // sentinel for end-of-string

        // Apply styles at their transformed positions
        for (span in spans) {
            val tStart = origToTrans[span.contentStart.coerceIn(0, n)]
            val tEnd   = origToTrans[span.contentEnd.coerceIn(0, n)]
            if (tStart < tEnd) {
                builder.addStyle(span.style, tStart, tEnd)
            }
        }

        // Offset mapping so cursor moves correctly despite removed chars
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                origToTrans[offset.coerceIn(0, n)]

            override fun transformedToOriginal(offset: Int): Int =
                transToOrig[offset.coerceIn(0, transToOrig.lastIndex)]
        }

        return TransformedText(builder.toAnnotatedString(), offsetMapping)
    }

    /** Find the next single '*' that is NOT part of '**', searching from [from]. */
    private fun findSingleStar(text: String, from: Int): Int {
        var idx = from
        while (idx < text.length) {
            if (text[idx] == '*') {
                val prevStar = idx > 0 && text[idx - 1] == '*'
                val nextStar = idx + 1 < text.length && text[idx + 1] == '*'
                if (!prevStar && !nextStar) return idx
                if (nextStar) idx += 2 else idx++
            } else {
                idx++
            }
        }
        return -1
    }
}
