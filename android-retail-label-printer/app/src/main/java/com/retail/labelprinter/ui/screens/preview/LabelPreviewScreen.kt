package com.retail.labelprinter.ui.screens.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.retail.labelprinter.ui.common.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelPreviewScreen(
    viewModel: LabelPreviewViewModel,
    itemId: Long,
    onBack: () -> Unit
) {
    LaunchedEffect(itemId) { viewModel.load(itemId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedback) {
        when (val fb = state.feedback) {
            is PrintFeedback.Done -> {
                snackbarHostState.showSnackbar(fb.message)
                viewModel.clearFeedback()
            }
            is PrintFeedback.Failed -> {
                snackbarHostState.showSnackbar("Print failed: ${fb.message}")
                viewModel.clearFeedback()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Label preview") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        if (state.notFound) {
            EmptyState(
                title = "Item not found",
                subtitle = "This item may have been deleted.",
                modifier = Modifier.padding(inner)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Preview (${state.settings.labelWidthMm}mm)",
                style = MaterialTheme.typography.titleMedium
            )

            // Paper-like preview of the rendered label.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.ui.graphics.Color.White
                )
            ) {
                Text(
                    text = state.previewText.ifBlank { "…" },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = androidx.compose.ui.graphics.Color.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }

            // Copies selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Copies", style = MaterialTheme.typography.titleMedium)
                OutlinedIconButton(onClick = { viewModel.setCopies(state.copies - 1) }) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Fewer copies")
                }
                Text(
                    state.copies.toString(),
                    style = MaterialTheme.typography.headlineMedium
                )
                OutlinedIconButton(onClick = { viewModel.setCopies(state.copies + 1) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "More copies")
                }
            }

            Button(
                onClick = viewModel::print,
                enabled = state.feedback !is PrintFeedback.Printing && state.item != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.feedback is PrintFeedback.Printing) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("Printing…")
                } else {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Print ${state.copies} label${if (state.copies > 1) "s" else ""}")
                }
            }
        }
    }
}
