package vn.iotstar.controller.api;

import java.sql.Timestamp;
import java.util.List;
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
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/product")
@Tag(name = "Product API", description = "CRUD operations for Products")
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
    @Operation(summary = "Get all products (optional keyword or categoryId filter)")
    public ResponseEntity<Response> getAllProduct(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        List<Product> products;
        if (StringUtils.hasText(keyword)) {
            products = productService.findByProductNameContaining(keyword.trim());
        } else if (categoryId != null) {
            products = productService.findByCategoryId(categoryId);
        } else {
            products = productService.findAll();
        }
        return ResponseEntity.ok(new Response(true, "Thành công", products));
    }

    @PostMapping(path = "/getProduct")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
        Optional<Product> optProduct = productService.findById(id);
        if (optProduct.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Thành công", optProduct.get()));
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy sản phẩm", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Add a new product with optional image file")
    public ResponseEntity<Response> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {
        if (!StringUtils.hasText(productName)) {
            return new ResponseEntity<>(new Response(false, "Tên sản phẩm không được để trống", null),
                    HttpStatus.BAD_REQUEST);
        }
        if (unitPrice < 0 || quantity < 0 || discount < 0) {
            return new ResponseEntity<>(new Response(false, "Giá, số lượng và giảm giá không được âm", null),
                    HttpStatus.BAD_REQUEST);
        }
        String trimmedName = productName.trim();
        Optional<Product> existing = productService.findByProductName(trimmedName);
        if (existing.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", existing.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Category id=" + categoryId, null),
                    HttpStatus.BAD_REQUEST);
        }

        Product product = new Product();
        product.setProductName(trimmedName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description.trim());
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(optCategory.get());
        product.setCreateDate(new Timestamp(System.currentTimeMillis()));

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, filename);
            product.setImages(filename);
        }

        Product saved = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Thêm sản phẩm thành công", saved));
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update an existing product")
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
            return new ResponseEntity<>(new Response(false, "Không tìm thấy sản phẩm", null),
                    HttpStatus.BAD_REQUEST);
        }
        if (!StringUtils.hasText(productName) || unitPrice < 0 || quantity < 0 || discount < 0) {
            return new ResponseEntity<>(new Response(false, "Dữ liệu sản phẩm không hợp lệ", null),
                    HttpStatus.BAD_REQUEST);
        }
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy Category id=" + categoryId, null),
                    HttpStatus.BAD_REQUEST);
        }

        Product product = optProduct.get();
        product.setProductName(productName.trim());
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description.trim());
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(optCategory.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, filename);
            product.setImages(filename);
        }

        Product updated = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Cập nhật sản phẩm thành công", updated));
    }

    @DeleteMapping(path = "/deleteProduct")
    @Operation(summary = "Delete a product by ID")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "Không tìm thấy sản phẩm", null),
                    HttpStatus.BAD_REQUEST);
        }
        Product target = optProduct.get();
        productService.delete(target);
        return ResponseEntity.ok(new Response(true, "Xóa sản phẩm thành công", target));
    }
}
