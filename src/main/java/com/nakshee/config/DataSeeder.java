package com.nakshee.config;

import com.nakshee.model.*;
import com.nakshee.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.*;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            log.info("Seeding Nakshee database...");

            // ── Admin user ──────────────────────────────────────────────────────
            if (!userRepository.existsByEmail("admin@nakshee.com")) {
                userRepository.save(User.builder()
                        .firstName("Admin").lastName("Nakshee")
                        .email("admin@nakshee.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(User.Role.ADMIN).build());
            }
            if (!userRepository.existsByEmail("user@nakshee.com")) {
                userRepository.save(User.builder()
                        .firstName("Priya").lastName("Sharma")
                        .email("user@nakshee.com")
                        .password(passwordEncoder.encode("user123"))
                        .role(User.Role.USER).build());
            }

            // ── Categories ──────────────────────────────────────────────────────
            Map<String, Category> cats = new LinkedHashMap<>();
            String[][] catData = {
                {"Kurta Sets",    "kurta-sets",    "0"},
                {"Suits",         "suits",          "1"},
                {"Kurtas",        "kurtas",         "2"},
                {"Short Kurtis",  "short-kurtis",   "3"},
                {"Co-ords",       "co-ords",        "4"},
                {"Sarees",        "sarees",         "5"},
                {"Plus Sizes",    "plus-sizes",     "6"},
                {"Dresses",       "dresses",        "7"},
                {"Bottoms",       "bottoms",        "8"},
                {"Lehengas",      "lehengas",       "9"},
                {"Loungewear",    "loungewear",     "10"},
                {"Shirts",        "shirts",         "11"},
                {"Tops",          "tops",           "12"},
                {"Sale",          "sale",           "13"},
            };
            for (String[] d : catData) {
                Category c = categoryRepository.findBySlug(d[1]).orElseGet(() ->
                        categoryRepository.save(Category.builder()
                                .name(d[0]).slug(d[1])
                                .displayOrder(Integer.parseInt(d[2])).active(true).build()));
                cats.put(d[1], c);
            }

            // ── Sample products ─────────────────────────────────────────────────
            if (productRepository.count() == 0) {
                seedProducts(cats);
            }
            log.info("Seeding complete.");
        };
    }

    private void seedProducts(Map<String, Category> cats) {
        // Colour palettes for Unsplash placeholder images (ethnic wear search)
        List<String[]> products = new ArrayList<>();
        // {name, slug, price, mrp, category-slug, fabric, colour, featured, newArrival, onSale, img1, img2}
        products.add(new String[]{"Floral Printed Kurta Set", "floral-printed-kurta-set", "1299", "1899",
                "kurta-sets", "Cotton", "Blue", "true", "true", "false",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600"});
        products.add(new String[]{"Embroidered Straight Kurta Set", "embroidered-straight-kurta-set", "1799", "2499",
                "kurta-sets", "Georgette", "Pink", "true", "false", "false",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"});
        products.add(new String[]{"Bandhani Print Kurta Set", "bandhani-print-kurta-set", "999", "1499",
                "kurta-sets", "Rayon", "Green", "false", "true", "true",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600"});
        products.add(new String[]{"Block Print Anarkali Suit", "block-print-anarkali-suit", "2199", "2999",
                "suits", "Cotton", "Yellow", "true", "false", "false",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600"});
        products.add(new String[]{"Chikankari Straight Suit", "chikankari-straight-suit", "1699", "2299",
                "suits", "Georgette", "White", "false", "true", "false",
                "https://images.unsplash.com/photo-1594938298603-c8148c4b4348?w=600",
                "https://images.unsplash.com/photo-1594938298603-c8148c4b4348?w=600"});
        products.add(new String[]{"Cotton Palazzo Suit", "cotton-palazzo-suit", "899", "1399",
                "suits", "Cotton", "Peach", "false", "false", "true",
                "https://images.unsplash.com/photo-1617127365659-c47fa864d8bc?w=600",
                "https://images.unsplash.com/photo-1617127365659-c47fa864d8bc?w=600"});
        products.add(new String[]{"Designer Printed Kurta", "designer-printed-kurta", "799", "1199",
                "kurtas", "Cotton", "Mustard", "true", "true", "false",
                "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=600",
                "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=600"});
        products.add(new String[]{"Gota Patti Festive Kurta", "gota-patti-festive-kurta", "1299", "1999",
                "kurtas", "Silk", "Maroon", "false", "false", "true",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"});
        products.add(new String[]{"Linen Blend Short Kurti", "linen-blend-short-kurti", "699", "999",
                "short-kurtis", "Linen", "Blue", "false", "true", "false",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600"});
        products.add(new String[]{"Casual Printed Short Kurti", "casual-printed-short-kurti", "599", "899",
                "short-kurtis", "Rayon", "Green", "false", "false", "true",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600"});
        products.add(new String[]{"Striped Co-ord Set", "striped-co-ord-set", "1499", "1999",
                "co-ords", "Cotton", "Orange", "true", "true", "false",
                "https://images.unsplash.com/photo-1594938298603-c8148c4b4348?w=600",
                "https://images.unsplash.com/photo-1594938298603-c8148c4b4348?w=600"});
        products.add(new String[]{"Floral Co-ord Palazzo Set", "floral-co-ord-palazzo-set", "1299", "1799",
                "co-ords", "Georgette", "Pink", "false", "false", "false",
                "https://images.unsplash.com/photo-1617127365659-c47fa864d8bc?w=600",
                "https://images.unsplash.com/photo-1617127365659-c47fa864d8bc?w=600"});
        products.add(new String[]{"Silk Banarasi Saree", "silk-banarasi-saree", "2499", "3499",
                "sarees", "Silk", "Red", "true", "false", "false",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600"});
        products.add(new String[]{"Chiffon Printed Saree", "chiffon-printed-saree", "1299", "1999",
                "sarees", "Chiffon", "Purple", "false", "true", "false",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"});
        products.add(new String[]{"Georgette Embroidered Saree", "georgette-embroidered-saree", "1799", "2499",
                "sarees", "Georgette", "Teal", "false", "false", "true",
                "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=600",
                "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=600"});
        products.add(new String[]{"Plus Size Printed Kurta Set", "plus-size-printed-kurta-set", "1199", "1699",
                "plus-sizes", "Rayon", "Blue", "false", "true", "false",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600"});
        products.add(new String[]{"Ethnic Maxi Dress", "ethnic-maxi-dress", "1499", "1999",
                "dresses", "Georgette", "Yellow", "true", "true", "false",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600"});
        products.add(new String[]{"Floral Wrap Dress", "floral-wrap-dress", "1299", "1799",
                "dresses", "Rayon", "Green", "false", "false", "true",
                "https://images.unsplash.com/photo-1594938298603-c8148c4b4348?w=600",
                "https://images.unsplash.com/photo-1594938298603-c8148c4b4348?w=600"});
        products.add(new String[]{"Cotton Palazzos", "cotton-palazzos", "699", "999",
                "bottoms", "Cotton", "Black", "false", "true", "false",
                "https://images.unsplash.com/photo-1617127365659-c47fa864d8bc?w=600",
                "https://images.unsplash.com/photo-1617127365659-c47fa864d8bc?w=600"});
        products.add(new String[]{"Printed Sharara Pants", "printed-sharara-pants", "899", "1299",
                "bottoms", "Georgette", "Pink", "false", "false", "true",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600"});
        products.add(new String[]{"Embroidered Bridal Lehenga", "embroidered-bridal-lehenga", "4999", "7999",
                "lehengas", "Silk", "Red", "true", "false", "false",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600"});
        products.add(new String[]{"Festive Lehenga Set", "festive-lehenga-set", "2999", "4499",
                "lehengas", "Georgette", "Maroon", "false", "true", "false",
                "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=600",
                "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=600"});
        products.add(new String[]{"Cotton Night Suit", "cotton-night-suit", "799", "1099",
                "loungewear", "Cotton", "Lavender", "false", "true", "false",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600",
                "https://images.unsplash.com/photo-1614632537239-e2258a9b22d3?w=600"});
        products.add(new String[]{"Striped Lounge Set", "striped-lounge-set", "999", "1399",
                "loungewear", "Rayon", "Blue", "false", "false", "true",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600",
                "https://images.unsplash.com/photo-1609741199744-b1e95fece8b3?w=600"});

        List<String> sizes = List.of("XS", "S", "M", "L", "XL", "2XL", "3XL");

        for (String[] p : products) {
            Category cat = cats.get(p[4]);
            if (cat == null) continue;

            Product product = Product.builder()
                    .name(p[0]).slug(p[1])
                    .price(new BigDecimal(p[2])).mrp(new BigDecimal(p[3]))
                    .category(cat).fabric(p[5]).color(p[6])
                    .featured(Boolean.parseBoolean(p[7]))
                    .newArrival(Boolean.parseBoolean(p[8]))
                    .onSale(Boolean.parseBoolean(p[9]))
                    .images(new ArrayList<>(List.of(p[10], p[11])))
                    .availableSizes(new ArrayList<>(sizes))
                    .stockQuantity(50).active(true)
                    .description("Crafted with premium " + p[5].toLowerCase() +
                            " fabric in a beautiful " + p[6].toLowerCase() +
                            " colour. Perfect for casual and festive occasions. " +
                            "Part of the Nakshee exclusive collection.")
                    .build();
            product.setDiscountPercent(new BigDecimal(product.getDiscountPercentage()));
            productRepository.save(product);
        }
    }
}
