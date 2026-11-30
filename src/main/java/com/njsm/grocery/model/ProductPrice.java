package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="product_prices", uniqueConstraints=@UniqueConstraint(columnNames={"productID","storeID"}))
public class ProductPrice 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long priceID;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="productID") public Product product;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="storeID") public GroceryStore store;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal price=BigDecimal.ZERO;
    @Column(precision=12,scale=3) public BigDecimal packageSize;
    @Column(length=16) public String packageUnit;
    @Column(length=80) public String unitSize;
    @Column(length=40) public String unitPriceLabel;
    @Column(length=650) public String sourceUrl;
    @Column(length=120) public String sourceNote;
    @Column(nullable=false) public LocalDateTime lastUpdated=LocalDateTime.now();
}