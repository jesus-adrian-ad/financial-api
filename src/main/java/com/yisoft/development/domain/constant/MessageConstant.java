package com.yisoft.development.domain.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageConstant {

    // Web Message
    public static final String TRACE_ID_NULL_EMPTY = "X-Trace-Id header cannot be null or empty";
    public static final String TRACE_ID_INVALID_FORMAT = "Invalid UUID format, please try again using a valid UUID";
}
