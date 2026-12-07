package vn.iotstar.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/category")
@Tag(name = "category-api-controller", description = "CRUD RESTful API quản lý Category")
public class CategoryAPIController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryAPIController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách Category (hỗ trợ tìm kiếm theo keyword)")
    public ResponseEntity<Response> getAllCategory(
            @RequestParam(value = "keyword", required = false) String keyword) {
        List<Category> list = StringUtils.hasText(keyword)
                ? categoryService.findByCategoryNameContainingIgnoreCase(keyword.trim())
                : categoryService.findAll();
        return ResponseEntity.ok(new Response(true, "Thành công", list));
    }

    @GetMapping(path = "/{id}")
    @Operation(summary = "Lấy chi tiết Category theo ID (GET)")
    public ResponseEntity<Response> getCategoryByPath(@PathVariable("id") Long id) {
        return findCategoryResponse(id);
    }

    @PostMapping(path = "/getCategory")
    @Operation(summary = "Lấy chi tiết Category theo ID (POST, theo tài liệu hướng dẫn)")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        return findCategoryResponse(id);
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thêm mới Category (hỗ trợ upload ảnh icon)")
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        if (!StringUtils.hasText(categoryName)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Tên Category không được để trống", null));
        }
        String trimmedName = categoryName.trim();
        Optional<Category> optCategory = categoryService.findByCategoryNameIgnoreCase(trimmedName);
        if (optCategory.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category đã tồn tại trong hệ thống", optCategory.get()));
        }

        Category category = new Category();
        category.setCategoryName(trimmedName);
        if (icon != null && !icon.isEmpty()) {
            String storedName = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, storedName);
            category.setIcon(storedName);
        }

        Category saved = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Thêm thành công", saved));
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật Category (giữ lại icon cũ nếu không chọn ảnh mới)")
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        if (!StringUtils.hasText(categoryName)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Tên Category không được để trống", null));
        }
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category", null));
        }

        String trimmedName = categoryName.trim();
        Optional<Category> duplicate = categoryService.findByCategoryNameIgnoreCase(trimmedName);
        if (duplicate.isPresent() && !duplicate.get().getCategoryId().equals(categoryId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Tên Category đã tồn tại trong hệ thống", duplicate.get()));
        }

        Category category = optCategory.get();
        if (icon != null && !icon.isEmpty()) {
            String storedName = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, storedName);
            category.setIcon(storedName);
        }
        category.setCategoryName(trimmedName);
        Category saved = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Cập nhật thành công", saved));
    }

    @DeleteMapping(path = "/deleteCategory")
    @Operation(summary = "Xóa Category theo categoryId")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Category", null));
        }
        Category category = optCategory.get();
        categoryService.delete(category);
        return ResponseEntity.ok(new Response(true, "Xóa thành công", category));
    }

    private ResponseEntity<Response> findCategoryResponse(Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Thành công", category.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new Response(false, "Không tìm thấy Category", null));
    }
}
