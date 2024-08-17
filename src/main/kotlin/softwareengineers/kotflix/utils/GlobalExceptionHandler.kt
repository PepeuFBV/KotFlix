package softwareengineers.kotflix.utils

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus

@ControllerAdvice // Com @ControllerAdvice, você pode capturar e tratar exceções lançadas por qualquer controlador da sua aplicação de forma centralizada.
// Isso significa que, em vez de colocar métodos de tratamento de exceções em cada controlador individualmente, você pode definir todos esses tratamentos em uma única classe.
class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ResponseEntity<String> { // captura exceções do tipo (IllegalArgumentException) em qualquer controller
        return ResponseEntity(ex.message, HttpStatus.BAD_REQUEST) // retorna um resposta HTTP
    }

    // Adicionar mais handlers para outras exceções se necessário
}
