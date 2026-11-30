package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="grocery_stores")
public class GroceryStore 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long storeID;
    @Column(nullable=false,length=100) public String storeName;
    @Column(length=150) public String address;
    @Column(length=50) public String city;
    @Column(length=50) public String state;
    @Column(nullable=false,length=10) public String zipCode;
    @Column(nullable=false) public boolean demoLocation=false;
}