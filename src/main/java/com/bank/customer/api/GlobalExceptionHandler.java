package com.bank.customer.api;

import com.bank.customer.api.dto.ApiError;
import com.bank.customer.application.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NoEncontradoException.class) ResponseEntity<ApiError> notFound(RuntimeException e,HttpServletRequest r) { return build(HttpStatus.NOT_FOUND,e.getMessage(),r,Map.of()); }
    @ExceptionHandler(ConflictoException.class) ResponseEntity<ApiError> conflict(RuntimeException e,HttpServletRequest r) { return build(HttpStatus.CONFLICT,e.getMessage(),r,Map.of()); }
    @ExceptionHandler({ValidacionException.class,ConstraintViolationException.class}) ResponseEntity<ApiError> badRequest(Exception e,HttpServletRequest r) { return build(HttpStatus.BAD_REQUEST,e.getMessage(),r,Map.of()); }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e,HttpServletRequest r) {
        Map<String,String> details=new TreeMap<>(); e.getBindingResult().getFieldErrors().forEach(x->details.putIfAbsent(x.getField(),x.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST,"La solicitud contiene campos inválidos",r,details);
    }
    @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ApiError> constraint(DataIntegrityViolationException e,HttpServletRequest r) { return build(HttpStatus.CONFLICT,"Violación de una restricción de unicidad o integridad",r,Map.of()); }
    @ExceptionHandler(HttpMessageNotReadableException.class) ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e,HttpServletRequest r) { return build(HttpStatus.BAD_REQUEST,"JSON inválido o incompleto",r,Map.of()); }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class) ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException e,HttpServletRequest r) { return build(HttpStatus.BAD_REQUEST,"Parámetro con formato inválido: " + e.getName(),r,Map.of()); }
    @ExceptionHandler(Exception.class) ResponseEntity<ApiError> unexpected(Exception e,HttpServletRequest r) { return build(HttpStatus.INTERNAL_SERVER_ERROR,"Error interno del servidor",r,Map.of()); }
    private ResponseEntity<ApiError> build(HttpStatus status,String message,HttpServletRequest r,Map<String,String> details) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(),status.value(),status.getReasonPhrase(),message,r.getRequestURI(),details));
    }
}
