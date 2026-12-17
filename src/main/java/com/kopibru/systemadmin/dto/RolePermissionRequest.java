package com.kopibru.systemadmin.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RolePermissionRequest {

    @NotNull(message = "roleId is required")
    private Long roleId;

    @NotEmpty(message = "permissionIds is required")
    private List<@NotNull(message = "permissionId is required") Long> permissionIds;

    public RolePermissionRequest() {
    }

    public RolePermissionRequest(Long roleId, List<Long> permissionIds) {
        this.roleId = roleId;
        this.permissionIds = permissionIds;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
