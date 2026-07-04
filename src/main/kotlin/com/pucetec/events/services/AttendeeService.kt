package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.dto.AttendeeResponse
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AttendeeService(
    private val attendeeRepository: AttendeeRepository
) {
    private companion object {
        const val BLANK_FIELD_MESSAGE = "Name or email cannot be blank"
    }

    @Transactional
    fun createAttendee(request: AttendeeRequest): AttendeeResponse {
        validateRequest(request)
        return attendeeRepository.save(request.toEntity()).toResponse()
    }

    private fun validateRequest(request: AttendeeRequest) {
        if (request.name.isBlank() || request.email.isBlank()) {
            throw BlankFieldException(BLANK_FIELD_MESSAGE)
        }
    }
}
