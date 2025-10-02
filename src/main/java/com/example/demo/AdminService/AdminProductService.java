package com.example.demo.AdminService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.Category;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.ProductImage;
import com.example.demo.Repository.CategoryRepository;
import com.example.demo.Repository.ProductImagerepository;
import com.example.demo.Repository.ProductRepository;

@Service
public class AdminProductService {

	ProductRepository productRepository;
	ProductImagerepository productImagerepository;
	CategoryRepository categoryRepository;
	
	
	public AdminProductService(ProductRepository productRepository, ProductImagerepository productImagerepository,
			CategoryRepository categoryRepository) {
		this.productRepository = productRepository;
		this.productImagerepository = productImagerepository;
		this.categoryRepository = categoryRepository;
	}

	 public Product addProductWithImage(String name, String description, Double price, Integer stock, Integer categoryId, String imageUrl) {
	        // Validate the category
	        Optional<Category> category = categoryRepository.findById(categoryId);
	        if (category.isEmpty()) {
	            throw new IllegalArgumentException("Invalid category ID");
	        }

	        // Create and save the product
	        Product product = new Product();
	        product.setName(name);
	        product.setDescription(description);
	        product.setPrice(BigDecimal.valueOf(price));
	        product.setStock(stock);
	        product.setCategory(category.get());
	        product.setCreatedAt(LocalDateTime.now());
	        product.setUpdatedAt(LocalDateTime.now());

	        Product savedProduct = productRepository.save(product);

	        // Create and save the product image
	        if (imageUrl != null && !imageUrl.isEmpty()) {
	            ProductImage productImage = new ProductImage();
	            productImage.setProduct(savedProduct);
	            productImage.setImageUrl(imageUrl);
	            productImagerepository.save(productImage);
	        } else {
	            throw new IllegalArgumentException("Product image URL cannot be empty");
	        }

	        return savedProduct;
	    }
	    
	    public void deleteProduct(Integer productId) {
	        // Check if the product exists
	        if (!productRepository.existsById(productId)) {
	            throw new IllegalArgumentException("Product not found");
	        }

	        // Delete associated product images
	        productImagerepository.deleteByProductId(productId);

	        // Delete the product
	        productRepository.deleteById(productId);
	    }
	}