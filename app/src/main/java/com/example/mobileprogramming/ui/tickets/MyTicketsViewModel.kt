package com.example.mobileprogramming.ui.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobileprogramming.AppContainer
import com.example.mobileprogramming.data.file.csvToTickets
import com.example.mobileprogramming.data.file.ticketsToCsv
import com.example.mobileprogramming.data.model.Ticket
import com.example.mobileprogramming.data.repository.TicketRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

data class MyTicketsUiState(
    val waiting: List<Ticket> = emptyList(),
    val served: List<Ticket> = emptyList()
) {
    val isEmpty: Boolean
        get() = waiting.isEmpty() && served.isEmpty()
}

class MyTicketsViewModel(
    private val repository: TicketRepository
) : ViewModel() {

    val uiState: StateFlow<MyTicketsUiState> = repository.getAllTicketsStream()
        .map { tickets ->
            MyTicketsUiState(
                waiting = tickets.filter { !it.isServed },
                served = tickets.filter { it.isServed }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MyTicketsUiState()
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun exportTickets(outputStream: OutputStream?) {
        viewModelScope.launch {
            try {
                val tickets = repository.getAllTicketsStream().first()
                withContext(Dispatchers.IO) {
                    outputStream?.use { it.write(ticketsToCsv(tickets).toByteArray()) }
                        ?: throw IOException("No file")
                }
                _message.value = "Exported ${tickets.size} tickets"
            } catch (exception: IOException) {
                _message.value = "Could not export tickets"
            }
        }
    }

    fun importTickets(inputStream: InputStream?) {
        viewModelScope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    inputStream?.use { it.bufferedReader().readText() }
                        ?: throw IOException("No file")
                }
                val tickets = csvToTickets(text)
                tickets.forEach { ticket ->
                    repository.insertTicket(ticket.copy(id = 0, number = repository.getNextNumber()))
                }
                _message.value = "Imported ${tickets.size} tickets"
            } catch (exception: IOException) {
                _message.value = "Could not import tickets"
            }
        }
    }

    fun messageShown() {
        _message.value = null
    }

    fun markServed(ticket: Ticket) {
        viewModelScope.launch {
            repository.updateTicket(ticket.copy(isServed = true))
        }
    }

    fun deleteTicket(ticket: Ticket) {
        viewModelScope.launch {
            repository.deleteTicket(ticket)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { MyTicketsViewModel(AppContainer.ticketRepository) }
        }
    }
}