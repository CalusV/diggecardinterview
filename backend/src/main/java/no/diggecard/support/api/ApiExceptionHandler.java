package no.diggecard.support.api;

import no.diggecard.support.application.TicketNotFoundException;
import no.diggecard.support.infrastructure.TicketStorageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> validationError(MethodArgumentNotValidException exception) {
        var fieldError = exception.getBindingResult().getFieldError();
        String field = fieldError == null ? null : fieldError.getField();
        String message = fieldError == null ? "Ugyldig forespørsel" : fieldError.getDefaultMessage();
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message, field);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiErrorResponse> unreadableRequest() {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Ugyldig JSON eller status", null);
    }

    @ExceptionHandler(TicketNotFoundException.class)
    ResponseEntity<ApiErrorResponse> ticketNotFound(TicketNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", exception.getMessage(), null);
    }

    @ExceptionHandler(TicketStorageException.class)
    ResponseEntity<ApiErrorResponse> storageError(TicketStorageException exception) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_ERROR", "Kunne ikke lagre eller lese data", null);
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String error, String message, String field) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(status.value(), error, message, field));
    }
}
