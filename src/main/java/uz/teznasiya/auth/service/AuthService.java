package uz.teznasiya.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.teznasiya.auth.dto.AuthResponse;
import uz.teznasiya.auth.dto.LoginRequest;
import uz.teznasiya.auth.dto.RegisterRequest;
import uz.teznasiya.user.model.User;
import uz.teznasiya.user.model.UserRole;
import uz.teznasiya.user.repository.UserRepository;

import java.math.RoundingMode;
import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final String issuer;
    private final long expirationSeconds;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, @Value("${spring.app.jwt.issuer}") String issuer, @Value("${spring.app.jwt.expiration-seconds}") long expiresAt, JwtEncoder jwtEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.issuer = issuer;
        this.expirationSeconds = expiresAt;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if ( userRepository.existsByPhone(request.phone()) ) {
            throw new IllegalStateException("Phone number is already registered");
        }

        if ( userRepository.existsByPinfl(request.pinfl()) ){
            throw new IllegalStateException("PINFL is already registered");
        }


        User user = new User();
        user.setFullname(request.fullName());
        user.setPhone(request.phone());
        user.setPinfl(request.pinfl());
        user.setMonthlyIncome(request.monthlyIncome().setScale(2, RoundingMode.HALF_EVEN));
        user.setRole(UserRole.CUSTOMER);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User saved = userRepository.save(user);

        return issueToken(saved);
    }


    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.
                findByPhone(request.phone()).
                orElseThrow(() -> new BadCredentialsException("Invalid phone number or password"));

        if ( !passwordEncoder.matches(request.password(), user.getPasswordHash()) ) {
            throw new BadCredentialsException("Invalid phone number or password");
        }

        return issueToken(user);
    }


    private AuthResponse issueToken(User user) {
        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .subject(user.getId().toString())
                .claim("phone", user.getPhone())
                .claim("role",user.getRole().name())
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResponse(token, "Bearer",expirationSeconds, user.getId(), user.getFullname(), user.getRole());
    }

}
