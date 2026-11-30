package com.njsm.grocery.config;
import com.njsm.grocery.repo.UserRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import java.util.*;

@Configuration
public class SecurityConfig 
{
  @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
  @Bean UserDetailsService details(UserRepository users)
  { return username -> 
    {
    var u=users.findByUsernameIgnoreCase(username).orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
    List<SimpleGrantedAuthority> roles=new ArrayList<>(); roles.add(new SimpleGrantedAuthority("ROLE_USER"));
    if(u.isVerified)roles.add(new SimpleGrantedAuthority("ROLE_VERIFIED"));
    if(u.isAdmin)roles.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
    return new org.springframework.security.core.userdetails.User(u.username,u.passwordHash,roles);
    };
  } 
  @Bean SecurityFilterChain filter(HttpSecurity http) throws Exception 
  { return http
    .authorizeHttpRequests(a->a.requestMatchers("/","/compare","/register","/login","/css/**","/error").permitAll()
    .requestMatchers("/admin/**").hasRole("ADMIN").requestMatchers("/report/**").hasRole("VERIFIED")
    .anyRequest().authenticated())
    .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/",false).permitAll())
    .logout(l->l.logoutUrl("/logout").logoutSuccessUrl("/?logout"))
    .build();
  }
}