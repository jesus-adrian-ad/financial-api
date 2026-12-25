package com.yisoft.development.domain.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageConstant {

    // Web Message
    public static final String TRACE_ID_NULL_EMPTY = "X-Trace-Id header cannot be null or empty";
    public static final String TRACE_ID_INVALID_FORMAT = "Invalid UUID format, please try again using a valid UUID";
    public static final String BODY_REQUIRED = "Request body cannot be empty";
    public static final String BODY_INVALID = "The request body has invalid fields";

    // Title Message
    public static final String TRACE_ID_EXCEPTION_TITLE = "Trace Id Filter Exception";
    public static final String VALIDATION_EXCEPTION_TITLE = "Validation Exception";

}
