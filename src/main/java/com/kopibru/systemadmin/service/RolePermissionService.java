package com.kopibru.systemadmin.service;

import com.kopibru.systemadmin.dto.MasterAdminPermissionResponse;
import com.kopibru.systemadmin.dto.RolePermissionRequest;
import com.kopibru.systemadmin.dto.RolePermissionResponse;
import com.kopibru.systemadmin.exception.DuplicateRolePermissionException;
import com.kopibru.systemadmin.exception.ResourceNotFoundException;
import com.kopibru.systemadmin.model.Permission;
import com.kopibru.systemadmin.model.Role;
import com.kopibru.systemadmin.model.RolePermission;
import com.kopibru.systemadmin.model.RolePermissionId;
import com.kopibru.systemadmin.model.UserAccount;
import com.kopibru.systemadmin.repository.PermissionRepository;
import com.kopibru.systemadmin.repository.RolePermissionRepository;
import com.kopibru.systemadmin.repository.RoleRepository;
import com.kopibru.systemadmin.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
public class RolePermissionService {

    static final String MASTER_ADMIN_LIBRARY_ID = "MASTER_ADMIN";
    static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    private static final Logger log = LoggerFactory.getLogger(RolePermissionService.class);

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserAccountRepository userAccountRepository;

    public RolePermissionService(RoleRepository roleRepository,
                                 PermissionRepository permissionRepository,
                                 RolePermissionRepository rolePermissionRepository,
                                 UserAccountRepository userAccountRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Adds every permission in the request to one role.
     * The same roleId may be saved again later with different permission ids.
     * Each roleId + permissionId pair is unique. Nothing is saved if any id is missing or already assigned.
     */
    @Transactional
    public RolePermissionResponse assign(RolePermissionRequest request) {
        Long roleId = request.getRoleId();
        List<Long> permissionIds = request.getPermissionIds();
        log.info("Assigning permissionIds={} to roleId={}", permissionIds, roleId);

        if (permissionIds.size() != new HashSet<>(permissionIds).size()) {
            throw new IllegalArgumentException("permissionIds must not contain duplicates");
        }
        if (!roleRepository.existsById(roleId)) {
            throw new ResourceNotFoundException("Role with roleId '" + roleId + "' not found");
        }
        for (Long permissionId : permissionIds) {
            if (!permissionRepository.existsById(permissionId)) {
                throw new ResourceNotFoundException(
                        "Permission with permissionId '" + permissionId + "' not found");
            }
        }
        for (Long permissionId : permissionIds) {
            if (rolePermissionRepository.existsById(new RolePermissionId(roleId, permissionId))) {
                throw new DuplicateRolePermissionException(
                        "Role " + roleId + " already has permission " + permissionId);
            }
        }
        for (Long permissionId : permissionIds) {
            rolePermissionRepository.save(new RolePermission(new RolePermissionId(roleId, permissionId)));
        }

        log.info("Assigned permissionIds={} to roleId={}", permissionIds, roleId);
        return new RolePermissionResponse(roleId, permissionIds);
    }

    /**
     * Grants every permission row to the role held by libraryId MASTER_ADMIN.
     * That user must be SUPER_ADMIN. Pairs that are already stored are left in place.
     */
    @Transactional
    public MasterAdminPermissionResponse assignAllToMasterAdmin() {
        log.info("Assigning all permissions to libraryId={}", MASTER_ADMIN_LIBRARY_ID);
        UserAccount user = userAccountRepository.findByLibraryId(MASTER_ADMIN_LIBRARY_ID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with libraryId '" + MASTER_ADMIN_LIBRARY_ID + "' not found"));
        if (!SUPER_ADMIN_ROLE.equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "User " + MASTER_ADMIN_LIBRARY_ID + " is not a SUPER_ADMIN");
        }
        Role role = roleRepository.findByRoleName(SUPER_ADMIN_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role '" + SUPER_ADMIN_ROLE + "' not found"));
        List<Long> permissionIds = permissionRepository.findAll().stream()
                .map(Permission::getPermissionId)
                .sorted(Comparator.naturalOrder())
                .toList();
        if (permissionIds.isEmpty()) {
            throw new IllegalArgumentException("No permissions are available to assign");
        }
        for (Long permissionId : permissionIds) {
            RolePermissionId id = new RolePermissionId(role.getRoleId(), permissionId);
            if (!rolePermissionRepository.existsById(id)) {
                rolePermissionRepository.save(new RolePermission(id));
            }
        }
        log.info("Assigned {} permissions to libraryId={} roleId={}",
                permissionIds.size(), MASTER_ADMIN_LIBRARY_ID, role.getRoleId());
        return new MasterAdminPermissionResponse(
                user.getLibraryId(), role.getRoleId(), role.getRoleName(), permissionIds);
    }
}
