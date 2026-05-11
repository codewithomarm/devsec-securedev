package com.devsec.secure_demo_api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)  // omit null fields – keeps responses clean
public class ErrorResponse {

    private int status;
    private String message;
    private Instant timestamp;

    /**
     * Per-field validation errors, e.g. {@code {"username": "must not be blank"}}.
     * Only populated for HTTP 422 (validation failures).
     */
    private Map<String, String> fieldErrors;
}

