package com.careerops.common.security;

import com.careerops.common.web.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class SecurityErrorResponseWriter {

    public void write(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String code,
            String message
    ) throws IOException {
        String requestId = resolveRequestId(request);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(RequestIdFilter.REQUEST_ID_HEADER, requestId);

        String json = """
                {"timestamp":"%s","status":%d,"code":"%s","message":"%s","path":"%s","requestId":"%s","fields":null}
                """.formatted(
                Instant.now(),
                status.value(),
                escape(code),
                escape(message),
                escape(request.getRequestURI()),
                escape(requestId == null ? "" : requestId)
        );

        response.getWriter().write(json);
    }

    private String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String resolveRequestId(HttpServletRequest request) {
        String requestId = RequestIdFilter.getRequestId(request);
        if (requestId != null && !requestId.isBlank()) {
            return requestId;
        }

        String headerValue = request.getHeader(RequestIdFilter.REQUEST_ID_HEADER);
        if (headerValue != null && !headerValue.isBlank()) {
            return headerValue;
        }

        return UUID.randomUUID().toString();
    }
}
