package org.example.flowershop.entity;

import jakarta.persistence.*;
import lombok.*;

/** Danh mục hoa. */
@Entity
@Table(name = "categories")
@Getter @Setter @NoArgsConstructor
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "category_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String categoryName;

    public Category(String categoryName) {
        this.categoryName = categoryName;
    }
}
