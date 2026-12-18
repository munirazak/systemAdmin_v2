package com.kopibru.systemadmin.controller;

import com.kopibru.systemadmin.dto.MasterAdminPermissionResponse;
import com.kopibru.systemadmin.dto.RolePermissionRequest;
import com.kopibru.systemadmin.dto.RolePermissionResponse;
import com.kopibru.systemadmin.exception.DuplicateRolePermissionException;
import com.kopibru.systemadmin.exception.GlobalExceptionHandler;
import com.kopibru.systemadmin.exception.ResourceNotFoundException;
import com.kopibru.systemadmin.service.RolePermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RolePermissionController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class RolePermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RolePermissionService rolePermissionService;

    @Test
    void assign_returnsCreated() throws Exception {
        when(rolePermissionService.assign(any(RolePermissionRequest.class)))
                .thenReturn(new RolePermissionResponse(2L, List.of(1L, 2L)));

        mockMvc.perform(post("/api/role-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RolePermissionRequest(2L, List.of(1L, 2L)))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roleId").value(2))
                .andExpect(jsonPath("$.permissionIds[0]").value(1))
                .andExpect(jsonPath("$.permissionIds[1]").value(2));
    }

    @Test
    void assign_returnsBadRequestWhenIdsMissing() throws Exception {
        mockMvc.perform(post("/api/role-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.roleId").exists())
                .andExpect(jsonPath("$.fieldErrors.permissionIds").exists());
    }

    @Test
    void assign_returnsNotFoundWhenRoleOrPermissionMissing() throws Exception {
        when(rolePermissionService.assign(any(RolePermissionRequest.class)))
                .thenThrow(new ResourceNotFoundException("Role with roleId '9' not found"));

        mockMvc.perform(post("/api/role-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RolePermissionRequest(9L, List.of(1L)))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Role with roleId '9' not found"));
    }

    @Test
    void assign_returnsConflictWhenPairExists() throws Exception {
        when(rolePermissionService.assign(any(RolePermissionRequest.class)))
                .thenThrow(new DuplicateRolePermissionException("Role 2 already has permission 1"));

        mockMvc.perform(post("/api/role-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RolePermissionRequest(2L, List.of(1L)))))
                .andExpect(status().isConflict());
    }

    @Test
    void assign_returnsBadRequestWhenPermissionIdsRepeat() throws Exception {
        when(rolePermissionService.assign(any(RolePermissionRequest.class)))
                .thenThrow(new IllegalArgumentException("permissionIds must not contain duplicates"));

        mockMvc.perform(post("/api/role-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RolePermissionRequest(2L, List.of(1L, 1L)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("permissionIds must not contain duplicates"));
    }

    @Test
    void assignAllToMasterAdmin_returnsAllPermissionIds() throws Exception {
        when(rolePermissionService.assignAllToMasterAdmin())
                .thenReturn(new MasterAdminPermissionResponse("MASTER_ADMIN", 1L, "SUPER_ADMIN", List.of(1L, 2L)));

        mockMvc.perform(post("/api/role-permissions/master-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libraryId").value("MASTER_ADMIN"))
                .andExpect(jsonPath("$.roleId").value(1))
                .andExpect(jsonPath("$.roleName").value("SUPER_ADMIN"))
                .andExpect(jsonPath("$.permissionIds[0]").value(1))
                .andExpect(jsonPath("$.permissionIds[1]").value(2));
    }

    @Test
    void assignAllToMasterAdmin_returnsNotFoundWhenUserMissing() throws Exception {
        when(rolePermissionService.assignAllToMasterAdmin())
                .thenThrow(new ResourceNotFoundException("User with libraryId 'MASTER_ADMIN' not found"));

        mockMvc.perform(post("/api/role-permissions/master-admin"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User with libraryId 'MASTER_ADMIN' not found"));
    }
}
