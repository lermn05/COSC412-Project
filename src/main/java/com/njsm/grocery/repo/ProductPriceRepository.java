package com.njsm.grocery.repo;
import com.njsm.grocery.model.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ProductPriceRepository extends JpaRepository<ProductPrice,Long> { Optional<ProductPrice> findByProduct_ProductIDAndStore_StoreID(Long productID,Long storeID); List<ProductPrice> findByStore_ZipCodeAndProduct_ProductIDIn(String zip,List<Long> ids); }