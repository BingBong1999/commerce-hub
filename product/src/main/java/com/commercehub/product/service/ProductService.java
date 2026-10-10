package com.commercehub.product.service;

import com.commercehub.product.domain.Product;
import com.commercehub.product.domain.ProductCategory;
import com.commercehub.product.domain.ProductOption;
import com.commercehub.product.dto.request.ProductCategoryCreateRequest;
import com.commercehub.product.dto.request.ProductCreateRequest;
import com.commercehub.product.dto.request.ProductOptionCreateRequest;
import com.commercehub.product.dto.response.ProductCategoryResponse;
import com.commercehub.product.dto.response.ProductOptionResponse;
import com.commercehub.product.dto.response.ProductResponse;
import com.commercehub.product.repository.ProductCategoryRepository;
import com.commercehub.product.repository.ProductOptionRepository;
import com.commercehub.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductCategoryRepository productCategoryRepository;
    private final ProductRepository productRepository;
    private final ProductOptionRepository productOptionRepository;

    public ProductCategoryResponse createCategory(ProductCategoryCreateRequest request) {
        ProductCategory category = ProductCategory.builder()
                .parentId(request.getParentId())
                .name(request.getName())
                .sortOrder(request.getSortOrder())
                .build();

        return ProductCategoryResponse.from(productCategoryRepository.save(category));
    }

    public ProductCategoryResponse getCategory(Long categoryId) {
        ProductCategory category = productCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다."));

        return ProductCategoryResponse.from(category);
    }

    public ProductResponse createProduct(ProductCreateRequest request) {
        Product product = Product.builder()
                .categoryId(request.getCategoryId())
                .name(request.getName())
                .description(request.getDescription())
                .basePrice(request.getBasePrice())
                .build();

        return ProductResponse.from(productRepository.save(product));
    }

    public ProductResponse getProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다."));

        return ProductResponse.from(product);
    }

    public ProductOptionResponse createProductOption(
            Long productId,
            ProductOptionCreateRequest request
    ) {
        ProductOption option = ProductOption.builder()
                .productId(productId)
                .optionName(request.getOptionName())
                .optionValue(request.getOptionValue())
                .extraPrice(request.getExtraPrice())
                .build();

        return ProductOptionResponse.from(productOptionRepository.save(option));
    }

    public List<ProductOptionResponse> getProductOptions(Long productId) {
        return productOptionRepository.findByProductId(productId)
                .stream()
                .map(ProductOptionResponse::from)
                .toList();
    }

    public List<ProductResponse> getRankingProducts() {
        return productRepository.getRankingProducts()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }
}