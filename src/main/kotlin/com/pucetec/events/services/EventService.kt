package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.dto.EventResponse
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.EventRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class EventService(
    private val eventRepository: EventRepository
) {
    private companion object {
        const val BLANK_FIELD_MESSAGE = "Name or venue cannot be blank"
        const val INVALID_CAPACITY_MESSAGE = "Total tickets must be at least 1"
        const val EVENT_NOT_FOUND_MESSAGE = "Event not found"
    }

    @Transactional
    fun createEvent(request: EventRequest): EventResponse {
        validateRequest(request)
        return eventRepository.save(request.toEntity()).toResponse()
    }

    @Transactional(readOnly = true)
    fun getAllEvents(): List<EventResponse> {
        return eventRepository.findAll().map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun getEventById(id: Long): EventResponse {
        val event = eventRepository.findById(id).orElseThrow { EventNotFoundException(EVENT_NOT_FOUND_MESSAGE) }
        return event.toResponse()
    }

    private fun validateRequest(request: EventRequest) {
        if (request.name.isBlank() || request.venue.isBlank()) {
            throw BlankFieldException(BLANK_FIELD_MESSAGE)
        }
        if (request.totalTickets < 1) {
            throw InvalidCapacityException(INVALID_CAPACITY_MESSAGE)
        }
    }
}
