package com.example.bootleg.service;

import com.example.bootleg.dto.LoginRequestDto;
import com.example.bootleg.dto.RegisterRequestDto;
import com.example.bootleg.dto.Tokens;
import com.example.bootleg.model.AppUser;
import com.example.bootleg.repository.UserRepository;
import com.example.bootleg.security.JwtService;
import com.example.bootleg.security.LoginAttemptService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AuthService {

    private static final String ACCESS_TOKEN_COOKIE = "access_token";

    private static final String REFRESH_TOKEN_COOKIE = "refresh_token";
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttemptService;

    @Value("${app.security.cookie-secure:false}")
    private boolean cookieSecure;

    @Value("${app.security.cookie-same-site:Lax}")
    private String cookieSameSite;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService, LoginAttemptService loginAttemptService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
    }

   /* // da togliere ora che cè il login con refresh
    public String login(LoginRequestDto request) {
        AppUser user = authenticate(request);
        return jwtService.generateToken(user);
    }
*/

    public Tokens loginWithRefresh(LoginRequestDto request, String ip) {
        AppUser user = authenticate(request, ip);

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new Tokens(accessToken, refreshToken);
    }


    public ResponseCookie buildRefreshTokenCookie(String token) {
        return ResponseCookie.from(REFRESH_TOKEN_COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/auth/refresh")
                .sameSite(cookieSameSite)
                .maxAge(7 * 24 * 60 * 60)
                .build();
    }

    public String refreshAccessToken(String refreshToken) {
        if (jwtService.isTokenExpired(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token scaduto");
        }

        String username = jwtService.extractUsername(refreshToken);

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        return jwtService.generateAccessToken(user);
    }


    public AppUser authenticate(LoginRequestDto request, String ip) {

        String key = buildRateLimitKey(request.getUsername(), ip);

        if (loginAttemptService.isBlocked(key)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Troppi tentativi. Riprova dopo."
            );
        }

        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    loginAttemptService.loginFailed(key);
                    return new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Credenziali errate"
                    );
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            loginAttemptService.loginFailed(key);
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenziali errate"
            );
        }

        loginAttemptService.loginSucceeded(key);

        return user;
    }


    public void register(RegisterRequestDto request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User già esistente");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");

        userRepository.save(user);
    }

    public ResponseCookie buildAccessTokenCookie(String token) {
        return ResponseCookie.from(ACCESS_TOKEN_COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite(cookieSameSite)
                .maxAge(jwtService.getJwtExpirationSeconds())
                .build();
    }

    public ResponseCookie clearAccessTokenCookie() {
        return ResponseCookie.from(ACCESS_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite(cookieSameSite)
                .maxAge(0)
                .build();
    }


    private String buildRateLimitKey(String username, String ip) {
        return username + ":" + ip;
    }


}