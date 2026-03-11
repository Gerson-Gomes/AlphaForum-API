package com.alphaforum.controller;

import com.alphaforum.dto.CreateCategoryRequest;
import com.alphaforum.dto.CreatePostRequest;
import com.alphaforum.dto.CreateThreadRequest;
import com.alphaforum.dto.UpdatePostRequest;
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

class PostControllerIntegrationTest extends BaseIntegrationTest {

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

    private Long createThreadAsUser(String token, Long categoryId) throws Exception {
        CreateThreadRequest req = new CreateThreadRequest("Test Thread", "Thread content", categoryId);
        MvcResult result = mockMvc.perform(post("/api/v1/threads")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void createPost_shouldSucceedForAuthenticatedUser() throws Exception {
        String adminToken = registerAdminAndGetToken("admin", "admin@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String userToken = registerAndGetToken("postuser", "post@test.com", "password123");
        Long threadId = createThreadAsUser(userToken, categoryId);

        CreatePostRequest request = new CreatePostRequest("My first post", threadId, null);

        mockMvc.perform(post("/api/v1/posts")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content").value("My first post"))
                .andExpect(jsonPath("$.author_username").value("postuser"))
                .andExpect(jsonPath("$.thread_id").value(threadId));
    }

    @Test
    void createPost_shouldFailOnLockedThread() throws Exception {
        String adminToken = registerAdminAndGetToken("admin2", "admin2@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);
        Long threadId = createThreadAsUser(adminToken, categoryId);

        // Lock the thread
        mockMvc.perform(patch("/api/v1/threads/" + threadId + "/lock")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // Try to post in locked thread
        String userToken = registerAndGetToken("lockuser", "lock@test.com", "password123");
        CreatePostRequest request = new CreatePostRequest("Post in locked thread", threadId, null);

        mockMvc.perform(post("/api/v1/posts")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getPostsByThread_shouldBePublic() throws Exception {
        String adminToken = registerAdminAndGetToken("admin3", "admin3@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);
        Long threadId = createThreadAsUser(adminToken, categoryId);

        CreatePostRequest postReq = new CreatePostRequest("A public post", threadId, null);
        mockMvc.perform(post("/api/v1/posts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/posts/thread/" + threadId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].content").value("A public post"));
    }

    @Test
    void updatePost_shouldOnlyAllowAuthor() throws Exception {
        String adminToken = registerAdminAndGetToken("admin4", "admin4@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String authorToken = registerAndGetToken("postauthor", "postauthor@test.com", "password123");
        Long threadId = createThreadAsUser(authorToken, categoryId);

        CreatePostRequest createReq = new CreatePostRequest("Original post", threadId, null);
        MvcResult createResult = mockMvc.perform(post("/api/v1/posts")
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long postId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Author can update
        UpdatePostRequest updateReq = new UpdatePostRequest("Updated post content");
        mockMvc.perform(put("/api/v1/posts/" + postId)
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk());

        // Other user cannot update
        String otherToken = registerAndGetToken("otheruser", "other@test.com", "password123");
        mockMvc.perform(put("/api/v1/posts/" + postId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isForbidden());
    }

    @Test
    void deletePost_shouldAllowAuthorAndAdmin() throws Exception {
        String adminToken = registerAdminAndGetToken("admin5", "admin5@test.com", "password123");
        Long categoryId = createCategoryAsAdmin(adminToken);

        String authorToken = registerAndGetToken("delpostauthor", "delpost@test.com", "password123");
        Long threadId = createThreadAsUser(authorToken, categoryId);

        CreatePostRequest createReq = new CreatePostRequest("Delete me", threadId, null);
        MvcResult createResult = mockMvc.perform(post("/api/v1/posts")
                        .header("Authorization", "Bearer " + authorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long postId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Author can delete
        mockMvc.perform(delete("/api/v1/posts/" + postId)
                        .header("Authorization", "Bearer " + authorToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void createPost_shouldRequireAuth() throws Exception {
        CreatePostRequest request = new CreatePostRequest("Content", 1L, null);

        mockMvc.perform(post("/api/v1/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
