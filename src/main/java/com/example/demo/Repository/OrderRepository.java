package com.example.demo.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
	
	//@Query("SELECT o FROM Order o WHERE MONTH(o.createdAt) = :month AND YEAR(o.createdAt) = :year AND o.status = 'SUCCESS'") 
	//List<Order> findSuccessfulOrdersByMonthAndYear (int month, int year);
//	
//	@Query("SELECT o FROM Order o WHERE DATE(o.createdAt) = :date AND o.status = 'SUCCESS'")
//	List<Order> findSuccessfulOrdersByDate (LocalDate date);
//	
//	@Query("SELECT o FROM Order o WHERE YEAR(o.createdAt) = :year AND o.status = 'SUCCESS'")
//	List<Order> findSuccessfulOrdersByYear(int year);
//	
//	@Query("SELECT COALESCE (SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'SUCCESS'") 
//	BigDecimal calculateOverallBusiness();
//	
//	@Query("SELECT o FROM Order o WHERE o.status = :status")
//	List<Order> findAllByStatus (String status);
	
	
	
	
	
	
	// Custom query methods can be added here if needed
	    @Query(value = "SELECT * FROM orders WHERE MONTH(created_at) = :month AND YEAR(created_at) = :year AND status = 'SUCCESS'", nativeQuery = true)
	    List<Order> findSuccessfulOrdersByMonthAndYear(int month, int year);

	    @Query(value = "SELECT * FROM orders WHERE DATE(created_at) = :date AND status = 'SUCCESS'", nativeQuery = true)
	    List<Order> findSuccessfulOrdersByDate(LocalDate date);

	    @Query(value = "SELECT * FROM orders WHERE YEAR(created_at) = :year AND status = 'SUCCESS'", nativeQuery = true)
	    List<Order> findSuccessfulOrdersByYear(int year);

	    @Query(value = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status = 'SUCCESS'", nativeQuery = true)
	    BigDecimal calculateOverallBusiness();

	    List<Order> findAllByStatus(OrderStatus status); // Use enum type, not String
	
}
