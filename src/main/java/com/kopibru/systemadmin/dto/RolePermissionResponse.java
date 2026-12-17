package com.kopibru.systemadmin.dto;

import java.util.List;

public class RolePermissionResponse {

    private Long roleId;
    private List<Long> permissionIds;

    public RolePermissionResponse() {
    }

    public RolePermissionResponse(Long roleId, List<Long> permissionIds) {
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
