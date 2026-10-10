package com.commercehub.product.controller;

import com.commercehub.product.dto.request.ProductCategoryCreateRequest;
import com.commercehub.product.dto.request.ProductCreateRequest;
import com.commercehub.product.dto.request.ProductOptionCreateRequest;
import com.commercehub.product.dto.response.ProductCategoryResponse;
import com.commercehub.product.dto.response.ProductOptionResponse;
import com.commercehub.product.dto.response.ProductResponse;
import com.commercehub.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/categories")
    public ProductCategoryResponse createCategory(
            @RequestBody ProductCategoryCreateRequest request
    ) {
        return productService.createCategory(request);
    }

    @GetMapping("/categories/{categoryId}")
    public ProductCategoryResponse getCategory(
            @PathVariable Long categoryId
    ) {
        return productService.getCategory(categoryId);
    }

    @PostMapping("/products")
    public ProductResponse createProduct(
            @RequestBody ProductCreateRequest request
    ) {
        return productService.createProduct(request);
    }

    @GetMapping("/products/{productId}")
    public ProductResponse getProduct(
            @PathVariable Long productId
    ) {
        return productService.getProduct(productId);
    }

    @PostMapping("/products/{productId}/options")
    public ProductOptionResponse createProductOption(
            @PathVariable Long productId,
            @RequestBody ProductOptionCreateRequest request
    ) {
        return productService.createProductOption(productId, request);
    }

    @GetMapping("/products/{productId}/options")
    public List<ProductOptionResponse> getProductOptions(
            @PathVariable Long productId
    ) {
        return productService.getProductOptions(productId);
    }

    @GetMapping("/products/ranking")
    public List<ProductResponse> getRankingProducts() {
        return productService.getRankingProducts();
    }
}