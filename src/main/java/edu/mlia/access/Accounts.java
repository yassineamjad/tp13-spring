package edu.mlia.access;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface Accounts extends JpaRepository<Account, String> {
    @EntityGraph(attributePaths = "roles")
    Optional<Account> findByUsername(String username);
}
