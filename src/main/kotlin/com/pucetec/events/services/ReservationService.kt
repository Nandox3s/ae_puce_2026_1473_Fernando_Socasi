package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation
import com.pucetec.events.entities.ReservationStatus
import com.pucetec.events.exceptions.*
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val attendeeRepository: AttendeeRepository,
    private val eventRepository: EventRepository
) {
    private companion object {
        const val MAX_ACTIVE_RESERVATIONS = 4
        const val ATTENDEE_NOT_FOUND_MESSAGE = "Attendee not found"
        const val EVENT_NOT_FOUND_MESSAGE = "Event not found"
        const val SOLD_OUT_MESSAGE = "The event is sold out"
        const val RESERVATION_LIMIT_MESSAGE = "Attendee cannot have more than 4 active reservations"
        const val RESERVATION_NOT_FOUND_MESSAGE = "Reservation not found"
        const val RESERVATION_ALREADY_CANCELLED_MESSAGE = "Reservation is already cancelled"
    }

    @Transactional
    fun createReservation(request: ReservationRequest): ReservationResponse {
        val attendee = findAttendee(request.attendeeId)
        val event = findEvent(request.eventId)

        ensureTicketsAvailable(event)
        ensureReservationLimitNotExceeded(attendee.id!!)

        event.availableTickets -= 1
        eventRepository.save(event)

        val reservation = Reservation(
            attendee = attendee,
            event = event,
            status = ReservationStatus.ACTIVE,
            createdAt = LocalDateTime.now()
        )
        return reservationRepository.save(reservation).toResponse()
    }

    @Transactional
    fun cancelReservation(id: Long) {
        val reservation = findReservation(id)

        if (reservation.status == ReservationStatus.CANCELLED) {
            throw ReservationAlreadyCancelledException(RESERVATION_ALREADY_CANCELLED_MESSAGE)
        }

        reservation.status = ReservationStatus.CANCELLED
        reservation.event.availableTickets += 1
        eventRepository.save(reservation.event)
        reservationRepository.save(reservation)
    }

    @Transactional(readOnly = true)
    fun getAllReservations(): List<ReservationResponse> {
        return reservationRepository.findAll().map { it.toResponse() }
    }

    private fun findAttendee(attendeeId: Long) = attendeeRepository.findById(attendeeId)
        .orElseThrow { AttendeeNotFoundException(ATTENDEE_NOT_FOUND_MESSAGE) }

    private fun findEvent(eventId: Long) = eventRepository.findById(eventId)
        .orElseThrow { EventNotFoundException(EVENT_NOT_FOUND_MESSAGE) }

    private fun findReservation(reservationId: Long) = reservationRepository.findById(reservationId)
        .orElseThrow { ReservationNotFoundException(RESERVATION_NOT_FOUND_MESSAGE) }

    private fun ensureTicketsAvailable(event: com.pucetec.events.entities.Event) {
        if (event.availableTickets <= 0) {
            throw SoldOutException(SOLD_OUT_MESSAGE)
        }
    }

    private fun ensureReservationLimitNotExceeded(attendeeId: Long) {
        val activeReservations = reservationRepository.countByAttendeeIdAndStatus(attendeeId, ReservationStatus.ACTIVE)
        if (activeReservations >= MAX_ACTIVE_RESERVATIONS) {
            throw ReservationLimitExceededException(RESERVATION_LIMIT_MESSAGE)
        }
    }
}
