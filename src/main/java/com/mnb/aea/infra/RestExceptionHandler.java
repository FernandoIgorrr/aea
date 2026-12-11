package com.mnb.aea.infra;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.mnb.aea.exceptions.AnuncioNotFoundException;
import com.mnb.aea.exceptions.AreaNotFoundException;
import com.mnb.aea.exceptions.EncerrarAnuncioAtivoErroException;
import com.mnb.aea.exceptions.CPFJaExisteException;
import com.mnb.aea.exceptions.UsuarioEmailNotFoundException;
import com.mnb.aea.exceptions.UsuarioNotFoundException;
import com.mnb.aea.exceptions.CandidatoNotFoundException;
import com.mnb.aea.exceptions.CandidaturaInativaException;
import com.mnb.aea.exceptions.ContaDesativadaException;
import com.mnb.aea.exceptions.EmailJaExisteExcpetion;
import com.mnb.aea.exceptions.ErroAoApagarCurriculoException;
import com.mnb.aea.exceptions.ErroAoSalvarCurriculoException;
import com.mnb.aea.exceptions.SolicitarRedefinicaoTipoErroException;

@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    //private static final Logger log = LoggerFactory.getLogger(com.mnb.aea.infra.RestExceptionHandler.class);


    @ExceptionHandler(AnuncioNotFoundException.class)
    private ResponseEntity<ErrorResponse> anuncioNotFoundHandler(AnuncioNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(), // "Not Found"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(UsuarioEmailNotFoundException.class)
    private ResponseEntity<ErrorResponse> usuarioEmailNotFoundHandler(UsuarioEmailNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(), // "Not Found"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(CandidatoNotFoundException.class)
    private ResponseEntity<ErrorResponse> candidatolNotFoundHandler(CandidatoNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(), // "Not Found"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(UsuarioNotFoundException.class)
    private ResponseEntity<ErrorResponse> usuarioNotFoundHandler(UsuarioNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(), // "Not Found"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(ContaDesativadaException.class)
    private ResponseEntity<ErrorResponse> contaDesativadaHandler(ContaDesativadaException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.LOCKED.value(),
                HttpStatus.LOCKED.getReasonPhrase(), // "Locked"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.LOCKED).body(errorResponse);
    }

    @ExceptionHandler(EmailJaExisteExcpetion.class)
    private ResponseEntity<ErrorResponse> emailJaExisteHandler(EmailJaExisteExcpetion exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(), // "Conflict"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(CPFJaExisteException.class)
    private ResponseEntity<ErrorResponse> cpfJaExisteHandler(CPFJaExisteException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(), // "Conflict"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

      @ExceptionHandler(SolicitarRedefinicaoTipoErroException.class)
    private ResponseEntity<ErrorResponse> solicitarRedefinicaoTipoErroHandler(SolicitarRedefinicaoTipoErroException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(), // "Conflict"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
    
    @ExceptionHandler(CandidaturaInativaException.class)
    private ResponseEntity<ErrorResponse> candidaturaInativaHandler(CandidaturaInativaException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(), // "Conflict"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
   
    @ExceptionHandler(ErroAoSalvarCurriculoException.class)
    private ResponseEntity<ErrorResponse> erroAoSalvarCurriculoHandler(ErroAoSalvarCurriculoException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), // "Internal Server Error"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(ErroAoApagarCurriculoException.class)
    private ResponseEntity<ErrorResponse> erroAoApagarCurriculoHandler(ErroAoApagarCurriculoException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), // "Internal Server Error"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(EncerrarAnuncioAtivoErroException.class)
    private ResponseEntity<ErrorResponse> encerrarAnuncioAtivoHandler(EncerrarAnuncioAtivoErroException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(), // "Bad Request"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler(AreaNotFoundException.class)
    private ResponseEntity<ErrorResponse> areaNotFoundHandler(AreaNotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(), // "Bad Request"
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
