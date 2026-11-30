package com.njsm.grocery.config;
import com.njsm.grocery.model.*;
import com.njsm.grocery.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class SeedData 
{
   @Bean CommandLineRunner bootstrap(UserRepository users, GroceryStoreRepository storesRepo,
   ProductRepository productsRepo, ProductPriceRepository prices, PasswordEncoder encoder,
   @Value("${app.seed:false}") boolean seed,
   @Value("${app.sample-zip:21204}") String sampleZip,
   @Value("${ADMIN_USERNAME:}") String adminName,
   @Value("${ADMIN_PASSWORD:}") String adminPassword,
   @Value("${ADMIN_EMAIL:admin@example.local}") String adminEmail) 
   {
      return args -> 
      {
      if (!adminName.isBlank() && !adminPassword.isBlank() && adminPassword.length() >= 8
         && users.findByUsernameIgnoreCase(adminName).isEmpty()) 
         {
            User u = new User(); u.username = adminName; u.email = adminEmail;
            u.passwordHash = encoder.encode(adminPassword); u.isVerified = true; u.isAdmin = true;
            users.save(u);
         }
      if (!seed) return;
      Map<String,Product> products = new HashMap<>();
      for (Product p : productsRepo.findAll()) products.put(p.productName, p);
         Map<String,GroceryStore> stores = new HashMap<>();
      for (GroceryStore s : storesRepo.findAll())
         stores.putIfAbsent(s.storeName, s);
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(
         new ClassPathResource("grocery_staples.tsv").getInputStream(), StandardCharsets.UTF_8))) 
         {
            String line = reader.readLine(); 
            while ((line = reader.readLine()) != null) 
            {
               String[] v = line.split("\t", -1);
               if (v.length != 7) throw new IllegalStateException("Bad staple row: " + line);
               Product product = products.get(v[0]);
               if (product == null) 
               {
                  product = new Product(); product.productName = v[0];
                  product.category = categorize(v[0]); product.unit = "See store package size";
                  product.description = "Prices supplied by NJSM team; may differ by brand or package size";
                  product = productsRepo.save(product); products.put(v[0], product);
               }
               GroceryStore store = stores.get(v[1]);
               if (store == null) 
               {
                  store = new GroceryStore(); store.storeName = v[1]; store.zipCode = sampleZip;
                  store.city = ""; store.state = "";
                  store.address = ""; store.demoLocation = true;
                  store = storesRepo.save(store); stores.put(v[1],store);
               }
               if (prices.findByProduct_ProductIDAndStore_StoreID(product.productID,store.storeID).isPresent()) continue;
               ProductPrice price = new ProductPrice();
               price.product = product; price.store = store; price.price = new BigDecimal(v[2]);
               price.unitSize = v[3]; price.unitPriceLabel = v[4];
               price.sourceNote = v[5]; price.sourceUrl = v[6];
               prices.save(price);
            }
         }
      };
   }
   private static String categorize(String name) 
   {
      if (name.contains("Milk") || name.equals("Eggs") || name.contains("Butter")) return "Dairy & Eggs";
      if (name.contains("Beef")) return "Meat";
      if (name.contains("Bread")) return "Bakery";
      if (name.contains("Banana") || name.contains("Apple") || name.contains("Onion") || name.contains("Tomato")) return "Produce";
      return "Pantry";
   }
}