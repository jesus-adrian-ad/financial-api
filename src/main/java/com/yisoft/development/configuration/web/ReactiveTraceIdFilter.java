package com.yisoft.development.configuration.web;

import com.yisoft.development.domain.exception.CustomException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import static com.yisoft.development.domain.constant.Constant.*;
import static com.yisoft.development.domain.constant.MessageConstant.*;
import static com.yisoft.development.domain.regex.RegularExpresion.UUID_REGEX;

@Configuration
@Order(-1)
public class ReactiveTraceIdFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain){
        String traceIdHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(TRACE_ID_HEADER_KEY);

        String validTraceId = validateTraceIdFromHeaders(traceIdHeader);

        // Put TraceId Into Header Response
        exchange.getResponse()
                .getHeaders()
                .set(TRACE_ID_HEADER_KEY, validTraceId);

        return chain.filter(exchange)
                .contextWrite(ctx -> ctx
                        .put(TRACE_ID, validTraceId)
                        .put(PATH, exchange.getRequest().getURI().getPath())
                );
    }

    public String validateTraceIdFromHeaders(String traceId){
        if (StringUtils.isBlank(traceId)) {
            throw new CustomException(TRACE_ID_EXCEPTION_TITLE, TRACE_ID_NULL_EMPTY, HttpStatus.BAD_REQUEST.value());
        }

        if (!UUID_REGEX.matcher(traceId).matches()){
            throw new CustomException(TRACE_ID_EXCEPTION_TITLE, TRACE_ID_INVALID_FORMAT, HttpStatus.BAD_REQUEST.value());
        }

        return traceId;
    }
}
