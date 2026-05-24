package app.product.ex02.controller;



import app.product.ex02.model.dto.BookTicketRequest;
import app.product.ex02.model.dto.BookTicketResponse;
import app.product.ex02.model.dto.CancelTicketResponse;
import app.product.ex02.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {
    private final TicketService ticketService;

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody BookTicketRequest request) {
        log.info("Received booking request: {}", request);

        if (request.getPassengerName() == null || request.getPassengerName().trim().isEmpty()) {
            log.error("Passenger name is empty or null");
            return ResponseEntity.badRequest()
                .body("Error: Passenger name cannot be empty");
        }

        try {
            BookTicketResponse response = ticketService.bookTicket(request);
            log.info("Booking successful: {}", response);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Booking failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Booking failed: " + e.getMessage());
        }
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<?> cancelTicket(@PathVariable Long ticketId) {
        log.info("Received cancellation request for ticket: {}", ticketId);

        try {
            CancelTicketResponse response = ticketService.cancelTicket(ticketId);
            log.info("Cancellation successful: {}", response);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Cancellation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Cancellation failed: " + e.getMessage());
        }
    }
}

