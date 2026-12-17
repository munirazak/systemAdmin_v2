package com.kopibru.systemadmin.repository;

import com.kopibru.systemadmin.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
