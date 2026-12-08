package com.servicehub.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String BASE = "urn:servicehub:problem:";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest req) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("field", f.getField(),
                        "message", f.getDefaultMessage() == null ? "inválido" : f.getDefaultMessage()))
                .toList();
        ProblemDetail pd = build(400, "validation-error", "Dados inválidos",
                "Um ou mais campos estão inválidos.", req);
        pd.setProperty("errors", errors);
        return respond(pd);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleUnreadable(HttpMessageNotReadableException ex,
                                                          HttpServletRequest req) {
        return respond(build(400, "validation-error", "Dados inválidos",
                "Corpo da requisição malformado ou com valor inválido (confira o JSON e os valores de enum).", req));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleStatus(ResponseStatusException ex, HttpServletRequest req) {
        int status = ex.getStatusCode().value();
        String reason = ex.getReason() == null ? "" : ex.getReason();
        String slug;
        String title;
        switch (status) {
            case 400 -> { slug = "validation-error"; title = "Dados inválidos"; }
            case 401 -> { slug = "unauthorized"; title = "Não autenticado"; }
            case 403 -> { slug = "forbidden"; title = "Acesso negado"; }
            case 404 -> { slug = "not-found"; title = "Recurso não encontrado"; }
            case 409 -> {
                if (reason.startsWith("E-mail já cadastrado")) {
                    slug = "email-already-exists";
                    title = "E-mail já cadastrado";
                } else if (reason.startsWith("Não é possível mudar de")) {
                    slug = "invalid-transition";
                    title = "Transição de status inválida";
                } else {
                    slug = "business-rule";
                    title = "Regra de negócio violada";
                }
            }
            default -> { slug = "business-rule"; title = "Requisição não atendida"; }
        }
        return respond(build(status, slug, title, reason.isBlank() ? title : reason, req));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        return respond(build(403, "forbidden", "Acesso negado",
                "Você não tem permissão para acessar este recurso.", req));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException ex, HttpServletRequest req) {
        return respond(build(401, "unauthorized", "Não autenticado",
                "Credenciais inválidas, conta inativa ou token inválido/expirado.", req));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResource(NoResourceFoundException ex, HttpServletRequest req) {
        return respond(build(404, "not-found", "Recurso não encontrado",
                "A rota solicitada não existe.", req));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleMethod(HttpRequestMethodNotSupportedException ex,
                                                      HttpServletRequest req) {
        return respond(build(405, "method-not-allowed", "Método não permitido",
                "O método HTTP não é suportado nesta rota.", req));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, HttpServletRequest req) {
        log.error("Erro inesperado em {}", req.getRequestURI(), ex);
        return respond(build(500, "internal-error", "Erro interno",
                "Erro inesperado. Informe o X-Request-Id ao suporte.", req));
    }

    private ProblemDetail build(int status, String slug, String title, String detail, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                org.springframework.http.HttpStatus.valueOf(status), detail);
        pd.setType(URI.create(BASE + slug));
        pd.setTitle(title);
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("timestamp", Instant.now().toString());
        return pd;
    }

    private ResponseEntity<ProblemDetail> respond(ProblemDetail pd) {
        return ResponseEntity.status(pd.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }
}