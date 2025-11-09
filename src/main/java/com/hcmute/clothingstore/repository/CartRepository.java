package com.hcmute.clothingstore.repository;

import com.hcmute.clothingstore.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart,Long> {
}
