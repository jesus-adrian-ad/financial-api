package com.yisoft.development.configuration.web;

import com.yisoft.development.domain.exception.CustomException;
import com.yisoft.development.domain.record.ErrorDetail;
import com.yisoft.development.domain.record.JsonContext;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import static com.yisoft.development.domain.constant.MessageConstant.BODY_INVALID;
import static com.yisoft.development.domain.constant.MessageConstant.VALIDATION_EXCEPTION_TITLE;

@Component
@Order(-2)
@Slf4j
public class GlobalWebExceptionHandler implements WebExceptionHandler {

    private final ServerResponse.Context context;

    public GlobalWebExceptionHandler(ServerCodecConfigurer codecs) {
        this.context = new JsonContext(codecs.getWriters());
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        return switch (ex) {
            case CustomException customException -> buildResponse(exchange, fromCustom(exchange, customException));
            case ConstraintViolationException violationException -> buildResponse(exchange, fromViolations(exchange, violationException));
            default -> Mono.error(ex);
        };
    }

    private ProblemDetail fromCustom(ServerWebExchange exchange, CustomException ex) {
        HttpStatusCode status = HttpStatusCode.valueOf(ex.getStatus());
        String detail = ex.getMessage();

        if (status.is5xxServerError()) {
            log.error("Internal Failure {}", exchange.getRequest().getPath(), ex);
            detail = "An error occurred while trying to process http entry.";
        }

        return baseProblem(exchange, status, ex.getTitle(), detail);
    }

    private ProblemDetail fromViolations(ServerWebExchange exchange, ConstraintViolationException ex) {
        List<ErrorDetail> errors = ex.getConstraintViolations().stream()
                .map(violation -> new ErrorDetail(violation.getPropertyPath().toString(), violation.getMessage()))
                .sorted(Comparator.comparing(ErrorDetail::field).thenComparing(ErrorDetail::message))
                .toList();

        ProblemDetail problem = baseProblem(exchange, HttpStatus.BAD_REQUEST, VALIDATION_EXCEPTION_TITLE, BODY_INVALID);
        problem.setProperty("errors", errors);
        return problem;
    }

    private ProblemDetail baseProblem(ServerWebExchange exchange, HttpStatusCode status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(exchange.getRequest().getURI().getHost()));
        problem.setInstance(URI.create(exchange.getRequest().getPath().toString()));
        problem.setTitle(title);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    private Mono<Void> buildResponse(ServerWebExchange exchange, ProblemDetail problem) {
        return ServerResponse.status(problem.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyValue(problem)
                .flatMap(response -> response.writeTo(exchange, context));
    }
}
