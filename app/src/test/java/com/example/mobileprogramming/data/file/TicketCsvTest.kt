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

    @Test
    fun csvToTickets_readsExportedFile() {
        val tickets = listOf(ticket, ticket.copy(serviceName = "Cafe \"Kofe\", Abay", isServed = true))

        val result = csvToTickets(ticketsToCsv(tickets))

        assertEquals(tickets.map { it.copy(id = 0) }, result)
    }

    @Test
    fun csvToTickets_skipsBrokenLines() {
        val csv = """
            $TICKETS_CSV_HEADER
            osm-1,Bank,1,2,false,100
            only,three,fields
            osm-2,Cafe,abc,2,false,100
            osm-3,Clinic,3,0,true,300
        """.trimIndent()

        val result = csvToTickets(csv)

        assertEquals(listOf("osm-1", "osm-3"), result.map { it.serviceId })
    }
}