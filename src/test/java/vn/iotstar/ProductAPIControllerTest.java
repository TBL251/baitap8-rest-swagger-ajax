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
        "storage.location=target/test-uploads-product",
        "spring.datasource.url=jdbc:h2:mem:test_prod_db;DB_CLOSE_DELAY=-1"
})
class ProductAPIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void productCrudLifecycleAndAdminPagesWork() throws Exception {
        // Fetch seeded categories to get a valid categoryId
        MvcResult catRes = mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andReturn();
        long categoryId = objectMapper.readTree(catRes.getResponse().getContentAsString())
                .path("body").get(0).path("categoryId").asLong();

        // List seeded products
        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body", hasSize(greaterThanOrEqualTo(4))));

        // Create product with image upload
        MockMultipartFile imgFile = new MockMultipartFile(
                "imageFile", "prod.jpg", "image/jpeg", new byte[] {10, 20, 30, 40});
        MvcResult createRes = mockMvc.perform(multipart("/api/product/addProduct")
                        .file(imgFile)
                        .param("productName", "Tai nghe test AJAX")
                        .param("unitPrice", "1500000")
                        .param("discount", "10")
                        .param("description", "Tai nghe chống ồn")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "15")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.productName").value("Tai nghe test AJAX"))
                .andExpect(jsonPath("$.body.images", notNullValue()))
                .andReturn();

        JsonNode createdBody = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("body");
        long productId = createdBody.path("productId").asLong();
        String savedImage = createdBody.path("images").asText();

        // Duplicate product name rejected
        mockMvc.perform(multipart("/api/product/addProduct")
                        .param("productName", "Tai nghe test AJAX")
                        .param("unitPrice", "1500000")
                        .param("discount", "10")
                        .param("description", "Duplicate")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "5")
                        .param("status", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(false));

        // Get by ID
        mockMvc.perform(post("/api/product/getProduct").param("id", String.valueOf(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productId").value(productId));

        // Update without replacing image preserves original image
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/product/updateProduct")
                        .param("productId", String.valueOf(productId))
                        .param("productName", "Tai nghe test AJAX Pro")
                        .param("unitPrice", "1900000")
                        .param("discount", "5")
                        .param("description", "Bản nâng cấp")
                        .param("categoryId", String.valueOf(categoryId))
                        .param("quantity", "20")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName").value("Tai nghe test AJAX Pro"))
                .andExpect(jsonPath("$.body.images").value(savedImage));

        // Uploaded image is served
        mockMvc.perform(get("/images/" + savedImage)).andExpect(status().isOk());

        // Delete product
        mockMvc.perform(delete("/api/product/deleteProduct").param("productId", String.valueOf(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        // Swagger documents Product API
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/product")));

        // Thymeleaf AJAX views render
        mockMvc.perform(get("/admin/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products")).andExpect(status().isOk());
    }
}
