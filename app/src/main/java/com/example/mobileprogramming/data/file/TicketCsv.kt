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