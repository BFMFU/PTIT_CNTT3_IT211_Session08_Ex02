package app.product.ex02.service;

import app.product.ex02.model.entity.Flight;
import app.product.ex02.model.entity.Ticket;
import app.product.ex02.model.dto.BookTicketRequest;
import app.product.ex02.model.dto.BookTicketResponse;
import app.product.ex02.model.dto.CancelTicketResponse;

import app.product.ex02.exception.*;
import app.product.ex02.repository.FlightRepository;
import app.product.ex02.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketService {
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public BookTicketResponse bookTicket(BookTicketRequest request) {
        log.info("Booking ticket for flight: {}, passenger: {}",
            request.getFlightNumber(), request.getPassengerName());

        // Find flight by flightNumber
        Flight flight = flightRepository.findByFlightNumber(request.getFlightNumber())
            .orElseThrow(() -> new InvalidFlightException(
                "Flight not found: " + request.getFlightNumber()));

        // Check available seats
        if (flight.getAvailableSeats() <= 0) {
            throw new NoAvailableSeatsException(
                "No available seats for flight: " + request.getFlightNumber());
        }

        // Create and save ticket
        Ticket ticket = new Ticket();
        ticket.setPassengerName(request.getPassengerName());
        ticket.setFlightId(flight.getId());
        ticket.setStatus("BOOKED");

        Ticket savedTicket = ticketRepository.save(ticket);

        // Decrease available seats
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        log.info("Ticket booked successfully: {}", savedTicket.getId());

        return new BookTicketResponse(
            savedTicket.getId(),
            savedTicket.getPassengerName(),
            request.getFlightNumber(),
            savedTicket.getStatus(),
            "Ticket booked successfully"
        );
    }

    @Transactional
    public CancelTicketResponse cancelTicket(Long ticketId) {
        log.info("Cancelling ticket: {}", ticketId);

        // Find ticket with status BOOKED
        Ticket ticket = ticketRepository.findByIdAndStatus(ticketId, "BOOKED")
            .orElseThrow(() -> new TicketNotFoundException(
                "Booked ticket not found with id: " + ticketId));

        // Update ticket status
        ticket.setStatus("CANCELED");
        Ticket updatedTicket = ticketRepository.save(ticket);

        Flight flight = flightRepository.findById(ticket.getFlightId())
            .orElseThrow(() -> new InvalidFlightException(
                "Flight not found with id: " + ticket.getFlightId()));

        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);

        log.info("Ticket cancelled successfully: {}", ticketId);

        return new CancelTicketResponse(
            updatedTicket.getId(),
            updatedTicket.getStatus(),
            "Ticket cancelled successfully"
        );
    }
}

