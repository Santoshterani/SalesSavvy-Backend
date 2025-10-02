package com.example.demo.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.ProductImage;
import com.example.demo.Entity.User;
import com.example.demo.Repository.CartRepo;
import com.example.demo.Repository.ProductImagerepository;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.Repository.UserRepo;

@Service
public class CartService {
@Autowired
CartRepo cartRepository;

@Autowired
UserRepo userRepository;

@Autowired
ProductRepository productRepository;

@Autowired
ProductImagerepository productImagerepository;

public void addToCart(int userId, int productId, int quantity) {
User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User id not found "));
Product product=productRepository.
findById(productId).orElseThrow(() -> new RuntimeException("Product Not Found "));
Optional<CartItem> existingItem=cartRepository.
findByUserAndProduct (userId, productId);
if(existingItem.isPresent()) {
CartItem cartitem=existingItem.get();
cartitem.setQuantity (cartitem.getQuantity()+quantity);
cartRepository.save(cartitem);
}
else {
CartItem newItem = new CartItem(user, product, quantity);
cartRepository.save(newItem);
}
}



public int getCartItemsCount(Integer userId) {
	return cartRepository.getCountTotalItems(userId);
}



public Map<String, Object> getCartItems(Integer userId) {
	List<CartItem> cartItems = cartRepository.findCartItemsWithProductDetails(userId);
	Map<String,Object> response = new HashMap<>();
	User user = userRepository.findById(userId).orElseThrow(()-> new RuntimeException());
	response.put("username",user.getUsername());
	response.put("Role", user.getRole());
	
	List<Map<String,Object>> products = new ArrayList<>();
	int overAllPrice = 0;
	for(CartItem cartItem : cartItems) {
		Map<String,Object> productDetails = new HashMap<>();
		Product product = cartItem.getProduct();
		List<ProductImage> productImages = productImagerepository.findByProduct_ProductId(product.getProductId());
		String imageURL = productImages.get(0).getImageUrl();
		productDetails.put("productId",product.getProductId());
		productDetails.put("ImageURL", imageURL);
		productDetails.put("productname",product.getName());
		productDetails.put("description",product.getDescription());
		productDetails.put("price",product.getPrice());
		productDetails.put("quantity",cartItem.getQuantity());
		productDetails.put("totalprice",cartItem.getQuantity()*product.getPrice().doubleValue());
		
		products.add(productDetails);
		overAllPrice +=  cartItem.getQuantity()*product.getPrice().doubleValue();
	}
	Map<String,Object> cart = new HashMap<>();
	cart.put("products", products);
	cart.put("overAllPrice", overAllPrice);
	
	response.put("cart", cart);
	return response;
	}

	
	public void updateCartItemQuantity(int userId, int productId, int quantity) {
		Optional<CartItem> existingItem=cartRepository.findByUserAndProduct (userId, productId);
			if(existingItem.isPresent()) {
				if(quantity == 0) {
				deleteItem(userId, productId);
				}
				else {
				CartItem cartItem=existingItem.get();
				cartItem.setQuantity(quantity);
				cartRepository.save(cartItem);
				}
			}
	}
	
	public void deleteItem(int userId, int productId) {
		cartRepository.deleteCartItem(userId, productId);
		}

}