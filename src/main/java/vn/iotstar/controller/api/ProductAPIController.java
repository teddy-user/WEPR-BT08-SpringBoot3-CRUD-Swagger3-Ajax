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
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/product")
@Tag(name = "product-api-controller", description = "CRUD RESTful API quản lý Product")
public class ProductAPIController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public ProductAPIController(
            IProductService productService,
            ICategoryService categoryService,
            IStorageService storageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách Product (hỗ trợ lọc theo keyword và categoryId)")
    public ResponseEntity<Response> getAllProduct(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        List<Product> list = productService.search(keyword, categoryId);
        return ResponseEntity.ok(new Response(true, "Thành công", list));
    }

    @GetMapping(path = "/{id}")
    @Operation(summary = "Lấy chi tiết Product theo ID (GET)")
    public ResponseEntity<Response> getProductByPath(@PathVariable("id") Long id) {
        return findProductResponse(id);
    }

    @PostMapping(path = "/getProduct")
    @Operation(summary = "Lấy chi tiết Product theo ID (POST)")
    public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
        return findProductResponse(id);
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Thêm mới Product (hỗ trợ upload imageFile)")
    public ResponseEntity<Response> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {

        String validationError = validateProductFields(productName, unitPrice, discount, description, quantity);
        if (validationError != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, validationError, null));
        }

        String trimmedName = productName.trim();
        Optional<Product> existing = productService.findByProductNameIgnoreCase(trimmedName);
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", existing.get()));
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Không tìm thấy Category với ID: " + categoryId, null));
        }

        Product product = new Product();
        product.setProductName(trimmedName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description.trim());
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(optCategory.get());
        product.setCreateDate(new Date());

        if (imageFile != null && !imageFile.isEmpty()) {
            String storedName = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, storedName);
            product.setImages(storedName);
        }

        Product saved = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Thêm thành công", saved));
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật Product (giữ lại ảnh cũ nếu không chọn ảnh mới)")
    public ResponseEntity<Response> updateProduct(
            @RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {

        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product", null));
        }

        String validationError = validateProductFields(productName, unitPrice, discount, description, quantity);
        if (validationError != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, validationError, null));
        }

        String trimmedName = productName.trim();
        Optional<Product> duplicate = productService.findByProductNameIgnoreCase(trimmedName);
        if (duplicate.isPresent() && !duplicate.get().getProductId().equals(productId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Tên sản phẩm đã tồn tại trong hệ thống", duplicate.get()));
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Không tìm thấy Category với ID: " + categoryId, null));
        }

        Product product = optProduct.get();
        product.setProductName(trimmedName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description.trim());
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(optCategory.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String storedName = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, storedName);
            product.setImages(storedName);
        }

        Product saved = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Cập nhật thành công", saved));
    }

    @DeleteMapping(path = "/deleteProduct")
    @Operation(summary = "Xóa Product theo productId")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Không tìm thấy Product", null));
        }
        Product product = optProduct.get();
        productService.delete(product);
        return ResponseEntity.ok(new Response(true, "Xóa thành công", product));
    }

    private ResponseEntity<Response> findProductResponse(Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Thành công", product.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new Response(false, "Không tìm thấy Product", null));
    }

    private String validateProductFields(
            String productName, Double unitPrice, Double discount, String description, Integer quantity) {
        if (!StringUtils.hasText(productName)) {
            return "Tên sản phẩm không được để trống";
        }
        if (!StringUtils.hasText(description)) {
            return "Mô tả sản phẩm không được để trống";
        }
        if (unitPrice == null || !Double.isFinite(unitPrice) || unitPrice < 0) {
            return "Đơn giá (unitPrice) phải >= 0";
        }
        if (discount == null || !Double.isFinite(discount) || discount < 0 || discount > 100) {
            return "Giảm giá (discount) phải nằm trong khoảng 0 đến 100";
        }
        if (quantity == null || quantity < 0) {
            return "Số lượng (quantity) phải >= 0";
        }
        return null;
    }
}
