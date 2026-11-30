package com.njsm.grocery.repo;
import com.njsm.grocery.model.GroceryList;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface GroceryListRepository extends JpaRepository<GroceryList,Long> { List<GroceryList> findByUser_UserIDOrderByDateCreatedDesc(Long id); }