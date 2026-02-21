package iwo.wintech.pawatask.rest.config;

import iwo.wintech.pawatask.exception.ErrorException;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Optional;
import java.util.UUID;

public class UserIdArgumentResolver implements HandlerMethodArgumentResolver {

    private static final String USER_ID = "x-authorId";
    private static final String USER_UUID = "x-userUuid";

    @Override
    public boolean supportsParameter(final MethodParameter parameter) {
        return parameter.getParameterType().equals(UUID.class) &&
               (USER_ID.equals(parameter.getParameterName()) || USER_UUID.equals(parameter.getParameterName()));
    }

    @Override
    public @Nullable Object resolveArgument(final MethodParameter parameter,
                                            @Nullable final ModelAndViewContainer mavContainer,
                                            final NativeWebRequest webRequest,
                                            @Nullable final WebDataBinderFactory binderFactory) throws Exception {
        final String userIdHeader = Optional.ofNullable(webRequest.getHeader(USER_ID))
                .or(() -> Optional.ofNullable(webRequest.getHeader(USER_UUID)))
                .orElseThrow(ErrorException::new);
        return UUID.fromString(userIdHeader);
    }
}
