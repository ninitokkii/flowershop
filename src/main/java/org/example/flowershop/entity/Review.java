package org.example.flowershop.entity;
import java.util.*;
import jakarta.persistence.*;
import lombok.*;
/** Đánh giá sản phẩm. */
@Entity @Table(name = "reviews") @Getter @Setter @NoArgsConstructor
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    private Integer productId;
    @Column(columnDefinition = "NVARCHAR(500)") private String author;
    private int rating;
    @Column(columnDefinition = "NVARCHAR(500)") private String comment;
}
