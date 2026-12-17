package com.kopibru.systemadmin.service;

import com.kopibru.systemadmin.dto.RolePermissionRequest;
import com.kopibru.systemadmin.dto.RolePermissionResponse;
import com.kopibru.systemadmin.exception.DuplicateRolePermissionException;
import com.kopibru.systemadmin.exception.ResourceNotFoundException;
import com.kopibru.systemadmin.model.RolePermission;
import com.kopibru.systemadmin.repository.PermissionRepository;
import com.kopibru.systemadmin.repository.RolePermissionRepository;
import com.kopibru.systemadmin.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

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
}
