package ch.zli.m223.service;

import java.time.Duration;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;

import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.repository.ApplicationUserRepository;
import io.smallrye.jwt.build.Jwt;

@ApplicationScoped
public class AuthService {
    @Inject
    ApplicationUserRepository userRepository;

    public String login(String username, String password) {
        ApplicationUser user = userRepository.findByUsername(username)
            .filter(u -> u.getPassword().equals(password))
            .orElseThrow(() -> new NotAuthorizedException("Bearer"));

        return Jwt.upn(user.getUsername())
            .issuer("https://example.com/issuer")
            .groups(Set.of(user.getRole()))
            .expiresIn(Duration.ofHours(1))
            .sign();
    }
}
