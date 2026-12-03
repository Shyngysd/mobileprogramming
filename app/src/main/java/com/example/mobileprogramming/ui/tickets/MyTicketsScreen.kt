package com.example.mobileprogramming.ui.tickets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobileprogramming.data.model.Ticket
import com.example.mobileprogramming.ui.components.EmptyState
import com.example.mobileprogramming.ui.components.QueueTopBar
import com.example.mobileprogramming.ui.components.TicketCard
import com.example.mobileprogramming.ui.theme.MobileprogrammingTheme

@Composable
fun MyTicketsRoute(
    viewModel: MyTicketsViewModel,
    onBackClick: () -> Unit,
    onTicketClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportTickets(context.contentResolver.openOutputStream(uri))
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importTickets(context.contentResolver.openInputStream(uri))
        }
    }
    MyTicketsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onExportClick = { exportLauncher.launch("tickets.csv") },
        onImportClick = { importLauncher.launch(arrayOf("text/*")) },
        onTicketClick = onTicketClick,
        onServedClick = viewModel::markServed,
        onDeleteClick = viewModel::deleteTicket
    )
}

@Composable
fun MyTicketsScreen(
    uiState: MyTicketsUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onTicketClick: (Int) -> Unit,
    onServedClick: (Ticket) -> Unit,
    onDeleteClick: (Ticket) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            QueueTopBar(
                title = "My tickets",
                onBackClick = onBackClick,
                actions = {
                    TextButton(onClick = onImportClick) {
                        Text("Import")
                    }
                    TextButton(onClick = onExportClick, enabled = !uiState.isEmpty) {
                        Text("Export")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isEmpty) {
            EmptyState(
                icon = Icons.AutoMirrored.Filled.List,
                title = "No tickets yet",
                message = "Open a place and tap \"Join queue\" to get a ticket.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.waiting.isNotEmpty()) {
                    item { SectionTitle("Waiting (${uiState.waiting.size})") }
                    items(uiState.waiting, key = { it.id }) { ticket ->
                        TicketCard(
                            ticket = ticket,
                            onClick = { onTicketClick(ticket.id) },
                            onServedClick = { onServedClick(ticket) },
                            onDeleteClick = { onDeleteClick(ticket) }
                        )
                    }
                }
                if (uiState.served.isNotEmpty()) {
                    item { SectionTitle("History") }
                    items(uiState.served, key = { it.id }) { ticket ->
                        TicketCard(
                            ticket = ticket,
                            onClick = { onTicketClick(ticket.id) },
                            onServedClick = {},
                            onDeleteClick = { onDeleteClick(ticket) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun MyTicketsScreenPreview() {
    MobileprogrammingTheme {
        MyTicketsScreen(
            uiState = MyTicketsUiState(
                waiting = listOf(
                    Ticket(id = 1, serviceId = "city-clinic", serviceName = "City Clinic", number = 17, peopleAhead = 3)
                ),
                served = listOf(
                    Ticket(id = 2, serviceId = "coffee-point", serviceName = "Coffee Point", number = 5, peopleAhead = 0, isServed = true)
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onExportClick = {},
            onImportClick = {},
            onTicketClick = {},
            onServedClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun MyTicketsScreenEmptyPreview() {
    MobileprogrammingTheme {
        MyTicketsScreen(
            uiState = MyTicketsUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onExportClick = {},
            onImportClick = {},
            onTicketClick = {},
            onServedClick = {},
            onDeleteClick = {}
        )
    }
}