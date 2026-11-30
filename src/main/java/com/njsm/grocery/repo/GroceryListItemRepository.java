package com.njsm.grocery.repo;
import com.njsm.grocery.model.GroceryListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface GroceryListItemRepository extends JpaRepository<GroceryListItem,Long> { List<GroceryListItem> findByList_ListIDOrderByListItemIDAsc(Long id); Optional<GroceryListItem> findByList_ListIDAndProduct_ProductID(Long listId,Long productId); }