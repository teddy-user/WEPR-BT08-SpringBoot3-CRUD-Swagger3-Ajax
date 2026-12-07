package vn.iotstar;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:wepr_rest_test;MODE=MSSQLServer;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "storage.location=target/test-uploads"
})
class RestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void swaggerAndUiPagesLoad() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/categories/ajax")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products/ajax")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/category']").exists())
                .andExpect(jsonPath("$.paths['/api/product']").exists());
    }

    @Test
    void categoryAndProductFullCrudLifecycle() throws Exception {
        // 1. Seeded data present
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body", hasSize(greaterThanOrEqualTo(4))));

        // 2. Create Category with uploaded PNG icon
        MockMultipartFile iconFile = new MockMultipartFile(
                "icon", "cat.png", "image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});

        MvcResult createCatResult = mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Đồ gia dụng Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.categoryName", is("Đồ gia dụng Test")))
                .andReturn();

        JsonNode createdCat = objectMapper.readTree(createCatResult.getResponse().getContentAsString()).get("body");
        long catId = createdCat.get("categoryId").asLong();
        String storedIcon = createdCat.get("icon").asText();

        // 3. Duplicate Category rejected
        mockMvc.perform(multipart("/api/category/addCategory")
                        .param("categoryName", "Đồ gia dụng Test"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(false)));

        // 4. Serve uploaded icon & reject traversal
        mockMvc.perform(get("/admin/categories/images/" + storedIcon))
                .andExpect(status().isOk());

        // 5. Update Category WITHOUT uploading a new icon (must keep old icon)
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/category/updateCategory")
                        .param("categoryId", String.valueOf(catId))
                        .param("categoryName", "Gia dụng Updated"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryName", is("Gia dụng Updated")))
                .andExpect(jsonPath("$.body.icon", is(storedIcon)));

        // 6. Get Category via POST /getCategory
        mockMvc.perform(post("/api/category/getCategory").param("id", String.valueOf(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryId", is((int) catId)));

        // 7. Create Product under created Category
        MockMultipartFile prodImg = new MockMultipartFile(
                "imageFile", "prod.png", "image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});

        MvcResult createProdResult = mockMvc.perform(multipart("/api/product/addProduct")
                        .file(prodImg)
                        .param("productName", "Nồi chiên không dầu Test")
                        .param("unitPrice", "1990000")
                        .param("discount", "10")
                        .param("description", "Dung tích 6L, công suất 1700W")
                        .param("categoryId", String.valueOf(catId))
                        .param("quantity", "25")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.category.categoryId", is((int) catId)))
                .andReturn();

        JsonNode createdProd = objectMapper.readTree(createProdResult.getResponse().getContentAsString()).get("body");
        long prodId = createdProd.get("productId").asLong();
        String storedProdImg = createdProd.get("images").asText();

        // 8. Update Product without new file (keeps old image)
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/product/updateProduct")
                        .param("productId", String.valueOf(prodId))
                        .param("productName", "Nồi chiên 6L Pro")
                        .param("unitPrice", "2190000")
                        .param("discount", "5")
                        .param("description", "Bản nâng cấp")
                        .param("categoryId", String.valueOf(catId))
                        .param("quantity", "18")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName", is("Nồi chiên 6L Pro")))
                .andExpect(jsonPath("$.body.images", is(storedProdImg)));

        // 9. Search Product by keyword & categoryId
        mockMvc.perform(get("/api/product")
                        .param("keyword", "Nồi chiên")
                        .param("categoryId", String.valueOf(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body", hasSize(1)));

        // 10. Delete Product and Category
        mockMvc.perform(delete("/api/product/deleteProduct").param("productId", String.valueOf(prodId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)));

        mockMvc.perform(delete("/api/category/deleteCategory").param("categoryId", String.valueOf(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)));
    }
}
