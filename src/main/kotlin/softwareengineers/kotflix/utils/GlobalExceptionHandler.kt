package softwareengineers.kotflix.utils

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import java.time.format.DateTimeParseException

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ResponseEntity<String> {
        return ResponseEntity(ex.message, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNoSuchElementException(ex: NoSuchElementException): ResponseEntity<String> {
        return ResponseEntity(ex.message, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(NullPointerException::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleNullPointerException(ex: NullPointerException): ResponseEntity<String> {
        return ResponseEntity("Um erro inesperado ocorreu. Por favor, tente novamente mais tarde.", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(HttpClientErrorException::class)
    fun handleHttpClientErrorException(ex: HttpClientErrorException): ResponseEntity<String> {
        return ResponseEntity(ex.message, ex.statusCode)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDataIntegrityViolationException(ex: DataIntegrityViolationException): ResponseEntity<String> {
        return ResponseEntity("Dados inválidos ou violação de integridade. Verifique os dados e tente novamente.", HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleMethodArgumentNotValidException(ex: MethodArgumentNotValidException): ResponseEntity<String> {
        val errors = ex.bindingResult.allErrors.joinToString("; ") { it.defaultMessage ?: "Erro desconhecido" }
        return ResponseEntity("Erros de validação: $errors", HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(HttpServerErrorException::class)
    fun handleHttpServerErrorException(ex: HttpServerErrorException): ResponseEntity<String> {
        return ResponseEntity(ex.message, ex.statusCode)
    }

    @ExceptionHandler(UnsupportedOperationException::class)
    @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
    fun handleUnsupportedOperationException(ex: UnsupportedOperationException): ResponseEntity<String> {
        return ResponseEntity("Operação não suportada.", HttpStatus.NOT_IMPLEMENTED)
    }

    @ExceptionHandler(IllegalStateException::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleIllegalStateException(ex: IllegalStateException): ResponseEntity<String> {
        return ResponseEntity("Estado da aplicação inválido. Por favor, tente novamente mais tarde.", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(DateTimeParseException::class) // Handle DateTimeParseException
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDateTimeParseException(ex: DateTimeParseException): ResponseEntity<String> {
        return ResponseEntity("Formato de data inválido. Por favor, verifique e tente novamente.", HttpStatus.BAD_REQUEST)
    }

}