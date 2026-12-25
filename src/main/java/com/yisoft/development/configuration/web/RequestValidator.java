package com.yisoft.development.configuration.web;

import com.yisoft.development.domain.exception.CustomException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Mono;

import java.util.Set;

import static com.yisoft.development.domain.constant.MessageConstant.BODY_REQUIRED;
import static com.yisoft.development.domain.constant.MessageConstant.VALIDATION_EXCEPTION_TITLE;

@Component
@RequiredArgsConstructor
public class RequestValidator {

    private final Validator validator;

    public <T> Mono<T> validBody(ServerRequest request, Class<T> type) {
        return request.bodyToMono(type)
                .switchIfEmpty(Mono.error(() -> new CustomException(
                        VALIDATION_EXCEPTION_TITLE, BODY_REQUIRED, HttpStatus.BAD_REQUEST.value())))
                .doOnNext(this::validate);
    }

    private <T> void validate(T body) {
        Set<ConstraintViolation<T>> violations = validator.validate(body);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
