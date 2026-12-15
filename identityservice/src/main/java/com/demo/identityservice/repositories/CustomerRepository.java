package com.demo.identityservice.repositories;

import com.demo.identityservice.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository("customerRepository")
public interface CustomerRepository extends JpaRepository<User, Long> {
	
	@Modifying
	@Transactional
	@Query(value = "TRUNCATE TABLE customer", nativeQuery = true)
	void truncateUsers();
}
