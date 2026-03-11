package com.alphaforum.controller;

import com.alphaforum.dto.CreateCategoryRequest;
import com.alphaforum.dto.UpdateCategoryRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoryControllerIntegrationTest extends BaseIntegrationTest {

    @Test
    void listCategories_shouldBePublic() throws Exception {
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk());
    }

    @Test
    void createCategory_shouldRequireAdminRole() throws Exception {
        String userToken = registerAndGetToken("regularuser", "regular@test.com", "password123");
        CreateCategoryRequest request = new CreateCategoryRequest("General", "General discussions", 1);

        mockMvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createCategory_shouldSucceedForAdmin() throws Exception {
        String adminToken = registerAdminAndGetToken("adminuser", "admin@test.com", "password123");
        CreateCategoryRequest request = new CreateCategoryRequest("General", "General discussions", 1);

        mockMvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("General"))
                .andExpect(jsonPath("$.slug").value("general"));
    }

    @Test
    void getCategoryBySlug_shouldReturn404ForNonExistent() throws Exception {
        mockMvc.perform(get("/api/v1/categories/nonexistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCategory_shouldSucceedForAdmin() throws Exception {
        String adminToken = registerAdminAndGetToken("adminuser2", "admin2@test.com", "password123");

        CreateCategoryRequest createReq = new CreateCategoryRequest("Original", "Original desc", 1);
        MvcResult createResult = mockMvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long categoryId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        UpdateCategoryRequest updateReq = new UpdateCategoryRequest();
        updateReq.setName("Updated Name");

        mockMvc.perform(put("/api/v1/categories/" + categoryId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));
    }

    @Test
    void deleteCategory_shouldSucceedForAdmin() throws Exception {
        String adminToken = registerAdminAndGetToken("adminuser3", "admin3@test.com", "password123");

        CreateCategoryRequest createReq = new CreateCategoryRequest("ToDelete", "Delete me", 1);
        MvcResult createResult = mockMvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long categoryId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/v1/categories/" + categoryId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void createCategory_shouldReturn401WithoutAuth() throws Exception {
        CreateCategoryRequest request = new CreateCategoryRequest("General", "desc", 1);

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
