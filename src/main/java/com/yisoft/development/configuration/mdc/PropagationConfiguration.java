package com.yisoft.development.configuration.mdc;

import io.micrometer.context.ContextRegistry;
import jakarta.annotation.PostConstruct;
import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;

import static com.yisoft.development.domain.constant.Constant.PATH;
import static com.yisoft.development.domain.constant.Constant.TRACE_ID;

@Configuration
public class PropagationConfiguration {

    @PostConstruct
    public void registerMdcAccessors(){
        ContextRegistry.getInstance()
                .registerThreadLocalAccessor(
                        TRACE_ID,
                        () -> MDC.get(TRACE_ID),
                        valueTraceId -> MDC.put(TRACE_ID, valueTraceId),
                        () -> MDC.remove(TRACE_ID)
                );
        ContextRegistry.getInstance()
                .registerThreadLocalAccessor(
                        PATH,
                        () -> MDC.get(PATH),
                        path -> MDC.put(PATH, path),
                        () -> MDC.remove(PATH)
                );
    }
}
