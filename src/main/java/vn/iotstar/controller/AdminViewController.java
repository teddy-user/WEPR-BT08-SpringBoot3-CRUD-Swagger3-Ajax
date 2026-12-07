package vn.iotstar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.iotstar.exception.StorageException;
import vn.iotstar.service.IStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Controller
public class AdminViewController {

    private final IStorageService storageService;

    public AdminViewController(IStorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/admin/categories/ajax")
    public String categoriesAjaxPage() {
        return "admin/categories/ajax";
    }

    @GetMapping("/admin/products/ajax")
    public String productsAjaxPage() {
        return "admin/products/ajax";
    }

    @GetMapping("/admin/categories/images/{filename:.+}")
    @ResponseBody
    @Tag(name = "image-controller", description = "Phục vụ ảnh đã upload")
    @Operation(summary = "Tải ảnh icon của Category")
    public ResponseEntity<Resource> serveCategoryImage(@PathVariable String filename) {
        return serveImage(filename);
    }

    @GetMapping("/admin/products/images/{filename:.+}")
    @ResponseBody
    @Tag(name = "image-controller", description = "Phục vụ ảnh đã upload")
    @Operation(summary = "Tải ảnh của Product")
    public ResponseEntity<Resource> serveProductImage(@PathVariable String filename) {
        return serveImage(filename);
    }

    private ResponseEntity<Resource> serveImage(String filename) {
        try {
            Resource resource = storageService.loadAsResource(filename);
            Path path = storageService.load(filename);
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = filename.toLowerCase().endsWith(".svg")
                        ? "image/svg+xml"
                        : MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (StorageException | IOException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
