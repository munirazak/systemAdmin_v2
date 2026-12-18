package com.kopibru.systemadmin.security;

import com.kopibru.systemadmin.controller.RolePermissionController;
import com.kopibru.systemadmin.dto.RolePermissionResponse;
import com.kopibru.systemadmin.exception.GlobalExceptionHandler;
import com.kopibru.systemadmin.service.RolePermissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RolePermissionController.class)
@Import({GlobalExceptionHandler.class, InternalApiKeyFilter.class})
@TestPropertySource(properties = "app.internal-api-key=test-internal-key")
class InternalApiKeyFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RolePermissionService rolePermissionService;

    @Test
    void assign_rejectsMissingApiKey() throws Exception {
        mockMvc.perform(post("/api/role-permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleId\":2,\"permissionIds\":[1,2]}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("IndexShelf")));
    }

    @Test
    void assign_rejectsWrongApiKey() throws Exception {
        mockMvc.perform(post("/api/role-permissions")
                        .header(InternalApiKeyFilter.HEADER_NAME, "wrong-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleId\":2,\"permissionIds\":[1,2]}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void assign_allowsValidApiKey() throws Exception {
        when(rolePermissionService.assign(any())).thenReturn(new RolePermissionResponse(2L, List.of(1L, 2L)));

        mockMvc.perform(post("/api/role-permissions")
                        .header(InternalApiKeyFilter.HEADER_NAME, "test-internal-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleId\":2,\"permissionIds\":[1,2]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roleId").value(2));
    }

    @Test
    void assignAllToMasterAdmin_rejectsMissingApiKey() throws Exception {
        mockMvc.perform(post("/api/role-permissions/master-admin"))
                .andExpect(status().isUnauthorized());
    }
}
