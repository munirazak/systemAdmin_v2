package com.kopibru.systemadmin.repository;

import com.kopibru.systemadmin.model.RolePermission;
import com.kopibru.systemadmin.model.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
}
