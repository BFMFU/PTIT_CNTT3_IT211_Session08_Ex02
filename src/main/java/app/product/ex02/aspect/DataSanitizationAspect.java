package app.product.ex02.aspect;

import app.product.ex02.model.dto.BookTicketRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class DataSanitizationAspect {

    @Pointcut("execution(* app.product.ex02.service.TicketService.bookTicket(..))")
    public void bookTicketPointcut() {}

    @Around("bookTicketPointcut()")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("DataSanitizationAspect: Processing @Around advice");

        // Get method arguments
        Object[] args = joinPoint.getArgs();

        // Check if first argument is BookTicketRequest
        if (args.length > 0 && args[0] instanceof BookTicketRequest) {
            BookTicketRequest request = (BookTicketRequest) args[0];

            // Log original passenger name
            String originalName = request.getPassengerName();
            log.info("Original passenger name: '{}'", originalName);

            // Sanitize: trim spaces and convert to uppercase
            if (originalName != null && !originalName.isEmpty()) {
                String sanitizedName = originalName.trim().toUpperCase();
                request.setPassengerName(sanitizedName);

                // Log sanitized passenger name
                log.info("Sanitized passenger name: '{}'", sanitizedName);

                // Update the argument in the array
                args[0] = request;
            }
        }

        // Proceed with modified arguments
        return joinPoint.proceed(args);
    }
}

