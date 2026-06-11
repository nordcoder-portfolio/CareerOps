package com.careerops.common.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    public static final String ERROR_CODE_ATTRIBUTE = RestAuthenticationEntryPoint.class.getName() + ".ERROR_CODE";
    public static final String ERROR_MESSAGE_ATTRIBUTE = RestAuthenticationEntryPoint.class.getName() + ".ERROR_MESSAGE";

    private final SecurityErrorResponseWriter responseWriter;

    public RestAuthenticationEntryPoint(SecurityErrorResponseWriter responseWriter) {
        this.responseWriter = responseWriter;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {
        String code = resolveAttribute(request, ERROR_CODE_ATTRIBUTE, "UNAUTHORIZED");
        String message = resolveAttribute(request, ERROR_MESSAGE_ATTRIBUTE, "Authentication is required");
        responseWriter.write(request, response, HttpStatus.UNAUTHORIZED, code, message);
    }

    private String resolveAttribute(HttpServletRequest request, String attributeName, String defaultValue) {
        Object value = request.getAttribute(attributeName);
        return value instanceof String stringValue ? stringValue : defaultValue;
    }
}
