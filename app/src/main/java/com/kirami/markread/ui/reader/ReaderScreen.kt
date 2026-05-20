package com.kirami.markread.ui.reader

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kirami.markread.ui.components.MarkdownViewer
import com.kirami.markread.ui.theme.AppStrings
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    documentId: String,
    onNavigateBack: () -> Unit,
    viewModel: ReaderViewModel = koinViewModel { parametersOf(documentId) }
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it); viewModel.onClearError() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = false,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(AppStrings.toc, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (uiState.tableOfContents.isEmpty()) {
                        Text(AppStrings.noToc, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn {
                            items(uiState.tableOfContents) { item ->
                                Text(
                                    text = item.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.onTocItemClick(item)
                                            scope.launch { drawerState.close() }
                                        }
                                        .padding(start = ((item.level - 1) * 16).dp, top = 8.dp, bottom = 8.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = { Text(uiState.document?.title ?: AppStrings.reading, maxLines = 1) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, AppStrings.back)
                        }
                    },
                    actions = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.AutoMirrored.Filled.List, AppStrings.toc)
                        }
                        uiState.document?.let { doc ->
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, doc.content)
                                    putExtra(Intent.EXTRA_SUBJECT, doc.title)
                                }
                                context.startActivity(Intent.createChooser(intent, AppStrings.share))
                            }) {
                                Icon(Icons.Default.Share, AppStrings.share)
                            }
                        }
                        IconButton(onClick = { viewModel.toggleFontSlider() }) {
                            Icon(Icons.Default.TextFields, AppStrings.font)
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                AnimatedVisibility(
                    visible = uiState.showFontSlider,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FormatSize, null, modifier = Modifier.width(24.dp))
                            Slider(
                                value = uiState.fontSize,
                                onValueChange = { viewModel.onFontSizeChange(it) },
                                valueRange = 12f..24f,
                                steps = 6,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${uiState.fontSize.toInt()}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(32.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(AppStrings.lineSpacing, modifier = Modifier.width(32.dp), style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = uiState.lineSpacing,
                                onValueChange = { viewModel.onLineSpacingChange(it) },
                                valueRange = 1f..2.5f,
                                steps = 6,
                                modifier = Modifier.weight(1f)
                            )
                            Text("%.1f".format(uiState.lineSpacing), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(32.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { viewModel.toggleSepiaMode() }) {
                            Text(if (uiState.isSepiaMode) AppStrings.sepiaOn else AppStrings.sepiaOff)
                        }
                        }
                    }
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.document != null) {
                    val bgColor = if (uiState.isSepiaMode) Color(0xFFF5ECD7) else Color.White
                    MarkdownViewer(
                        markdown = uiState.document?.content ?: "",
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = uiState.fontSize,
                        lineSpacing = uiState.lineSpacing,
                        backgroundColor = bgColor,
                        scrollToHeading = uiState.scrollTargetHeading,
                        initialScrollProgress = uiState.initialScrollProgress,
                        onScrollProgress = { viewModel.onReadingProgressChange(it) }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(uiState.error ?: AppStrings.docNotFound, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}