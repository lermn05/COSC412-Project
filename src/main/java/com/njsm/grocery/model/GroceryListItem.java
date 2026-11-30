package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="grocery_list_items", uniqueConstraints=@UniqueConstraint(columnNames={"listID","productID"}))
public class GroceryListItem 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long listItemID;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="listID") public GroceryList list;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="productID") public Product product;
    @Column(nullable=false) public int quantity;
}