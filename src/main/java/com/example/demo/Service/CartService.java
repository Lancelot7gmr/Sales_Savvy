package com.example.demo.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.ProductImage;
import com.example.demo.Entity.Users;
import com.example.demo.Repository.CartRepository;
import com.example.demo.Repository.ProductImageRepository;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.Repository.UserRepository;

@Service
public class CartService {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private CartRepository cartRepository;
	
	@Autowired
	private ProductImageRepository productImageRepository;
	
	public void addToCart(Integer user_id, int productId, int quantity) {
		
		Users user = userRepository.findById(user_id).orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + user_id));
		
		Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
		
		Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(user_id, productId);
		
		if(existingItem.isPresent()) {
			CartItem cartItem = existingItem.get();
			cartItem.setQuantity(cartItem.getQuantity() + quantity);
			cartRepository.save(cartItem);
		} else {
			CartItem newItem = new CartItem(user, product, quantity);
			cartRepository.save(newItem);
		}
	}
	
	public Map<String, Object> getCartItems(int userId) {
		List<CartItem> cartItems = cartRepository.findCartItemsWithProductDetails(userId);
		Map<String, Object> response = new HashMap<>();
		
		Users user = userRepository.findById(userId).orElseThrow(()-> new IllegalArgumentException("User not found"));
		
		response.put("username", user.getUsername());
		response.put("role", user.getRole().toString());
		
		List<Map<String, Object>> products = new ArrayList<>();
		int overallTotalPrice = 0;
		
		for(CartItem cartItem: cartItems) {
			Map<String, Object> productDetails = new HashMap<>();
			Product product = cartItem.getProductId();
			List<ProductImage> productImages = productImageRepository.findByProduct_ProductId(product.getProductId());
			String imageUrl = (productImages != null && !productImages.isEmpty()) ? productImages.get(0).getImage_url() : "default-image-url";
			
			productDetails.put("product_id", product.getProductId());
			productDetails.put("image_url", imageUrl);
			productDetails.put("name", product.getName());
			productDetails.put("description", product.getDescription());
			productDetails.put("price_per_unit", product.getPrice());
			productDetails.put("quantity", cartItem.getQuantity());
			productDetails.put("total_price", cartItem.getQuantity() * product.getPrice().doubleValue());
			
			products.add(productDetails);
			overallTotalPrice += cartItem.getQuantity() * product.getPrice().doubleValue();
		}
		
		Map<String, Object> cart = new HashMap<>();
		cart.put("products", products);
		cart.put("overall_total_price", overallTotalPrice);
		
		response.put("cart", cart);
		return response;
	}

	public void updateCartItemQuantity(Integer user_id, int productId, int quantity) {
		Users user = userRepository.findById(user_id).orElseThrow(() -> new IllegalArgumentException("User not found"));		
		Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
		
		Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(user_id, productId);
		
		if(existingItem.isPresent()) {
			CartItem cartItem = existingItem.get();
			if(quantity == 0) {
				deleteCartItem(user_id, productId);
			} else {
				cartItem.setQuantity(quantity);
				cartRepository.save(cartItem);
			}
		}
	}
	
	public void deleteCartItem(Integer user_id, int productId) {
		Users user = userRepository.findById(user_id).orElseThrow(() -> new IllegalArgumentException("User not found"));		
		Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
		
		cartRepository.deleteCartItem(user_id, productId);
	}

}
