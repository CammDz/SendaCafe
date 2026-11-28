package com.sendacafe.repository;

import com.sendacafe.model.CafeProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<CafeProduct, Long> {
    List<CafeProduct> findByActiveTrueOrderByNameAsc();
    List<CafeProduct> findAllByOrderByNameAsc();
    long countByActiveTrue();
}
