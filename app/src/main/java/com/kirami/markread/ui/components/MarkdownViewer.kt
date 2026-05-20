package com.kirami.markread.ui.components

import android.text.style.BackgroundColorSpan
import android.text.style.TypefaceSpan
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.IndentedCodeBlock

@Composable
fun MarkdownViewer(
    markdown: String,
    modifier: Modifier = Modifier,
    fontSize: Float = 16f,
    lineSpacing: Float = 1.5f,
    backgroundColor: Color = Color.White,
    scrollToHeading: String? = null,
    initialScrollProgress: Float = 0f,
    onScrollProgress: ((Float) -> Unit)? = null
) {
    val context = LocalContext.current
    var restoreDone by remember { mutableStateOf(false) }

    val markwon = remember {
        io.noties.markwon.Markwon.builder(context)
            .usePlugin(io.noties.markwon.ext.strikethrough.StrikethroughPlugin.create())
            .usePlugin(io.noties.markwon.ext.tables.TablePlugin.create(context))
            .usePlugin(io.noties.markwon.image.ImagesPlugin.create())
            .usePlugin(object : io.noties.markwon.AbstractMarkwonPlugin() {
                override fun configureSpansFactory(builder: io.noties.markwon.MarkwonSpansFactory.Builder) {
                    builder.setFactory(FencedCodeBlock::class.java) { _, _ ->
                        arrayOf<Any>(TypefaceSpan("monospace"), BackgroundColorSpan(0x1A000000))
                    }
                    builder.setFactory(IndentedCodeBlock::class.java) { _, _ ->
                        arrayOf<Any>(TypefaceSpan("monospace"), BackgroundColorSpan(0x1A000000))
                    }
                }
            })
            .build()
    }

    var lastScrollCallback by remember { mutableStateOf(0f) }
    var lastLayoutSize by remember { mutableStateOf(IntSize.Zero) }

    androidx.compose.runtime.key(markdown) {
        AndroidView(
            factory = { ctx ->
                TextView(ctx).apply {
                    setLineSpacing(0f, 1.5f)
                    markwon.setMarkdown(this, markdown)
                    setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                        if (scrollY != oldScrollY) {
                            val total = (layout?.height ?: height) - height
                            if (total > 0) {
                                val progress = (scrollY.toFloat() / total).coerceIn(0f, 1f)
                                if (kotlin.math.abs(progress - lastScrollCallback) >= 0.03f) {
                                    lastScrollCallback = progress
                                    onScrollProgress?.invoke(progress)
                                }
                            }
                        }
                    }
                }
            },
            update = { textView ->
                textView.textSize = fontSize
                textView.setLineSpacing(0f, lineSpacing)
                textView.setBackgroundColor(backgroundColor.toArgb())

                textView.post {
                    if (scrollToHeading != null) {
                        val text = textView.text?.toString() ?: return@post
                        val layout = textView.layout ?: return@post
                        val idx = text.indexOf(scrollToHeading)
                        if (idx >= 0) {
                            val line = layout.getLineForOffset(idx)
                            val maxScroll = (layout.height - textView.height).coerceAtLeast(0)
                            textView.scrollTo(0, layout.getLineTop(line).coerceAtMost(maxScroll))
                        }
                    } else if (!restoreDone && initialScrollProgress > 0f) {
                        val total = (textView.layout?.height ?: textView.height) - textView.height
                        if (total > 0) {
                            textView.scrollTo(0, (total * initialScrollProgress).toInt())
                            restoreDone = true
                        }
                    }
                }
            },
            modifier = modifier.fillMaxWidth()
        )
    }
}