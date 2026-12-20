package edu.mlia.access;

import org.springframework.data.jpa.repository.JpaRepository;

interface Roles extends JpaRepository<Role, String> {}
