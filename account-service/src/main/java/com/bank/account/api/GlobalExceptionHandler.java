package com.bank.account.api;

import com.bank.account.api.dto.ApiError;
import com.bank.account.application.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NoEncontradoException.class) ResponseEntity<ApiError> notFound(RuntimeException e,HttpServletRequest r){return build(HttpStatus.NOT_FOUND,e.getMessage(),r,Map.of());}
    @ExceptionHandler(ConflictoException.class) ResponseEntity<ApiError> conflict(RuntimeException e,HttpServletRequest r){return build(HttpStatus.CONFLICT,e.getMessage(),r,Map.of());}
    @ExceptionHandler({ValidacionException.class,ConstraintViolationException.class,HandlerMethodValidationException.class}) ResponseEntity<ApiError> badRequest(Exception e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,e.getMessage(),r,Map.of());}
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e,HttpServletRequest r){
        Map<String,String> details=new TreeMap<>(); e.getBindingResult().getFieldErrors().forEach(x->details.putIfAbsent(x.getField(),x.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST,"La solicitud contiene campos inválidos",r,details);
    }
    @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ApiError> integrity(DataIntegrityViolationException e,HttpServletRequest r){return build(HttpStatus.CONFLICT,"Violación de una restricción de unicidad o integridad",r,Map.of());}
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,MissingServletRequestParameterException.class}) ResponseEntity<ApiError> malformed(Exception e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,"Solicitud inválida o parámetro requerido ausente/con formato incorrecto",r,Map.of());}
    @ExceptionHandler(Exception.class) ResponseEntity<ApiError> unexpected(Exception e,HttpServletRequest r){return build(HttpStatus.INTERNAL_SERVER_ERROR,"Error interno del servidor",r,Map.of());}
    private ResponseEntity<ApiError> build(HttpStatus s,String m,HttpServletRequest r,Map<String,String>d){return ResponseEntity.status(s).body(new ApiError(Instant.now(),s.value(),s.getReasonPhrase(),m,r.getRequestURI(),d));}
}
