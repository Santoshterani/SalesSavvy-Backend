package com.example.demo.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.Entity.JWTTOKEN;

@Repository
public interface TokenRepository extends JpaRepository<JWTTOKEN, Integer>{
	@Query("select t from JWTTOKEN t where t.user.userId = :userId")
	JWTTOKEN findByUserId(@Param("userId") int userId);
	
	Optional <JWTTOKEN> findByToken(String token);
	
	@Modifying
	@Transactional
	@Query("delete from JWTTOKEN t where t.user.userId = :userId")
	void deleteByUserId(Integer userId);
		
}
