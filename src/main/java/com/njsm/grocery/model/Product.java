package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="products")
public class Product 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long productID;
    @Column(nullable=false,length=100,unique=true) public String productName;
    @Column(length=50) public String category;
    @Column(length=255) public String description;
    @Column(length=30) public String unit;
}