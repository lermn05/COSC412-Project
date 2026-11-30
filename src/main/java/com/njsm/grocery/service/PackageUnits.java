package com.njsm.grocery.service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PackageUnits 
{
    private PackageUnits() {}
    private static final Map<String,BigDecimal> TO_BASE = Map.ofEntries
    (
    Map.entry("oz", BigDecimal.ONE), Map.entry("lb", new BigDecimal("16")),
    Map.entry("g", new BigDecimal("0.03527396195")), Map.entry("kg", new BigDecimal("35.27396195")),
    Map.entry("fl oz", BigDecimal.ONE), Map.entry("cup", new BigDecimal("8")),
    Map.entry("pt", new BigDecimal("16")), Map.entry("qt", new BigDecimal("32")),
    Map.entry("gal", new BigDecimal("128")), Map.entry("ml", new BigDecimal("0.0338140227")),
    Map.entry("l", new BigDecimal("33.8140227")),
    Map.entry("each", BigDecimal.ONE), Map.entry("dozen", new BigDecimal("12"))
    );
    private static final Set<String> MASS = Set.of("oz","lb","g","kg");
    private static final Set<String> VOLUME = Set.of("fl oz","cup","pt","qt","gal","ml","l");
    private static final Set<String> COUNT = Set.of("each","dozen");
    public static String normalize(String unit) 
    {
        if(unit==null) return "";
        String v=unit.trim().toLowerCase(Locale.ROOT);
        return switch(v) {case "fl. oz", "floz" -> "fl oz";case "ea", "item", "count" -> "each";case "doz" -> "dozen";default -> v;};
    }
    public static BigDecimal validateSize(String input) 
    {
        try 
        {
            BigDecimal v=new BigDecimal(input == null ? "" : input.trim());
            if (v.signum()<=0 || v.scale()>3 || v.compareTo(new BigDecimal("999999999.999"))>0)
                throw new IllegalArgumentException("Package size must be positive, with at most three decimal places.");
            return v;
        } catch(NumberFormatException ex){throw new IllegalArgumentException("Enter a valid positive package size.");}
    }
    public static String validateUnit(String input) 
    {
        String unit=normalize(input);
        if(!TO_BASE.containsKey(unit)) 
            throw new IllegalArgumentException("Select a valid package unit.");
        return unit;
    }
    public static String family(String unit) 
    {
        if(MASS.contains(unit))
            return "mass";
        if(VOLUME.contains(unit))
            return "volume";
        if(COUNT.contains(unit))
            return "count";
        return "";
    }
    public static String baseUnit(String unit) 
    {
        return switch(family(unit)){case "mass"->"oz";case "volume"->"fl oz";case "count"->"each";default->"";};
    }
    public static BigDecimal unitPrice(BigDecimal price, BigDecimal size, String rawUnit) 
    {
        String unit=normalize(rawUnit);
        if(price==null || size==null || size.signum()<=0 || !TO_BASE.containsKey(unit))
            return null;
        return price.divide(size.multiply(TO_BASE.get(unit)), 6, RoundingMode.HALF_UP);
    }
    public static String label(BigDecimal price,BigDecimal size,String unit) 
    {
        BigDecimal n=unitPrice(price,size,unit);
        if(n==null)
            return null;
        return "$"+n.setScale(4,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+"/"+baseUnit(normalize(unit));
    }
    public static String description(BigDecimal size,String unit) 
    {
        return size==null?null:size.stripTrailingZeros().toPlainString()+" "+normalize(unit);
    }
}