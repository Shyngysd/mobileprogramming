package com.example.mobileprogramming.work

import com.example.mobileprogramming.data.model.Ticket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QueueProgressTest {

    private fun ticket(id: Int, peopleAhead: Int, isServed: Boolean = false) = Ticket(
        id = id,
        serviceId = "place-$id",
        serviceName = "Place $id",
        number = id,
        peopleAhead = peopleAhead,
        isServed = isServed
    )

    @Test
    fun moveQueueForward_decreasesPeopleAhead() {
        val result = moveQueueForward(listOf(ticket(1, 3), ticket(2, 1)))

        assertEquals(listOf(2, 0), result.map { it.peopleAhead })
    }

    @Test
    fun moveQueueForward_skipsServedAndFirstInLine() {
        val result = moveQueueForward(listOf(ticket(1, 0), ticket(2, 4, isServed = true), ticket(3, 2)))

        assertEquals(listOf(3), result.map { it.id })
        assertEquals(1, result.first().peopleAhead)
    }

    @Test
    fun hasPeopleAhead_isFalseWhenEveryoneIsFirst() {
        assertTrue(hasPeopleAhead(listOf(ticket(1, 2))))
        assertFalse(hasPeopleAhead(listOf(ticket(1, 0), ticket(2, 5, isServed = true))))
        assertFalse(hasPeopleAhead(emptyList()))
    }
}