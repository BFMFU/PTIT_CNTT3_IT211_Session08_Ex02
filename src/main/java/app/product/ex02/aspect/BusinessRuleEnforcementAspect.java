package app.product.ex02.aspect;


import app.product.ex02.exception.CancelTicketNotAllowedException;
import app.product.ex02.exception.TicketNotFoundException;
import app.product.ex02.model.entity.Flight;
import app.product.ex02.model.entity.Ticket;
import app.product.ex02.repository.FlightRepository;
import app.product.ex02.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class BusinessRuleEnforcementAspect {
    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;

    @Pointcut("execution(* app.product.ex02.service.TicketService.cancelTicket(..))")
    public void cancelTicketPointcut() {}

    @Before("cancelTicketPointcut()")
    public void enforceBusinessRule(JoinPoint joinPoint) {
        log.info("BusinessRuleEnforcementAspect: Executing @Before advice");

        Object[] args = joinPoint.getArgs();

        if (args.length > 0) {
            Long ticketId = (Long) args[0];
            log.info("Checking business rule for ticket: {}", ticketId);

            Ticket ticket = ticketRepository.findByIdAndStatus(ticketId, "BOOKED")
                .orElseThrow(() -> new TicketNotFoundException(
                    "Booked ticket not found with id: " + ticketId));

            Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException(
                    "Flight not found with id: " + ticket.getFlightId()));

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime departureTime = flight.getDepartureTime();

            long hoursUntilDeparture = ChronoUnit.HOURS.between(now, departureTime);
            log.info("Hours until departure: {}", hoursUntilDeparture);

            if (hoursUntilDeparture < 24) {
                log.error("Cannot cancel ticket: Flight departs in {} hours (less than 24 hours)",
                    hoursUntilDeparture);
                throw new CancelTicketNotAllowedException(
                    "Cannot cancel ticket: Flight departs in " + hoursUntilDeparture +
                    " hours (less than 24 hours). Policy: Only cancel 24 hours before departure.");
            }

            log.info("Business rule passed: Ticket can be cancelled");
        }
    }
}

