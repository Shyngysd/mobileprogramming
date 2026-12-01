package com.example.mobileprogramming.work

import com.example.mobileprogramming.data.model.Ticket

fun moveQueueForward(tickets: List<Ticket>): List<Ticket> =
    tickets
        .filter { !it.isServed && it.peopleAhead > 0 }
        .map { it.copy(peopleAhead = it.peopleAhead - 1) }

fun hasPeopleAhead(tickets: List<Ticket>): Boolean =
    tickets.any { !it.isServed && it.peopleAhead > 0 }