package edu.lcaitlyn.MarketHub.user.service;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.UserRole;
import edu.lcaitlyn.MarketHub.user.dto.AuthResponseDto;
import edu.lcaitlyn.MarketHub.user.dto.LoginRequestDto;
import edu.lcaitlyn.MarketHub.user.dto.RegisterRequestDto;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authManager;

    @Transactional
    public AuthResponseDto register(RegisterRequestDto dto) {

        if (userRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already existed"
            );
        }

        User user = new User();
        user.setEmail(dto.email());
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setName(dto.name());
        user.setRoles(Set.of(UserRole.CUSTOMER));

        userRepository.save(user);

        return new AuthResponseDto(
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }

    @Transactional
    public AuthResponseDto login(LoginRequestDto dto, HttpSession session) {
        Authentication token;
        try {
            token = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dto.email(),
                            dto.password()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        SecurityContext context = SecurityContextHolder.getContext();

        context.setAuthentication(token);

        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext()
        );

        CustomUserDetails userDetails = (CustomUserDetails) token.getPrincipal();
        return new AuthResponseDto(
                userDetails.getId(),
                userDetails.getEmail(),
                userDetails.getName()
        );
    }
}
