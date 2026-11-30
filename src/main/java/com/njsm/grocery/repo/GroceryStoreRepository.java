package com.njsm.grocery.repo;
import com.njsm.grocery.model.GroceryStore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface GroceryStoreRepository extends JpaRepository<GroceryStore,Long> { List<GroceryStore> findByZipCodeOrderByStoreNameAsc(String zip); }