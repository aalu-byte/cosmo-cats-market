package com.cosmocats.market.security;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;

import java.io.IOException;

final class ProblemResponseWriter {

    private ProblemResponseWriter() {
    }

    static void write(HttpServletResponse response, HttpStatus status, String type,
                      String title, String detail, String instance) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"type\":\"" + escape(type) + "\","
                        + "\"title\":\"" + escape(title) + "\","
                        + "\"status\":" + status.value() + ","
                        + "\"detail\":\"" + escape(detail) + "\","
                        + "\"instance\":\"" + escape(instance) + "\"}");
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
