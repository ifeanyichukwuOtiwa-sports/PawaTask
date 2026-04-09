package iwo.wintech.pawatask.rest.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceFilter extends OncePerRequestFilter {
    private static final String TRACE_ID_KEY = "traceId";
    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {
        String traceId = UUID.randomUUID().toString();
        MDC.put(TRACE_ID_KEY, traceId);
        response.addHeader("x-trace-Id", traceId);
        executeAndRemoveTraceId(() -> filterChain.doFilter(request, response));
    }

    private void executeAndRemoveTraceId(final ThrowingRunnable runnable) throws ServletException, IOException {
        try {
            runnable.run();
        } finally {
            MDC.remove(TRACE_ID_KEY);
        }
    }

    private interface ThrowingRunnable {
        void run() throws ServletException, IOException;
    }
}
