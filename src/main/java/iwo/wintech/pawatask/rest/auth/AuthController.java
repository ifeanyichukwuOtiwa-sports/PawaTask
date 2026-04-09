package iwo.wintech.pawatask.rest.auth;

import iwo.wintech.pawatask.entity.PawaUser;
import iwo.wintech.pawatask.exception.UnauthorizedException;
import iwo.wintech.pawatask.persistence.common.PersistenceCommons;
import iwo.wintech.pawatask.persistence.dto.PawaUserDto;
import iwo.wintech.pawatask.persistence.user.PawaUserMapper;
import iwo.wintech.pawatask.persistence.user.PawaUserRepository;
import iwo.wintech.pawatask.service.auth.SessionService;
import iwo.wintech.pawatask.service.dto.LoginDto;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@RequiredArgsConstructor
@RestController
@RequestMapping(value = "/auth")
public class AuthController {
    private final SessionService sessionService;
    private final PasswordEncoder passwordEncoder;
    private final PawaUserRepository userRepository;
    private final PawaUserMapper mapper;
    private final Supplier<UUID> uuidSupplier;


    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginDto login, final HttpServletResponse httpResponse) {
        final PawaUser user = userRepository.findByUsername(login.username())
                .filter(u -> passwordEncoder.matches(login.password(), u.password()))
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        final PawaUserDto dto = mapper.toDto(user);
        final String token = sessionService.createSession(dto);
        final Cookie cookie = new Cookie("x-pawa-token", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(1800);
        cookie.setPath("/");
        httpResponse.addCookie(cookie);
        return LoginResponse.builder()
                .token(token)
                .userId(user.id().toString())
                .username(user.username())
                .build();
    }

    @PostMapping("/register")
    public void register(@RequestBody RegisterDto register) {
        final PawaUser user = PawaUser.builder()
                .id(uuidSupplier.get())
                .firstName(register.firstName())
                .lastName(register.lastName())
                .username(register.username())
                .password(passwordEncoder.encode(register.password()))
                .build();
        userRepository.save(user);
    }

    @PostMapping("/logout")
    public void logout(final HttpServletRequest request, final HttpServletResponse response) {
        final String token = Optional.ofNullable(request.getHeader(PersistenceCommons.TOKEN_HEADER))
                .or(() -> {
                    final Cookie[] cookies = request.getCookies();
                    if (cookies == null) return Optional.empty();
                    return Arrays.stream(cookies)
                            .filter(c -> PersistenceCommons.TOKEN_HEADER.equals(c.getName()))
                            .map(Cookie::getValue)
                            .findFirst();
                }).orElseThrow(() -> new UnauthorizedException("No active session found"));

        sessionService.invalidateSession(token);

        final Cookie cookie = getCookie();
        response.addCookie(cookie);
    }

    private Cookie getCookie() {
        final Cookie cookie = new Cookie(PersistenceCommons.TOKEN_HEADER, null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        return cookie;
    }
}
