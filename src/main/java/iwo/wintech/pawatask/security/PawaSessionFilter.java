package iwo.wintech.pawatask.security;

import iwo.wintech.pawatask.exception.ErrorException;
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
        final String userId = Optional.ofNullable(request.getHeader(PersistenceCommons.USER_ID))
                .or(() -> Optional.ofNullable(request.getHeader(PersistenceCommons.USER_UUID)))
                .orElseThrow(() -> new IllegalArgumentException("User id or uuid header is missing"));
        final String token = Optional.ofNullable(request.getHeader(PersistenceCommons.TOKEN_HEADER))
                .or(() -> {
                    return Arrays.stream(request.getCookies())
                            .filter(c -> PersistenceCommons.TOKEN_HEADER.equals(c.getName()))
                            .map(Cookie::getValue)
                            .findFirst();
                }).orElseThrow(() -> new IllegalArgumentException("Token header is missing"));

        final PawaUserAuthentication authenticatedUser = sessionService.getUserFromSession(token)
                .filter(x -> userId.equals(x.userId().toString()))
                .map(u -> new PawaUserAuthentication(u, true))
                .orElseThrow(() -> new IllegalArgumentException("User session not found"));

        SecurityContextHolder.getContext().setAuthentication(authenticatedUser);

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(final HttpServletRequest request) throws ServletException {
        final String path = request.getServletPath();
        return path.startsWith("/auth/");
    }
}
