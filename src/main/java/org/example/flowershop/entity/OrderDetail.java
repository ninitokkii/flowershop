package org.example.flowershop.entity;
import java.util.*;
import jakarta.persistence.*;
import lombok.*;
/** Một dòng của đơn hàng. */
@Entity @Table(name = "order_details") @Getter @Setter @NoArgsConstructor
public class OrderDetail {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    private Integer productId;
    @Column(columnDefinition = "NVARCHAR(500)") private String productName;
    private int quantity;
    private double price;
}
