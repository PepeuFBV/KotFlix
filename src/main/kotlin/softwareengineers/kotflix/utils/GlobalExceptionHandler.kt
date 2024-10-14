package softwareengineers.kotflix.exception

import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import org.springframework.security.authentication.LockedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.server.ResponseStatusException
import java.time.format.DateTimeParseException
import java.util.NoSuchElementException

@ControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatusException(ex: ResponseStatusException): ResponseEntity<String> {
        logger.error("ResponseStatusException: ${ex.reason}", ex)
        return ResponseEntity(ex.reason, ex.statusCode)
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentialsException(ex: BadCredentialsException): ResponseEntity<String> {
        logger.error("BadCredentialsException: ${ex.message}", ex)
        return ResponseEntity("Credenciais inválidas", HttpStatus.UNAUTHORIZED)
    }

    @ExceptionHandler(DisabledException::class)
    fun handleDisabledException(ex: DisabledException): ResponseEntity<String> {
        logger.error("DisabledException: ${ex.message}", ex)
        return ResponseEntity("Conta desativada", HttpStatus.UNAUTHORIZED)
    }

    @ExceptionHandler(LockedException::class)
    fun handleLockedException(ex: LockedException): ResponseEntity<String> {
        logger.error("LockedException: ${ex.message}", ex)
        return ResponseEntity("Conta bloqueada", HttpStatus.UNAUTHORIZED)
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNoSuchElementException(ex: NoSuchElementException): ResponseEntity<String> {
        logger.error("NoSuchElementException: ${ex.message}", ex)
        return ResponseEntity(ex.message, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<String> {
        logger.error("Exception: ${ex.message}", ex)
        return ResponseEntity("Erro interno no servidor", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ResponseEntity<String> {
        return ResponseEntity(ex.message, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(NullPointerException::class)
    fun handleNullPointerException(ex: NullPointerException): ResponseEntity<String> {
        return ResponseEntity("Um erro inesperado ocorreu. Por favor, tente novamente mais tarde.", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(HttpClientErrorException::class)
    fun handleHttpClientErrorException(ex: HttpClientErrorException): ResponseEntity<String> {
        return ResponseEntity(ex.message, ex.statusCode)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolationException(ex: DataIntegrityViolationException): ResponseEntity<String> {
        return ResponseEntity("Dados inválidos ou violação de integridade. Verifique os dados e tente novamente.", HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(ex: MethodArgumentNotValidException): ResponseEntity<String> {
        val errors = ex.bindingResult.allErrors.joinToString("; ") { it.defaultMessage ?: "Erro desconhecido" }
        return ResponseEntity("Erros de validação: $errors", HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(HttpServerErrorException::class)
    fun handleHttpServerErrorException(ex: HttpServerErrorException): ResponseEntity<String> {
        return ResponseEntity(ex.message, ex.statusCode)
    }

    @ExceptionHandler(UnsupportedOperationException::class)
    fun handleUnsupportedOperationException(ex: UnsupportedOperationException): ResponseEntity<String> {
        return ResponseEntity("Operação não suportada.", HttpStatus.NOT_IMPLEMENTED)
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalStateException(ex: IllegalStateException): ResponseEntity<String> {
        return ResponseEntity("Estado da aplicação inválido. Por favor, tente novamente mais tarde.", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(DateTimeParseException::class)
    fun handleDateTimeParseException(ex: DateTimeParseException): ResponseEntity<String> {
        return ResponseEntity("Formato de data inválido. Por favor, verifique e tente novamente.", HttpStatus.BAD_REQUEST)
    }

}