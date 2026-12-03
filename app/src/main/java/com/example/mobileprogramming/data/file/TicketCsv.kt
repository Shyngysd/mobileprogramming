package com.example.mobileprogramming.data.file

import com.example.mobileprogramming.data.model.Ticket

const val TICKETS_CSV_HEADER = "service_id,service_name,number,people_ahead,is_served,created_at"

fun ticketsToCsv(tickets: List<Ticket>): String {
    val lines = tickets.map { ticket ->
        listOf(
            csvField(ticket.serviceId),
            csvField(ticket.serviceName),
            ticket.number.toString(),
            ticket.peopleAhead.toString(),
            ticket.isServed.toString(),
            ticket.createdAt.toString()
        ).joinToString(",")
    }
    return (listOf(TICKETS_CSV_HEADER) + lines).joinToString("\n")
}

private fun csvField(value: String): String =
    if (value.contains(',') || value.contains('"')) {
        "\"" + value.replace("\"", "\"\"") + "\""
    } else {
        value
    }

fun csvToTickets(csv: String): List<Ticket> =
    csv.lines()
        .filter { it.isNotBlank() && it != TICKETS_CSV_HEADER }
        .mapNotNull { line -> lineToTicket(line) }

private fun lineToTicket(line: String): Ticket? {
    val fields = splitCsvLine(line)
    if (fields.size != 6) return null
    return Ticket(
        serviceId = fields[0],
        serviceName = fields[1],
        number = fields[2].toIntOrNull() ?: return null,
        peopleAhead = fields[3].toIntOrNull() ?: return null,
        isServed = fields[4].toBooleanStrictOrNull() ?: return null,
        createdAt = fields[5].toLongOrNull() ?: return null
    )
}

private fun splitCsvLine(line: String): List<String> {
    val fields = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var index = 0
    while (index < line.length) {
        val char = line[index]
        when {
            char == '"' && inQuotes && index + 1 < line.length && line[index + 1] == '"' -> {
                current.append('"')
                index++
            }
            char == '"' -> inQuotes = !inQuotes
            char == ',' && !inQuotes -> {
                fields.add(current.toString())
                current.clear()
            }
            else -> current.append(char)
        }
        index++
    }
    fields.add(current.toString())
    return fields
}
