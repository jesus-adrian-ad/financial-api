package com.yisoft.development.domain.record;

import org.springframework.http.codec.HttpMessageWriter;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.ViewResolver;

import java.util.List;

public record JsonContext(List<HttpMessageWriter<?>> messageWriters) implements ServerResponse.Context {

    @Override
    public List<ViewResolver> viewResolvers() {
        return List.of();
    }
}
