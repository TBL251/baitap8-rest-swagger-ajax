package vn.iotstar.controller.api;

import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/category")
@Tag(name = "Category API", description = "CRUD operations for Categories")
public class CategoryAPIController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryAPIController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    @Operation(summary = "Get all categories (optional keyword filter)")
    public ResponseEntity<Response> getAllCategory(
            @RequestParam(value = "keyword", required = false) String keyword) {
        if (StringUtils.hasText(keyword)) {
            return ResponseEntity.ok(new Response(true, "Thành công",
                    categoryService.findByCategoryNameContaining(keyword.trim())));
        }
        return ResponseEntity.ok(new Response(true, "Thành công", categoryService.findAll()));
    }

    @PostMapping(path = "/getCategory")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Thành công", category.get()));
        }
        return new ResponseEntity<>(new Response(false, "Thất bại", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Add a new category with optional icon file")
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        if (!StringUtils.hasText(categoryName)) {
            return new ResponseEntity<>(new Response(false, "Tên Category không được để trống", null),
                    HttpStatus.BAD_REQUEST);
        }
        String trimmedName = categoryName.trim();
        Optional<Category> optCategory = categoryService.findByCategoryName(trimmedName);
        if (optCategory.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Category đã tồn tại trong hệ thống", optCategory.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Category category = new Category();
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            category.setIcon(filename);
        }
        category.setCategoryName(trimmedName);
        Category saved = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Thêm Thành công", saved));
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update an existing category")
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Category", null),
                    HttpStatus.BAD_REQUEST);
        }
        if (!StringUtils.hasText(categoryName)) {
            return new ResponseEntity<>(new Response(false, "Tên Category không được để trống", null),
                    HttpStatus.BAD_REQUEST);
        }

        Category existing = optCategory.get();
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            existing.setIcon(filename);
        }
        existing.setCategoryName(categoryName.trim());
        Category updated = categoryService.save(existing);
        return ResponseEntity.ok(new Response(true, "Cập nhật Thành công", updated));
    }

    @DeleteMapping(path = "/deleteCategory")
    @Operation(summary = "Delete a category by ID")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Category", null),
                    HttpStatus.BAD_REQUEST);
        }
        Category target = optCategory.get();
        categoryService.delete(target);
        return ResponseEntity.ok(new Response(true, "Xóa Thành công", target));
    }
}
