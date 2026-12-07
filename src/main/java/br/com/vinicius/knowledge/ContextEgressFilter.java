package br.com.vinicius.knowledge;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

/** Limita os bytes realmente serializados pelo Spring, incluindo metadados e escapes. */
@Component
@Profile("contexto-api")
class ContextEgressFilter extends OncePerRequestFilter {
    private final int maxBytes;

    ContextEgressFilter(@Value("${ke.api.max-bytes-egress:50000}") int maxBytes) {
        if (maxBytes < 0) throw new IllegalArgumentException("Limite de egress negativo");
        this.maxBytes = maxBytes;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"/api/contexto".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        var buffered = new ContentCachingResponseWrapper(response);
        chain.doFilter(request, buffered);
        if (buffered.getContentSize() > maxBytes) {
            buffered.resetBuffer();
            buffered.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            buffered.setContentLength(0);
        }
        buffered.copyBodyToResponse();
    }
}
