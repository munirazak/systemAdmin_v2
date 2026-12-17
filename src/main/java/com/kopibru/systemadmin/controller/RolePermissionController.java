package com.kopibru.systemadmin.controller;

import com.kopibru.systemadmin.dto.RolePermissionRequest;
import com.kopibru.systemadmin.dto.RolePermissionResponse;
import com.kopibru.systemadmin.service.RolePermissionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/role-permissions")
public class RolePermissionController {

    private static final Logger log = LoggerFactory.getLogger(RolePermissionController.class);

    private final RolePermissionService rolePermissionService;

    public RolePermissionController(RolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
    }

    /**
     * Grant one or more permissions to a role. Internal only: callers must send
     * {@code X-Internal-Api-Key}. Public clients use IndexShelf, which allows SUPER_ADMIN only.
     * The same roleId may be sent again with different permission ids.
     */
    @PostMapping
    public ResponseEntity<RolePermissionResponse> assign(@Valid @RequestBody RolePermissionRequest request) {
        log.info("POST /api/role-permissions roleId={} permissionIds={}",
                request.getRoleId(), request.getPermissionIds());
        RolePermissionResponse assigned = rolePermissionService.assign(request);
        log.info("Role permissions saved roleId={} permissionIds={}",
                assigned.getRoleId(), assigned.getPermissionIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(assigned);
    }
}
