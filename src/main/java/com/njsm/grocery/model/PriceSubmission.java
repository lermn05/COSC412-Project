package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="price_submissions")
public class PriceSubmission 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long submissionID;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="userID") public User user;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="priceID") public ProductPrice priceRecord;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal submittedPrice;
    @Column(precision=12,scale=3) public BigDecimal submittedPackageSize;
    @Column(length=16) public String submittedPackageUnit;
    @Column(nullable=false) public LocalDateTime submissionDate=LocalDateTime.now();
    @Column(nullable=false,length=20) public String status="pending";
}