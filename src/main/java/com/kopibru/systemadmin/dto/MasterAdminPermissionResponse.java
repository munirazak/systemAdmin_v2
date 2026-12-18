package com.kopibru.systemadmin.dto;

import java.util.List;

public class MasterAdminPermissionResponse {

    private String libraryId;
    private Long roleId;
    private String roleName;
    private List<Long> permissionIds;

    public MasterAdminPermissionResponse() {
    }

    public MasterAdminPermissionResponse(String libraryId, Long roleId, String roleName, List<Long> permissionIds) {
        this.libraryId = libraryId;
        this.roleId = roleId;
        this.roleName = roleName;
        this.permissionIds = permissionIds;
    }

    public String getLibraryId() {
        return libraryId;
    }

    public void setLibraryId(String libraryId) {
        this.libraryId = libraryId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
