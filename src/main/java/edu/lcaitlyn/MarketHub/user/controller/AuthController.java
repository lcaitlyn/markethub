package edu.lcaitlyn.MarketHub.user.controller;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.user.dto.AuthResponseDto;
import edu.lcaitlyn.MarketHub.user.dto.LoginRequestDto;
import edu.lcaitlyn.MarketHub.user.dto.RegisterRequestDto;
import edu.lcaitlyn.MarketHub.user.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequestDto requestDto
    ) {

        AuthResponseDto responseDto = authService.register(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequestDto loginDto,
            HttpSession httpSession
    ) {

        AuthResponseDto responseDto = authService.login(loginDto, httpSession);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responseDto);
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/me")
    public ResponseEntity<?> profile(
            // todo исправить NPE. Типо если не залогинен и как-то чел попал сюда, то тут будет NPE
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        return ResponseEntity.ok(
                new AuthResponseDto(
                        userDetails.getId(),
                        userDetails.getEmail(),
                        userDetails.getName()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpSession session
    ) {
        SecurityContextHolder.clearContext();
        session.removeAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
