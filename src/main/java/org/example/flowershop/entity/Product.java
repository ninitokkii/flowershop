package org.example.flowershop.entity;

import jakarta.persistence.*;
import lombok.*;

/** Sản phẩm hoa. */
@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    @Column(name = "product_name", nullable = false, columnDefinition = "NVARCHAR(200)")
    private String productName;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(nullable = false)
    private Double price;

    private Integer stock;
    private String image;
    private Integer discount; // phần trăm giảm giá, 0 - 100
    private Integer sold;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    /** Giá sau giảm = giá gốc * (100 - phần trăm giảm) / 100. */
    public double getFinalPrice() {
        int percent = discount == null ? 0 : discount;
        return price * (100 - percent) / 100;
    }
}
