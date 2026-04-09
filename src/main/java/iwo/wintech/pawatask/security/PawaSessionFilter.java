package iwo.wintech.pawatask.security;

import iwo.wintech.pawatask.exception.UnauthorizedException;
import iwo.wintech.pawatask.persistence.common.PersistenceCommons;
import iwo.wintech.pawatask.service.auth.SessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class PawaSessionFilter extends OncePerRequestFilter {
    private final SessionService sessionService;

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {
        final String token = Optional.ofNullable(request.getHeader(PersistenceCommons.TOKEN_HEADER))
                .or(() -> {
                    if (request.getCookies() == null) return Optional.empty();
                    return Arrays.stream(request.getCookies())
                            .filter(c -> PersistenceCommons.TOKEN_HEADER.equals(c.getName()))
                            .map(Cookie::getValue)
                            .findFirst();
                }).orElseThrow(() -> new UnauthorizedException("Token header is missing"));

        final PawaUserAuthentication authenticatedUser = sessionService.getUserFromSession(token)
                .map(u -> new PawaUserAuthentication(u, true))
                .orElseThrow(() -> new UnauthorizedException("User session not found"));

        SecurityContextHolder.getContext().setAuthentication(authenticatedUser);

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(final HttpServletRequest request) {
        final String path = request.getServletPath();
        return path.startsWith("/auth/");
    }
}
