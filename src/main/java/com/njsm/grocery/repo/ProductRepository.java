package com.njsm.grocery.repo;
import com.njsm.grocery.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ProductRepository extends JpaRepository<Product,Long> { Optional<Product> findByProductNameIgnoreCase(String name); List<Product> findAllByOrderByProductNameAsc(); }