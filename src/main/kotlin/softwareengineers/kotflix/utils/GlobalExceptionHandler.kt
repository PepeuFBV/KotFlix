package softwareengineers.kotflix.utils

// importes
//---------------------------------------------------------------------------------------------------------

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

//---------------------------------------------------------------------------------------------------------


@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException::class) // Se uma IllegalArgumentException for lançada, o método handleIllegalArgumentException será chamado
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ResponseEntity<String> {
        return ResponseEntity(ex.message, HttpStatus.BAD_REQUEST)
    }

    //---------------------------------------------------------------------------------------------------------


    @ExceptionHandler(NoSuchElementException::class) // Se uma NoSuchElementException for lançada, o método handleNoSuchElementException será chamado
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNoSuchElementException(ex: NoSuchElementException): ResponseEntity<String> {
        return ResponseEntity(ex.message, HttpStatus.NOT_FOUND)
    }

    //---------------------------------------------------------------------------------------------------------


    @ExceptionHandler(NullPointerException::class) // Se uma NullPointerException for lançada, o método handleNullPointerException será chamado
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleNullPointerException(ex: NullPointerException): ResponseEntity<String> {
        return ResponseEntity("Um erro inesperado ocorreu. Por favor, tente novamente mais tarde.", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    //---------------------------------------------------------------------------------------------------------


    @ExceptionHandler(HttpClientErrorException::class) // Se uma HttpClientErrorException for lançada, o método handleHttpClientErrorException será chamado
    fun handleHttpClientErrorException(ex: HttpClientErrorException): ResponseEntity<String> {
        return ResponseEntity(ex.message, ex.statusCode)
    }

    //---------------------------------------------------------------------------------------------------------

    @ExceptionHandler(DataIntegrityViolationException::class) // Se uma DataIntegrityViolationException for lançada, o método handleDataIntegrityViolationException será chamado
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDataIntegrityViolationException(ex: DataIntegrityViolationException): ResponseEntity<String> {
        return ResponseEntity("Dados inválidos ou violação de integridade. Verifique os dados e tente novamente.", HttpStatus.BAD_REQUEST)
    }

    //---------------------------------------------------------------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException::class) // Se uma MethodArgumentNotValidException for lançada, o método handleMethodArgumentNotValidException será chamado
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleMethodArgumentNotValidException(ex: MethodArgumentNotValidException): ResponseEntity<String> {
        val errors = ex.bindingResult.allErrors.joinToString("; ") { it.defaultMessage ?: "Erro desconhecido" }
        return ResponseEntity("Erros de validação: $errors", HttpStatus.BAD_REQUEST)
    }

    //---------------------------------------------------------------------------------------------------------

    @ExceptionHandler(HttpServerErrorException::class)  // Se uma HttpServerErrorException for lançada, o método handleHttpServerErrorException será chamado
    fun handleHttpServerErrorException(ex: HttpServerErrorException): ResponseEntity<String> {
        return ResponseEntity(ex.message, ex.statusCode)
    }

    //---------------------------------------------------------------------------------------------------------

    @ExceptionHandler(UnsupportedOperationException::class) // Se uma UnsupportedOperationException for lançada, o método handleUnsupportedOperationException será chamado
    @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
    fun handleUnsupportedOperationException(ex: UnsupportedOperationException): ResponseEntity<String> {
        return ResponseEntity("Operação não suportada.", HttpStatus.NOT_IMPLEMENTED)
    }

    //---------------------------------------------------------------------------------------------------------

    @ExceptionHandler(IllegalStateException::class) // Se uma IllegalStateException for lançada, o método handleIllegalStateException será chamado
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleIllegalStateException(ex: IllegalStateException): ResponseEntity<String> {
        return ResponseEntity("Estado da aplicação inválido. Por favor, tente novamente mais tarde.", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    //---------------------------------------------------------------------------------------------------------

    @ExceptionHandler(DateTimeParseException::class) // Adicionado handler para DateTimeParseException
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDateTimeParseException(ex: DateTimeParseException): ResponseEntity<String> {
        return ResponseEntity("Formato de data inválido. Por favor, verifique e tente novamente.", HttpStatus.BAD_REQUEST)
    }

    //---------------------------------------------------------------------------------------------------------
}