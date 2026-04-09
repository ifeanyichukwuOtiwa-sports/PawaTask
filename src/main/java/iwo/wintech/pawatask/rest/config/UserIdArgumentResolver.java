package iwo.wintech.pawatask.rest.config;

import iwo.wintech.pawatask.exception.UnauthorizedException;
import iwo.wintech.pawatask.persistence.dto.PawaUserDto;
import iwo.wintech.pawatask.security.PawaUserAuthentication;
import iwo.wintech.pawatask.service.auth.SessionService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class UserIdArgumentResolver implements HandlerMethodArgumentResolver {

    private final SessionService sessionService;

    @Override
    public boolean supportsParameter(final MethodParameter parameter) {
        return parameter.getParameterType().equals(UUID.class) &&
               ("userId".equals(parameter.getParameterName()) || "userUuid".equals(parameter.getParameterName()));
    }

    @Override
    public @Nullable Object resolveArgument(final MethodParameter parameter,
                                            @Nullable final ModelAndViewContainer mavContainer,
                                            final NativeWebRequest webRequest,
                                            @Nullable final WebDataBinderFactory binderFactory) {
        return currentUser()
                .map(PawaUserDto::userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    private Optional<PawaUserDto> currentUser() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(PawaUserAuthentication.class::isInstance)
                .map(PawaUserAuthentication.class::cast)
                .filter(PawaUserAuthentication::isAuthenticated)
                .map(PawaUserAuthentication::user);
    }
}
