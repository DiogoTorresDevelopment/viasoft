package com.viasoft.product.shared.error;

import com.viasoft.product.shared.config.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.NestedRuntimeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handler global padronizando respostas de erro em RFC-7807 (Problem Details).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // --------- VALIDATION ---------

    /** @Valid em bodies (Bean Validation) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        ProblemDetail pd = baseProblem(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "Validation error", ex.getMessage(), req);
        Map<String, String> fields = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField,
                        DefaultMessageSourceResolvable::getDefaultMessage,
                        (a, b) -> a, LinkedHashMap::new));
        pd.setProperty("fields", fields);
        return pd;
    }

    /** @Validated em params/path (ConstraintViolation) */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        ProblemDetail pd = baseProblem(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, "Constraint violation", ex.getMessage(), req);
        Map<String, String> violations = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        v -> pathOf(v), ConstraintViolation::getMessage,
                        (a, b) -> a, LinkedHashMap::new));
        pd.setProperty("fields", violations);
        return pd;
    }

    // --------- DOMAIN / REGRAS ---------

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex, HttpServletRequest req) {
        return baseProblem(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Not Found", ex.getMessage(), req);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicate(DuplicateResourceException ex, HttpServletRequest req) {
        return baseProblem(HttpStatus.CONFLICT, ErrorCode.DUPLICATE, "Duplicate resource", ex.getMessage(), req);
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex, HttpServletRequest req) {
        return baseProblem(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "Conflict", ex.getMessage(), req);
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequest(BadRequestException ex, HttpServletRequest req) {
        return baseProblem(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "Bad request", ex.getMessage(), req);
    }

    // --------- INFRA / WEB ---------

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return baseProblem(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "Malformed JSON", causeOrMsg(ex), req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String detail = "Parâmetro inválido: '" + ex.getName() + "' esperava " +
                (ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "tipo adequado");
        return baseProblem(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "Type mismatch", detail, req);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        String detail = "Parâmetro obrigatório ausente: " + ex.getParameterName();
        return baseProblem(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "Missing parameter", detail, req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return baseProblem(HttpStatus.METHOD_NOT_ALLOWED, ErrorCode.BAD_REQUEST, "Method not allowed", ex.getMessage(), req);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        String detail = "Violação de integridade de dados (FK/único).";
        return baseProblem(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "Data integrity violation", detail, req);
    }

    // --------- FALLBACK ---------

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest req) {
        // Em produção você pode omitir detalhes sensíveis
        return baseProblem(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR, "Unexpected error", ex.getMessage(), req);
    }

    // --------- helpers ---------

    private ProblemDetail baseProblem(HttpStatus status, ErrorCode code, String title, String detail, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(title);
        pd.setDetail(detail);
        pd.setProperty("code", code.value());
        pd.setProperty("timestamp", Instant.now().toString());
        pd.setProperty("path", req.getRequestURI());
        // X-Correlation-Id (setado pelo filtro)
        String cid = (String) req.getAttribute(CorrelationIdFilter.HEADER);
        if (cid == null || cid.isBlank()) {
            cid = req.getHeader(CorrelationIdFilter.HEADER);
        }
        if (cid != null) pd.setProperty("correlationId", cid);
        return pd;
    }

    private static String causeOrMsg(Throwable ex) {
        return ((NestedRuntimeException) ex).getMostSpecificCause() != null ? ((NestedRuntimeException) ex).getMostSpecificCause().getMessage() : ex.getMessage();
    }

    private static String pathOf(ConstraintViolation<?> v) {
        return v.getPropertyPath() != null ? v.getPropertyPath().toString() : "<unknown>";
    }
}
