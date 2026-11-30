package com.njsm.grocery.repo;
import com.njsm.grocery.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<User,Long> { Optional<User> findByUsernameIgnoreCase(String username); boolean existsByUsernameIgnoreCaseOrEmailIgnoreCase(String username,String email); }