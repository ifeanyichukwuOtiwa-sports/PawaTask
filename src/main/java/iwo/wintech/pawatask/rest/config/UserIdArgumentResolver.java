package iwo.wintech.pawatask.rest.config;

import iwo.wintech.pawatask.exception.ErrorException;
import iwo.wintech.pawatask.persistence.dto.PawaUserDto;
import iwo.wintech.pawatask.service.auth.SessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static iwo.wintech.pawatask.persistence.common.PersistenceCommons.TOKEN_HEADER;
import static iwo.wintech.pawatask.persistence.common.PersistenceCommons.USER_ID;
import static iwo.wintech.pawatask.persistence.common.PersistenceCommons.USER_UUID;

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
                                            @Nullable final WebDataBinderFactory binderFactory) throws Exception {
        final String userIdHeader = Optional.ofNullable(webRequest.getHeader(USER_ID))
                .or(() -> Optional.ofNullable(webRequest.getHeader(USER_UUID)))
                .filter(Predicate.not(String::isBlank))
                .orElseThrow(ErrorException::new);
        return validateUserToken(webRequest)
                .filter(x -> userIdHeader.equals(x.userId().toString()))
                .map(PawaUserDto::userId)
                .orElseThrow(ErrorException::new);
    }

    private Optional<PawaUserDto> validateUserToken(final NativeWebRequest webRequest) {
        return Stream.<Supplier<Optional<String>>>of(() -> Optional.ofNullable(webRequest.getHeader(TOKEN_HEADER)), () -> extractCookieToken(webRequest))
                .map(Supplier::get)
                .flatMap(Optional::stream)
                .findFirst()
                .filter(Predicate.not(String::isBlank))
                .flatMap(sessionService::getUserFromSession);
    }

    private Optional<String> extractCookieToken(final NativeWebRequest webRequest) {
        return Optional.ofNullable(webRequest.getNativeRequest(HttpServletRequest.class))
                .map(HttpServletRequest::getCookies)
                .stream()
                .flatMap(Arrays::stream)
                .filter(cookie -> TOKEN_HEADER.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }
}
