package com.example.demo.Services;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderItem;
import com.example.demo.Entity.OrderStatus;
import com.example.demo.Repository.CartRepo;
import com.example.demo.Repository.OrderItemRepository;
import com.example.demo.Repository.OrderRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation. Transactional;
import java.math.BigDecimal;
import java.time. LocalDateTime;
import java.util.List;

@Service
public class PaymentService {
	
	@Value("${razorpay.key_id}")
	private String razorpayKeyId;
	
	@Value("${razorpay.key_secret}")
	private String razorpayKeySecret;
	
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final CartRepo cartRepository;
	
	public PaymentService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			CartRepo cartRepository) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.cartRepository = cartRepository;
	}
	
	@Transactional
	public String createOrder(int userId, BigDecimal totalAmount, List<OrderItem> cartItems) throws RazorpayException {
		
		// Create Razorpay client
		RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
		
		//prepare razprpay order request
		var orderRequest = new JSONObject();
		orderRequest.put("amount", totalAmount.multiply(BigDecimal.valueOf(100)).intValue());
		orderRequest.put("currency", "INR");
		orderRequest.put("receipt", "txn_" + System.currentTimeMillis());
		
		//create Razorpay order
		com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
		
		// save order details in database
		Order order = new Order();
		order.setOrderId(razorpayOrder.get("id"));
		order.setUserId(userId);
		order.setTotalAmount(totalAmount);
		order.setStatus(OrderStatus.PENDING);
		order.setCreatedAt(LocalDateTime.now());
		orderRepository.save(order);
		
		return razorpayOrder.get("id");

	}
	
	@Transactional
	public boolean verifyPayment(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature, int userId) {
		try {
			JSONObject attributes = new JSONObject();
			attributes.put("razorpay_order_id", razorpayOrderId);
			attributes.put("razorpay_payment_id", razorpayPaymentId);
			attributes.put("razorpay_signature", razorpaySignature);
			
			//verify Razorpay signature
			boolean isSignatureValid = com.razorpay.Utils.verifyPaymentSignature(attributes, razorpayKeySecret);
			
			if(isSignatureValid) {
				// update order status to success
				Order order = orderRepository.findById(razorpayOrderId).orElseThrow(() -> new RuntimeException("Order not found"));
				order.setStatus(OrderStatus.SUCCESS);
				order.setUpdatedAt(LocalDateTime.now());
				orderRepository.save(order);
				
				// fetch cart items for user
				List<CartItem> cartItems = cartRepository.findCartItemsWithProductDetails(userId);
				
				//save order items
				for(CartItem cartItem : cartItems) {
					OrderItem orderItem = new OrderItem();
					orderItem.setOrder(order);
					orderItem.setProductId(cartItem.getProduct().getProductId());
					orderItem.setQuantity(cartItem.getQuantity());
					orderItem.setPricePerUnit(cartItem.getProduct().getPrice());
					orderItem.setTotalPrice(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
					orderItemRepository.save(orderItem);
				}
				
				// Clear user's cart
				cartRepository.deleteAllCartItemsByUserId(userId);
				return true;
			}else {
				return false;
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return false;
		}
	}
	
	@Transactional
	public void saveOrderItems(String orderid, List<OrderItem> items) {
		Order order = orderRepository.findById(orderid).orElseThrow(() -> new RuntimeException("Order not found"));
		for(OrderItem item : items) {
			item.setOrder(order);
			orderItemRepository.save(item);
		}
	}
	
}
