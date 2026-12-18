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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RolePermissionServiceTest {

    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private RolePermissionRepository rolePermissionRepository;
    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private RolePermissionService rolePermissionService;

    @Test
    void assign_savesEveryPermissionForTheRole() {
        when(roleRepository.existsById(2L)).thenReturn(true);
        when(permissionRepository.existsById(1L)).thenReturn(true);
        when(permissionRepository.existsById(2L)).thenReturn(true);
        when(rolePermissionRepository.existsById(any())).thenReturn(false);

        RolePermissionResponse result = rolePermissionService.assign(
                new RolePermissionRequest(2L, List.of(1L, 2L)));

        assertThat(result.getRoleId()).isEqualTo(2L);
        assertThat(result.getPermissionIds()).containsExactly(1L, 2L);
        ArgumentCaptor<RolePermission> captor = ArgumentCaptor.forClass(RolePermission.class);
        verify(rolePermissionRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(saved -> saved.getId().getPermissionId())
                .containsExactly(1L, 2L);
        assertThat(captor.getAllValues())
                .extracting(saved -> saved.getId().getRoleId())
                .containsOnly(2L);
    }

    @Test
    void assign_throwsWhenRoleMissing() {
        when(roleRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> rolePermissionService.assign(new RolePermissionRequest(9L, List.of(1L))))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("roleId '9'");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assign_throwsWhenAnyPermissionMissingAndSavesNothing() {
        when(roleRepository.existsById(2L)).thenReturn(true);
        when(permissionRepository.existsById(1L)).thenReturn(true);
        when(permissionRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> rolePermissionService.assign(new RolePermissionRequest(2L, List.of(1L, 9L))))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("permissionId '9'");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assign_throwsWhenAnyPairAlreadyExistsAndSavesNothing() {
        when(roleRepository.existsById(2L)).thenReturn(true);
        when(permissionRepository.existsById(1L)).thenReturn(true);
        when(permissionRepository.existsById(2L)).thenReturn(true);
        when(rolePermissionRepository.existsById(any())).thenReturn(false, true);

        assertThatThrownBy(() -> rolePermissionService.assign(new RolePermissionRequest(2L, List.of(1L, 2L))))
                .isInstanceOf(DuplicateRolePermissionException.class)
                .hasMessageContaining("already has permission");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assign_throwsWhenPermissionIdsRepeat() {
        assertThatThrownBy(() -> rolePermissionService.assign(new RolePermissionRequest(2L, List.of(1L, 1L))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("duplicates");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assignAllToMasterAdmin_savesMissingPermissions() {
        UserAccount user = new UserAccount();
        user.setLibraryId("MASTER_ADMIN");
        user.setRole("SUPER_ADMIN");
        Role role = new Role();
        role.setRoleId(1L);
        role.setRoleName("SUPER_ADMIN");
        Permission first = permission(2L);
        Permission second = permission(1L);
        when(userAccountRepository.findByLibraryId("MASTER_ADMIN")).thenReturn(Optional.of(user));
        when(roleRepository.findByRoleName("SUPER_ADMIN")).thenReturn(Optional.of(role));
        when(permissionRepository.findAll()).thenReturn(List.of(first, second));
        when(rolePermissionRepository.existsById(new RolePermissionId(1L, 1L))).thenReturn(true);
        when(rolePermissionRepository.existsById(new RolePermissionId(1L, 2L))).thenReturn(false);

        MasterAdminPermissionResponse result = rolePermissionService.assignAllToMasterAdmin();

        assertThat(result.getLibraryId()).isEqualTo("MASTER_ADMIN");
        assertThat(result.getRoleId()).isEqualTo(1L);
        assertThat(result.getRoleName()).isEqualTo("SUPER_ADMIN");
        assertThat(result.getPermissionIds()).containsExactly(1L, 2L);
        verify(rolePermissionRepository, times(1)).save(any(RolePermission.class));
    }

    @Test
    void assignAllToMasterAdmin_throwsWhenUserMissing() {
        when(userAccountRepository.findByLibraryId("MASTER_ADMIN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rolePermissionService.assignAllToMasterAdmin())
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("MASTER_ADMIN");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assignAllToMasterAdmin_throwsWhenUserIsNotSuperAdmin() {
        UserAccount user = new UserAccount();
        user.setLibraryId("MASTER_ADMIN");
        user.setRole("ADMIN");
        when(userAccountRepository.findByLibraryId("MASTER_ADMIN")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> rolePermissionService.assignAllToMasterAdmin())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not a SUPER_ADMIN");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assignAllToMasterAdmin_throwsWhenRoleMissing() {
        UserAccount user = new UserAccount();
        user.setLibraryId("MASTER_ADMIN");
        user.setRole("SUPER_ADMIN");
        when(userAccountRepository.findByLibraryId("MASTER_ADMIN")).thenReturn(Optional.of(user));
        when(roleRepository.findByRoleName("SUPER_ADMIN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rolePermissionService.assignAllToMasterAdmin())
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("SUPER_ADMIN");
        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    void assignAllToMasterAdmin_throwsWhenNoPermissionsExist() {
        UserAccount user = new UserAccount();
        user.setLibraryId("MASTER_ADMIN");
        user.setRole("SUPER_ADMIN");
        Role role = new Role();
        role.setRoleId(1L);
        role.setRoleName("SUPER_ADMIN");
        when(userAccountRepository.findByLibraryId("MASTER_ADMIN")).thenReturn(Optional.of(user));
        when(roleRepository.findByRoleName("SUPER_ADMIN")).thenReturn(Optional.of(role));
        when(permissionRepository.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> rolePermissionService.assignAllToMasterAdmin())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No permissions");
        verify(rolePermissionRepository, never()).save(any());
    }

    private Permission permission(Long id) {
        Permission permission = new Permission();
        permission.setPermissionId(id);
        return permission;
    }
}
