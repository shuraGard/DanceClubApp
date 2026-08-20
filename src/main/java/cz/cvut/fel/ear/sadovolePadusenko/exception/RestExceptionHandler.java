package cz.cvut.fel.ear.sadovolePadusenko.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<String> handleUsernameAlreadyExistsException(UsernameAlreadyExistsException e) {
        // Возвращаем HTTP 409 и текст исключения
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }


}
