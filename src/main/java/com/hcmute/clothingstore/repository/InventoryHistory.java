package com.hcmute.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryHistory extends JpaRepository<InventoryHistory,Long> {
}
