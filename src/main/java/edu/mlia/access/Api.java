package edu.mlia.access;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class Api {
    record Credentials(@NotBlank String username, @NotBlank String password) {}
    record Token(String accessToken, String tokenType, int expiresIn) {}
    private final AuthenticationManager manager;
    private final JwtEncoder encoder;
    private final String issuer;

    Api(AuthenticationManager manager, JwtEncoder encoder, @Value("${lab.jwt.issuer}") String issuer) {
        this.manager = manager;
        this.encoder = encoder;
        this.issuer = issuer;
    }

    @PostMapping("/auth/login")
    Token exchange(@Valid @RequestBody Credentials credentials) {
        try {
            var account = manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                    credentials.username(), credentials.password()));
            Instant now = Instant.now();
            int ttl = 300;
            var claims = JwtClaimsSet.builder().issuer(issuer).audience(List.of("mliaedu-lab"))
                    .subject(account.getName()).issuedAt(now).expiresAt(now.plusSeconds(ttl))
                    .claim("roles", account.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                    .build();
            return new Token(encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue(), "Bearer", ttl);
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides.");
        }
    }

    @GetMapping("/profile")
    Map<String, String> profile(Principal principal) {
        return Map.of("username", principal.getName());
    }

    @GetMapping("/admin")
    Map<String, String> admin(Principal principal) {
        return Map.of("username", principal.getName(), "role", "ADMIN");
    }
}
