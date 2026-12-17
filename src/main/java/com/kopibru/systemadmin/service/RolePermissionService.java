package com.kopibru.systemadmin.service;

import com.kopibru.systemadmin.dto.RolePermissionRequest;
import com.kopibru.systemadmin.dto.RolePermissionResponse;
import com.kopibru.systemadmin.exception.DuplicateRolePermissionException;
import com.kopibru.systemadmin.exception.ResourceNotFoundException;
import com.kopibru.systemadmin.model.RolePermission;
import com.kopibru.systemadmin.model.RolePermissionId;
import com.kopibru.systemadmin.repository.PermissionRepository;
import com.kopibru.systemadmin.repository.RolePermissionRepository;
import com.kopibru.systemadmin.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class RolePermissionService {

    private static final Logger log = LoggerFactory.getLogger(RolePermissionService.class);

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public RolePermissionService(RoleRepository roleRepository,
                                 PermissionRepository permissionRepository,
                                 RolePermissionRepository rolePermissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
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
}
