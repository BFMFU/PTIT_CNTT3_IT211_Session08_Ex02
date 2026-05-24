package app.product.ex02.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelTicketResponse {
    private Long ticketId;
    private String status;
    private String message;
}

