package app.product.ex02.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookTicketResponse {
    private Long ticketId;
    private String passengerName;
    private String flightNumber;
    private String status;
    private String message;
}

