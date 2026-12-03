package com.example.mobileprogramming.data.file

import com.example.mobileprogramming.data.model.Ticket
import org.junit.Assert.assertEquals
import org.junit.Test

class TicketCsvTest {

    private val ticket = Ticket(
        id = 1,
        serviceId = "osm-42",
        serviceName = "Halyk Bank",
        number = 7,
        peopleAhead = 3,
        isServed = false,
        createdAt = 1_700_000_000_000L
    )

    @Test
    fun ticketsToCsv_writesHeaderAndRows() {
        val csv = ticketsToCsv(listOf(ticket))

        assertEquals(
            "$TICKETS_CSV_HEADER\nosm-42,Halyk Bank,7,3,false,1700000000000",
            csv
        )
    }

    @Test
    fun ticketsToCsv_quotesNamesWithCommas() {
        val csv = ticketsToCsv(listOf(ticket.copy(serviceName = "Cafe \"Kofe\", Abay")))

        assertEquals(
            "osm-42,\"Cafe \"\"Kofe\"\", Abay\",7,3,false,1700000000000",
            csv.lines()[1]
        )
    }

    @Test
    fun ticketsToCsv_emptyListHasOnlyHeader() {
        assertEquals(TICKETS_CSV_HEADER, ticketsToCsv(emptyList()))
    }
}