package edu.mlia.access;
import jakarta.persistence.*;

@Entity
@Table(name = "lab_roles")
class Role {
    @Id
    String name;

    protected Role() {}

    Role(String name) { this.name = name; }
}
