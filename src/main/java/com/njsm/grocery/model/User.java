package com.njsm.grocery.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="users")
public class User 
{
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long userID;
    @Column(nullable=false,length=50,unique=true) public String username;
    @Column(nullable=false,length=100,unique=true) public String email;
    @Column(nullable=false,length=255) public String passwordHash;
    @Column(nullable=false) public boolean isVerified=false;
    @Column(nullable=false) public boolean isAdmin=false;
}