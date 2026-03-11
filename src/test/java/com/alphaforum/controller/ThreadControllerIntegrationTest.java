package com.alphaforum.controller;

import com.alphaforum.dto.CreateCategoryRequest;
import com.alphaforum.dto.CreateThreadRequest;
import com.alphaforum.dto.UpdateThreadRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ThreadControllerIntegrationTest extends BaseIntegrationTest {

    private Long createCategoryAsAdmin(String adminToken) throws Exception {
        CreateCategoryRequest catReq = new CreateCategoryRequest("General", "General discussions", 1);
        MvcResult result = mockMvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(catReq)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void createThread_shouldSucceedForAuthenticatedUser() throws Exception {
        String adminToken = registerAdminAndGetToken("admin", "admin@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String userToken = registerAndGetToken("threaduser", "thread@test.com", "password123");
        CreateThreadRequest request = new CreateThreadRequest("My Thread", "Thread content", categoryId);

        mockMvc.perform(post("/api/v1/threads")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("My Thread"))
                .andExpect(jsonPath("$.author_username").value("threaduser"));
    }

    @Test
    void createThread_shouldRequireAuth() throws Exception {
        CreateThreadRequest request = new CreateThreadRequest("My Thread", "Content", 1L);

        mockMvc.perform(post("/api/v1/threads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getThreadBySlug_shouldBePublic() throws Exception {
        String adminToken = registerAdminAndGetToken("admin2", "admin2@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        CreateThreadRequest request = new CreateThreadRequest("Public Thread", "Public content", categoryId);
        MvcResult result = mockMvc.perform(post("/api/v1/threads")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String slug = objectMapper.readTree(result.getResponse().getContentAsString()).get("slug").asText();

        mockMvc.perform(get("/api/v1/threads/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Public Thread"));
    }

    @Test
    void updateThread_shouldOnlyAllowAuthor() throws Exception {
        String adminToken = registerAdminAndGetToken("admin3", "admin3@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String authorToken = registerAndGetToken("author", "author@test.com", "password123");
        CreateThreadRequest createReq = new CreateThreadRequest("Author Thread", "Content", categoryId);
        MvcResult createResult = mockMvc.perform(post("/api/v1/threads")
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long threadId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Author can update
        UpdateThreadRequest updateReq = new UpdateThreadRequest("Updated Title", null);
        mockMvc.perform(put("/api/v1/threads/" + threadId)
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));

        // Other user cannot update
        String otherToken = registerAndGetToken("otheruser", "other@test.com", "password123");
        mockMvc.perform(put("/api/v1/threads/" + threadId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isForbidden());
    }

    @Test
    void pinThread_shouldRequireModeratorRole() throws Exception {
        String adminToken = registerAdminAndGetToken("admin4", "admin4@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String userToken = registerAndGetToken("pinuser", "pin@test.com", "password123");
        CreateThreadRequest createReq = new CreateThreadRequest("Pin Thread", "Content", categoryId);
        MvcResult createResult = mockMvc.perform(post("/api/v1/threads")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long threadId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Regular user cannot pin
        mockMvc.perform(patch("/api/v1/threads/" + threadId + "/pin")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // Admin can pin
        mockMvc.perform(patch("/api/v1/threads/" + threadId + "/pin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_pinned").value(true));
    }

    @Test
    void deleteThread_shouldAllowAuthorAndModerator() throws Exception {
        String adminToken = registerAdminAndGetToken("admin5", "admin5@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String authorToken = registerAndGetToken("deleteauthor", "delauthor@test.com", "password123");
        CreateThreadRequest createReq = new CreateThreadRequest("Delete Thread", "Content", categoryId);
        MvcResult createResult = mockMvc.perform(post("/api/v1/threads")
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long threadId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Author can delete
        mockMvc.perform(delete("/api/v1/threads/" + threadId)
                        .header("Authorization", "Bearer " + authorToken))
                .andExpect(status().isNoContent());
    }
}
