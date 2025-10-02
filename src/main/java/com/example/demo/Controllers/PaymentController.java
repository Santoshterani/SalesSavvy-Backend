package com.example.demo.Controllers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Entity.OrderItem;
import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepo;
import com.example.demo.Services.PaymentService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "http://localhost:5173",allowCredentials = "true")
@RequestMapping("/api/payment")
public class PaymentController {
	
	@Autowired
	private PaymentService paymentService;
	
	@Autowired
	private UserRepo userRepository;
	
	@PostMapping("/create")
	public ResponseEntity<String> createPaymentOrder(@RequestBody Map<String,Object> requestbody, HttpServletRequest request) {
		try {
			User user = (User) request.getAttribute("authenticatedUser");
			if (user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("user not authenticated");
			}
			
			//extract totalamt and cartitems from request body
			BigDecimal totalAmount = new BigDecimal(requestbody.get("totalAmount").toString());
			List<Map<String, Object>> cartItemsRaw = (List<Map<String,Object>>) requestbody.get("cartItems");
			
			//convert cartitemsRaw into List<OrderItem>
			List<OrderItem> cartItems = cartItemsRaw.stream().map(item -> {
				OrderItem orderItem = new OrderItem();
				orderItem.setProductId((Integer) item.get("productId"));
				orderItem.setQuantity((int) item.get("quantity"));
				BigDecimal pricePerUnit = new BigDecimal(item.get("price").toString());
				orderItem.setPricePerUnit(pricePerUnit);
				orderItem.setTotalPrice(pricePerUnit.multiply(BigDecimal.valueOf((Integer)item.get("quantity"))));
				return orderItem;
			}).collect(Collectors.toList());
			
			//call paymentservice to create a razorpayorder
			String razorpayOrderid = paymentService.createOrder(user.getUserId(), totalAmount, cartItems);
			return ResponseEntity.ok(razorpayOrderid);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating Razorpay order: " + e.getMessage());
			
		}
		
	}
	
	@PostMapping("/verify")
	public ResponseEntity<String> verifypayment(@RequestBody Map<String,Object> requestBody, HttpServletRequest request) {
		try {
			User user = (User) request.getAttribute("authenticatedUser");
			if(user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("user not authenticated");
			}
			int userId = user.getUserId();
			
			String razorpayOrderid = (String) requestBody.get("razorpayOrderId");
			String razorpayPaymentId = (String) requestBody.get("razorpayPaymentId");
			String razorpaySignature = (String) requestBody.get("razorpaySignature");
			
			boolean isverified = paymentService.verifyPayment(razorpayOrderid, razorpayPaymentId, razorpaySignature, userId);
			
			if(isverified) {
				return ResponseEntity.ok("payment verified successfully");
			} else {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("payment verification failed");
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error verifying payment: " + e.getMessage());
		}
	}
}
