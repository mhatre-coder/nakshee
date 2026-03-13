package com.nakshee.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String slug;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    private BigDecimal mrp;
    private BigDecimal discountPercent;

    private String fabric;
    private String color;
    private String occasion;
    private String pattern;
    private String sleeveType;

    @ElementCollection
    @CollectionTable(name = "product_sizes", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "size")
    @Builder.Default
    private List<String> availableSizes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    @Builder.Default
    private List<String> images = new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();

    private int stockQuantity;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private boolean featured = false;

    @Builder.Default
    private boolean newArrival = false;

    @Builder.Default
    private boolean onSale = false;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private double averageRating;
    private int reviewCount;

    public String getPrimaryImage() {
        return images.isEmpty() ? "/images/placeholder.jpg" : images.get(0);
    }

    public int getDiscountPercentage() {
        if (mrp != null && mrp.compareTo(BigDecimal.ZERO) > 0) {
            return mrp.subtract(price).multiply(BigDecimal.valueOf(100))
                    .divide(mrp, 0, java.math.RoundingMode.HALF_UP).intValue();
        }
        return 0;
    }
}
