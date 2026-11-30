package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="grocery_lists")
public class GroceryList 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long listID;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="userID") public User user;
    @Column(nullable=false,length=100) public String listName;
    @Column(nullable=false) public LocalDateTime dateCreated=LocalDateTime.now();
}