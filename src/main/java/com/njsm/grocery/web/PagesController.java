package com.njsm.grocery.web;
import com.njsm.grocery.model.*;
import com.njsm.grocery.service.GroceryService;
import com.njsm.grocery.repo.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.util.*;
@Controller
public class PagesController 
{
    private final GroceryService g;
    private final PasswordEncoder encoder;
    private final UserRepository users;
    private final GroceryStoreRepository stores;
    private final ProductRepository products;
    private final GroceryListRepository lists;
    private final GroceryListItemRepository items;
    private final PriceSubmissionRepository submissions;
    public PagesController(GroceryService g, PasswordEncoder encoder,
        UserRepository users, GroceryStoreRepository stores,
        ProductRepository products, GroceryListRepository lists,
        GroceryListItemRepository items, PriceSubmissionRepository submissions) 
        {
            this.g = Objects.requireNonNull(g, "GroceryService is required");
            this.encoder = Objects.requireNonNull(encoder, "PasswordEncoder is required");
            this.users = Objects.requireNonNull(users, "UserRepository is required");
            this.stores = Objects.requireNonNull(stores, "GroceryStoreRepository is required");
            this.products = Objects.requireNonNull(products, "ProductRepository is required");
            this.lists = Objects.requireNonNull(lists, "GroceryListRepository is required");
            this.items = Objects.requireNonNull(items, "GroceryListItemRepository is required");
            this.submissions = Objects.requireNonNull(submissions, "PriceSubmissionRepository is required");
        }
    @ModelAttribute("siteName") String title(){return "NJSM Grocery Compare";}
    @GetMapping("/") String home(Model m){m.addAttribute("products",products.findAllByOrderByProductNameAsc());m.addAttribute("storeCount",stores.count());return "index";}
    @GetMapping("/compare") String compare(@RequestParam(defaultValue="") String zip,@RequestParam(defaultValue="") String q,Model m)
    {
        if(!zip.matches("[0-9]{5}"))
        {
            m.addAttribute("error","Enter a 5-digit ZIP code.");
            return home(m);
        }
        Map<Product,Integer> cart=new LinkedHashMap<>();products.findByProductNameIgnoreCase(q.trim()).ifPresent(p->cart.put(p,1));
        m.addAttribute("zip",zip);m.addAttribute("query",q);m.addAttribute("comparison",g.compare(zip,cart));return "compare";
    }
    @GetMapping("/register") String register(){return "register";}
    @PostMapping("/register") String registerPost(@RequestParam String username,@RequestParam String email,@RequestParam String password,RedirectAttributes ra)
    {
        username=username.trim();email=email.trim().toLowerCase(Locale.ROOT);
        if(!username.matches("[A-Za-z0-9_]{3,50}")||email.length()>100||!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")||password.length()<8||password.length()>128){ra.addFlashAttribute("error","Enter a valid username, email and password (8–128 characters).");return "redirect:/register";}
        if(users.existsByUsernameIgnoreCaseOrEmailIgnoreCase(username,email)){ra.addFlashAttribute("error","Username or email already exists.");return "redirect:/register";}
        User u=new User();u.username=username;u.email=email;u.passwordHash=encoder.encode(password);users.save(u);
        ra.addFlashAttribute("message","Account created. An admin must verify your account to report prices.");return "redirect:/login";
    }
    @GetMapping("/login") String login(){return "login";}
    @GetMapping("/lists") String lists(Authentication a,Model m){m.addAttribute("lists",lists.findByUser_UserIDOrderByDateCreatedDesc(g.user(a.getName()).userID));return "lists";}
    @PostMapping("/lists") String createList(@RequestParam String name,Authentication a,RedirectAttributes ra){if(name.isBlank()||name.length()>100){ra.addFlashAttribute("error","List name must be 1–100 characters.");return "redirect:/lists";}GroceryList l=new GroceryList();l.listName=name.trim();l.user=g.user(a.getName());lists.save(l);return "redirect:/lists/"+l.listID;}
    @GetMapping("/lists/{id}") String list(@PathVariable Long id,Authentication a,Model m){m.addAttribute("list",g.ownedList(id,a.getName()));m.addAttribute("items",items.findByList_ListIDOrderByListItemIDAsc(id));m.addAttribute("products",products.findAllByOrderByProductNameAsc());return "list";}
    @PostMapping("/lists/{id}/add") String add(@PathVariable Long id,@RequestParam Long productId,@RequestParam int quantity,Authentication a,RedirectAttributes ra){g.ownedList(id,a.getName());if(quantity<1||quantity>100||!products.existsById(productId)){ra.addFlashAttribute("error","Select a product and quantity from 1 to 100.");return "redirect:/lists/"+id;}var item=items.findByList_ListIDAndProduct_ProductID(id,productId).orElseGet(GroceryListItem::new);item.list=g.ownedList(id,a.getName());item.product=products.findById(productId).orElseThrow();item.quantity=Math.min(100,item.quantity+quantity);items.save(item);return "redirect:/lists/"+id;}
    @PostMapping("/lists/{id}/remove/{itemId}") String remove(@PathVariable Long id,@PathVariable Long itemId,Authentication a){g.ownedList(id,a.getName());var item=items.findById(itemId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!item.list.listID.equals(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND);items.delete(item);return "redirect:/lists/"+id;}
    @GetMapping("/lists/{id}/compare") String listCompare(@PathVariable Long id,@RequestParam(defaultValue="") String zip,Authentication a,Model m,RedirectAttributes ra){var list=g.ownedList(id,a.getName());if(!zip.matches("[0-9]{5}")){ra.addFlashAttribute("error","Enter a 5-digit ZIP code.");return "redirect:/lists/"+id;}Map<Product,Integer> cart=new LinkedHashMap<>();for(var item:items.findByList_ListIDOrderByListItemIDAsc(id))cart.put(item.product,item.quantity);m.addAttribute("list",list);m.addAttribute("zip",zip);m.addAttribute("comparison",g.compare(zip,cart));return "compare";}
    @GetMapping("/report") String report(Authentication a,Model m){m.addAttribute("products",products.findAllByOrderByProductNameAsc());m.addAttribute("stores",stores.findAll());m.addAttribute("submissions",submissions.findByUser_UserIDOrderBySubmissionDateDesc(g.user(a.getName()).userID));return "report";}
    @PostMapping("/report") String submit(@RequestParam Long productId,@RequestParam Long storeId,@RequestParam String zip,@RequestParam String price,@RequestParam(defaultValue="") String packageSize,@RequestParam(defaultValue="") String packageUnit,Authentication a,RedirectAttributes ra){try{g.report(g.user(a.getName()),productId,storeId,zip,new BigDecimal(price.trim()),packageSize,packageUnit);ra.addFlashAttribute("message","Submitted for administrator review.");}catch(IllegalArgumentException e){ra.addFlashAttribute("error",e.getMessage());}return "redirect:/report";}
    @GetMapping("/admin") String admin(Model m){m.addAttribute("users",users.findAll());m.addAttribute("pending",submissions.findByStatusOrderBySubmissionDateAsc("pending"));m.addAttribute("stores",stores.findAll());m.addAttribute("products",products.findAllByOrderByProductNameAsc());return "admin";}
    @PostMapping("/admin/stores") String createStore(@RequestParam String storeName, @RequestParam String address,
        @RequestParam String city,@RequestParam String state,@RequestParam String zip,RedirectAttributes ra) 
        {
            if(storeName.isBlank() || storeName.length()>100 || !zip.matches("[0-9]{5}") || address.length()>150 || city.length()>50 || state.length()>50) 
            {
                ra.addFlashAttribute("error","Provide a store name and valid five-digit ZIP code."); return "redirect:/admin";
            }
            GroceryStore store=new GroceryStore(); store.storeName=storeName.trim();store.address=address.trim();
            store.city=city.trim();store.state=state.trim();store.zipCode=zip;store.demoLocation=false;
            stores.save(store);ra.addFlashAttribute("message","Store location created.");return "redirect:/admin";
        }
    @PostMapping("/admin/stores/{id}") String updateStore(@PathVariable Long id,@RequestParam String address,
        @RequestParam String city,@RequestParam String state,@RequestParam String zip, RedirectAttributes ra) 
        {
            if(!zip.matches("[0-9]{5}") || address.length()>150 || city.length()>50 || state.length()>50) 
            {
                ra.addFlashAttribute("error","Invalid store location.");return "redirect:/admin";
            }
            GroceryStore store=stores.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
            store.address=address.trim();store.city=city.trim();store.state=state.trim();store.zipCode=zip;
            store.demoLocation=false;stores.save(store);
            ra.addFlashAttribute("message","Store location updated. Check the real address and ZIP before presenting the results.");return "redirect:/admin";
        }
        @PostMapping("/admin/products") String createProduct(@RequestParam String productName,
        @RequestParam(defaultValue="") String category,@RequestParam(defaultValue="") String unit,
        @RequestParam(required=false) Long storeId,@RequestParam(defaultValue="") String price,
        @RequestParam(defaultValue="") String packageSize,@RequestParam(defaultValue="") String packageUnit,RedirectAttributes ra) 
        {
            try 
            {
                g.addCatalogProduct(productName,category,unit,storeId,price,packageSize,packageUnit);
                ra.addFlashAttribute("message",storeId == null ? "Product added. You can assign prices below." : "Product and store price saved.");
            } 
            catch(IllegalArgumentException ex) {ra.addFlashAttribute("error",ex.getMessage());}
            return "redirect:/admin";
        }
    @PostMapping("/admin/prices") String setProductPrice(@RequestParam Long productId,
        @RequestParam Long storeId,@RequestParam String price,
        @RequestParam(defaultValue="") String packageSize,@RequestParam(defaultValue="") String packageUnit,RedirectAttributes ra) 
        {
            try 
            {
                g.setCatalogPrice(productId,storeId,price,packageSize,packageUnit);
                ra.addFlashAttribute("message","Store price saved. Existing prices for this product and store are updated.");
            } 
            catch(IllegalArgumentException ex) {ra.addFlashAttribute("error",ex.getMessage());}
            return "redirect:/admin";
        }
    @PostMapping("/admin/verify/{id}") String verify(@PathVariable Long id){User u=users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));u.isVerified=!u.isVerified;users.save(u);return "redirect:/admin";}
    @PostMapping("/admin/review/{id}/{action}") String review(@PathVariable Long id,@PathVariable String action,RedirectAttributes ra){try{g.review(id,action);ra.addFlashAttribute("message","Submission reviewed.");}catch(IllegalArgumentException e){ra.addFlashAttribute("error",e.getMessage());}return "redirect:/admin";}
}
