package edu.mlia.access;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lab_accounts")
class Account {
    @Id
    String username;

    @Column(nullable = false)
    String passwordHash;

    @ManyToMany
    @JoinTable(name = "lab_account_roles", joinColumns = @JoinColumn(name = "username"),
        inverseJoinColumns = @JoinColumn(name = "role_name"))
    Set<Role> roles = new HashSet<>();

    protected Account() {}

    Account(String username, String passwordHash, Set<Role> roles) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.roles.addAll(roles);
    }
}
