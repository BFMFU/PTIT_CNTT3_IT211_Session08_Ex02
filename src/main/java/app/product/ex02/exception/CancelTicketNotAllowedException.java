package app.product.ex02.exception;

public class CancelTicketNotAllowedException extends RuntimeException {
    public CancelTicketNotAllowedException(String message) {
        super(message);
    }
}

