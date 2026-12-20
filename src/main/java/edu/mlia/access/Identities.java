package edu.mlia.access;

import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
class Identities {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Profile("!jpa")
    UserDetailsService demoUsers(PasswordEncoder encoder,
            @Value("${lab.demo.reader-password}") String reader,
            @Value("${lab.demo.admin-password}") String admin) {
        return new InMemoryUserDetailsManager(
                User.withUsername("reader").password(encoder.encode(reader)).roles("USER").build(),
                User.withUsername("admin").password(encoder.encode(admin)).roles("USER", "ADMIN").build());
    }

    @Bean
    @Profile("jpa")
    UserDetailsService storedUsers(Accounts accounts) {
        return username -> accounts.findByUsername(username)
                .map(account -> User.withUsername(account.username).password(account.passwordHash)
                        .roles(account.roles.stream().map(role -> role.name).toArray(String[]::new)).build())
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable."));
    }

    @Bean
    @Profile("jpa")
    CommandLineRunner seed(Accounts accounts, Roles roles, PasswordEncoder encoder,
            @Value("${lab.demo.reader-password}") String reader,
            @Value("${lab.demo.admin-password}") String admin) {
        return args -> {
            Role user = roles.findById("USER").orElseGet(() -> roles.save(new Role("USER")));
            Role administrator = roles.findById("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            if (!accounts.existsById("reader")) {
                accounts.save(new Account("reader", encoder.encode(reader), Set.of(user)));
            }
            if (!accounts.existsById("admin")) {
                accounts.save(new Account("admin", encoder.encode(admin), Set.of(user, administrator)));
            }
        };
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }
}
