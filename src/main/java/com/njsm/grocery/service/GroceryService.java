package com.njsm.grocery.service;
import com.njsm.grocery.model.*;
import com.njsm.grocery.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
@Service
public class GroceryService 
{
  public final UserRepository users; public final GroceryStoreRepository stores; public final ProductRepository products;
  public final ProductPriceRepository prices; public final GroceryListRepository lists; public final GroceryListItemRepository items; public final PriceSubmissionRepository submissions;
  public GroceryService(UserRepository u, GroceryStoreRepository s, ProductRepository p,
                        ProductPriceRepository pp, GroceryListRepository l,
                        GroceryListItemRepository i, PriceSubmissionRepository ps) 
  {
    users = Objects.requireNonNull(u, "UserRepository is required");
    stores = Objects.requireNonNull(s, "GroceryStoreRepository is required");
    products = Objects.requireNonNull(p, "ProductRepository is required");
    prices = Objects.requireNonNull(pp, "ProductPriceRepository is required");
    lists = Objects.requireNonNull(l, "GroceryListRepository is required");
    items = Objects.requireNonNull(i, "GroceryListItemRepository is required");
    submissions = Objects.requireNonNull(ps, "PriceSubmissionRepository is required");
  }
  public User user(String username){return users.findByUsernameIgnoreCase(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
  public GroceryList ownedList(Long id,String username){var l=lists.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!l.user.userID.equals(user(username).userID))throw new ResponseStatusException(HttpStatus.NOT_FOUND);return l;}
  public record Cell(GroceryStore store,BigDecimal price,boolean winner,String unitSize,String unitPriceLabel,String sourceUrl,String sourceNote,boolean bestComparableUnitPrice) {}
  public record Row(Product product,int quantity,BigDecimal minimum,List<Cell> cells) {}
  public record Total(GroceryStore store,BigDecimal total,boolean complete,boolean winner) {}
  public record Comparison(List<GroceryStore> stores,List<Row> rows,List<Total> totals) {}
  public Comparison compare(String zip,Map<Product,Integer> cart)
  {
    List<GroceryStore> shop=stores.findByZipCodeOrderByStoreNameAsc(zip);
    if(cart.isEmpty())return new Comparison(shop,List.of(),List.of());
    List<Long> ids=cart.keySet().stream().map(p->p.productID).toList();
    Map<String,ProductPrice> records=new HashMap<>();
    for(var p:prices.findByStore_ZipCodeAndProduct_ProductIDIn(zip,ids))
    if(p.price.signum()>0)records.put(p.product.productID+":"+p.store.storeID,p);
    Map<String,BigDecimal> lookup=new HashMap<>();
    for(var e:records.entrySet())lookup.put(e.getKey(),e.getValue().price);
    List<Row> rows=new ArrayList<>();
    for(var entry:cart.entrySet())
    {
      Product p=entry.getKey(); BigDecimal min=null;
      for(var s:shop){var price=lookup.get(p.productID+":"+s.storeID);if(price!=null&&(min==null||price.compareTo(min)<0))min=price;}
      Map<Long,BigDecimal> normalized=new HashMap<>();
      String commonFamily=null;boolean comparable=true;
      for(var store:shop) 
      {
        var record=records.get(p.productID+":"+store.storeID);
        if(record==null || record.packageSize==null || record.packageUnit==null) {comparable=false;break;}
          String family=PackageUnits.family(record.packageUnit);
        if(family.isEmpty() || (commonFamily!=null && !commonFamily.equals(family))) {comparable=false;break;}
          commonFamily=family;
        normalized.put(store.storeID,PackageUnits.unitPrice(record.price,record.packageSize,record.packageUnit));
      }
      BigDecimal minUnit=comparable && normalized.size()>1 ? normalized.values().stream().min(BigDecimal::compareTo).orElse(null):null;
      List<Cell> cells=new ArrayList<>();
      for(var store:shop) 
      {
        var record=records.get(p.productID+":"+store.storeID);
        BigDecimal price=lookup.get(p.productID+":"+store.storeID);
        String size=record==null?null:(record.packageSize!=null ? PackageUnits.description(record.packageSize,record.packageUnit):record.unitSize);
        String unitLabel=record==null?null:(record.packageSize!=null ? PackageUnits.label(record.price,record.packageSize,record.packageUnit):record.unitPriceLabel);
        cells.add(new Cell(store,price,min!=null && price!=null && price.compareTo(min)==0,
        size,unitLabel,record==null?null:record.sourceUrl,record==null?null:record.sourceNote,
        minUnit!=null && normalized.containsKey(store.storeID) && normalized.get(store.storeID).compareTo(minUnit)==0));
      }
      rows.add(new Row(p,entry.getValue(),min,cells));
    }
    List<Total> totals=new ArrayList<>();BigDecimal minTotal=null;
    for(var s:shop)
    {
      BigDecimal sum=BigDecimal.ZERO;boolean complete=true;
      for(var e:cart.entrySet()){var price=lookup.get(e.getKey().productID+":"+s.storeID);if(price==null){complete=false;break;}sum=sum.add(price.multiply(BigDecimal.valueOf(e.getValue())));}
      if(complete&&(minTotal==null||sum.compareTo(minTotal)<0))minTotal=sum;
      totals.add(new Total(s,complete?sum:null,complete,false));
    }
    List<Total> finalized=new ArrayList<>();for(var t:totals)finalized.add(new Total(t.store(),t.total(),t.complete(),t.complete()&&minTotal!=null&&t.total().compareTo(minTotal)==0));
    return new Comparison(shop,rows,finalized);
  }
  @Transactional public Product addCatalogProduct(String name, String category, String unit, Long storeId, String amountText, String packageSizeText, String packageUnitText) 
  {
    name = name == null ? "" : name.trim();
    category = category == null ? "" : category.trim();
    unit = unit == null ? "" : unit.trim();
    if (name.isBlank() || name.length() > 100 || category.length() > 50 || unit.length() > 30)
      throw new IllegalArgumentException("Enter a product name (up to 100 characters), category, and unit.");
    if (products.findByProductNameIgnoreCase(name).isPresent())
      throw new IllegalArgumentException("Product already exists. Use Manage Product Prices to add its store price.");
    boolean hasPrice = amountText != null && !amountText.isBlank();
    if (hasPrice != (storeId != null))
      throw new IllegalArgumentException("Select both a store and a price, or leave both blank.");
    GroceryStore store = storeId == null ? null : stores.findById(storeId)
      .orElseThrow(() -> new IllegalArgumentException("Select a valid grocery store."));
    BigDecimal amount = hasPrice ? parseCatalogPrice(amountText) : null;
    PackageSpec spec = validatePackage(packageSizeText,packageUnitText);
    Product product = new Product();
    product.productName = name; product.category = category; product.unit = unit;
    product = products.save(product);
    if (store != null) saveCatalogPrice(product, store, amount, spec);
      return product;
  }
  @Transactional public void setCatalogPrice(Long productId, Long storeId, String amountText, String packageSizeText, String packageUnitText) 
  {
    Product product = products.findById(productId)
      .orElseThrow(() -> new IllegalArgumentException("Select a valid product."));
    GroceryStore store = stores.findById(storeId)
      .orElseThrow(() -> new IllegalArgumentException("Select a valid grocery store."));
    saveCatalogPrice(product, store, parseCatalogPrice(amountText), validatePackage(packageSizeText,packageUnitText));
  }
  private static BigDecimal parseCatalogPrice(String amountText) 
  {
    try 
    {
      BigDecimal amount = new BigDecimal(amountText == null ? "" : amountText.trim());
      if (amount.signum() <= 0 || amount.scale() > 2 || amount.compareTo(new BigDecimal("99999999.99")) > 0)
        throw new IllegalArgumentException("Price must be positive, at most two decimal places, and within the database limit.");
      return amount;
    } catch (NumberFormatException ex) {throw new IllegalArgumentException("Enter a valid numeric price.");}
  }
  private record PackageSpec(BigDecimal size,String unit) {}
  private static PackageSpec validatePackage(String size, String unit) 
  {
    boolean hasSize=size!=null && !size.isBlank();
    boolean hasUnit=unit!=null && !unit.isBlank();
    if(hasSize!=hasUnit) throw new IllegalArgumentException("Enter both package size and unit, or leave both blank.");
      return hasSize?new PackageSpec(PackageUnits.validateSize(size),PackageUnits.validateUnit(unit)):null;
  }
  private void saveCatalogPrice(Product product, GroceryStore store, BigDecimal amount, PackageSpec spec) 
  {
    ProductPrice record = prices.findByProduct_ProductIDAndStore_StoreID(product.productID, store.storeID)
      .orElseGet(() -> {ProductPrice fresh = new ProductPrice(); fresh.product = product; fresh.store = store; return fresh;});
    record.price = amount;
    if(spec != null) 
    {
      record.packageSize=spec.size();record.packageUnit=spec.unit();
      record.unitSize=PackageUnits.description(spec.size(),spec.unit());
      record.unitPriceLabel=PackageUnits.label(amount,spec.size(),spec.unit());
    } 
    else if(record.packageSize!=null) 
    {
      record.unitPriceLabel=PackageUnits.label(amount,record.packageSize,record.packageUnit);
    }
    record.lastUpdated = LocalDateTime.now();
    prices.save(record);
  }
  @Transactional public void report(User user,Long productId,Long storeId,String zip,BigDecimal amount,String packageSizeText,String packageUnitText)
  {
    if(zip==null || !zip.matches("[0-9]{5}")) 
      throw new IllegalArgumentException("Enter a valid 5-digit store ZIP code.");
    if(amount==null||amount.signum()<=0||amount.scale()>2||amount.compareTo(new BigDecimal("99999999.99"))>0)
      throw new IllegalArgumentException("Enter a positive price with up to two decimal places.");
    PackageSpec spec=validatePackage(packageSizeText,packageUnitText);
    Product product=products.findById(productId).orElseThrow(()->new IllegalArgumentException("Invalid product"));
    GroceryStore store=stores.findById(storeId).orElseThrow(()->new IllegalArgumentException("Invalid store"));
    if (!store.zipCode.equals(zip)) 
      throw new IllegalArgumentException("ZIP code does not match the selected store.");
    ProductPrice current=prices.findByProduct_ProductIDAndStore_StoreID(productId,storeId).orElseGet(()->{var p=new ProductPrice();p.product=product;p.store=store;p.price=BigDecimal.ZERO;return prices.save(p);});
    PriceSubmission sub=submissions.findByUser_UserIDAndPriceRecord_PriceIDAndStatus(user.userID,current.priceID,"pending").orElseGet(PriceSubmission::new);
    sub.user=user;sub.priceRecord=current;sub.submittedPrice=amount;
    sub.submittedPackageSize=spec==null?null:spec.size();sub.submittedPackageUnit=spec==null?null:spec.unit();sub.submissionDate=LocalDateTime.now();sub.status="pending";submissions.save(sub);
  }
  @Transactional public void review(Long id,String action)
  {
    if(!action.equals("approve")&&!action.equals("reject"))
      throw new IllegalArgumentException("Unknown action");
    PriceSubmission s=submissions.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    if(!s.status.equals("pending"))
      throw new IllegalArgumentException("Already reviewed");
    if(action.equals("approve"))
    {
      s.priceRecord.price=s.submittedPrice;
      if(s.submittedPackageSize!=null && s.submittedPackageUnit!=null) 
      {
        s.priceRecord.packageSize=s.submittedPackageSize;s.priceRecord.packageUnit=s.submittedPackageUnit;
        s.priceRecord.unitSize=PackageUnits.description(s.submittedPackageSize,s.submittedPackageUnit);
      }
      if(s.priceRecord.packageSize!=null)
        s.priceRecord.unitPriceLabel=PackageUnits.label(s.priceRecord.price,s.priceRecord.packageSize,s.priceRecord.packageUnit);
      s.priceRecord.lastUpdated=LocalDateTime.now();prices.save(s.priceRecord);
      for(var other:submissions.findByPriceRecord_PriceIDAndStatus(s.priceRecord.priceID,"pending"))if(!other.submissionID.equals(s.submissionID)){other.status="superseded";submissions.save(other);}
    }
    s.status=action.equals("approve")?"approved":"rejected";submissions.save(s);
  }
}