package vn.iotstar;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "storage.location=target/test-uploads-category",
        "spring.datasource.url=jdbc:h2:mem:test_cat_db;DB_CLOSE_DELAY=-1"
})
class CategoryAPIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void categoryCrudLifecycleAndSwaggerEndpointsWork() throws Exception {
        // List seeded categories
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body", hasSize(greaterThanOrEqualTo(4))));

        // Create category with icon file
        MockMultipartFile iconFile = new MockMultipartFile(
                "icon", "sample.png", "image/png", new byte[] {1, 2, 3, 4});
        MvcResult createRes = mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Phụ kiện test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.categoryName").value("Phụ kiện test"))
                .andExpect(jsonPath("$.body.icon", notNullValue()))
                .andReturn();

        JsonNode createdBody = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("body");
        long categoryId = createdBody.get("categoryId").asLong();
        String savedIcon = createdBody.get("icon").asText();

        // Duplicate name rejected
        mockMvc.perform(multipart("/api/category/addCategory")
                        .param("categoryName", "Phụ kiện test"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(false));

        // Get by ID
        mockMvc.perform(post("/api/category/getCategory").param("id", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryId").value(categoryId));

        // Update without replacing icon keeps original icon
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/category/updateCategory")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("categoryName", "Phụ kiện updated"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryName").value("Phụ kiện updated"))
                .andExpect(jsonPath("$.body.icon").value(savedIcon));

        // Uploaded image is served
        mockMvc.perform(get("/images/" + savedIcon))
                .andExpect(status().isOk());

        // Delete
        mockMvc.perform(delete("/api/category/deleteCategory").param("categoryId", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        // Swagger 3 OpenAPI JSON & UI
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/category")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
