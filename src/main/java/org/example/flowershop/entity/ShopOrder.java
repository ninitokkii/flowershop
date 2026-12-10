package org.example.flowershop.entity;
import java.util.*;
import jakarta.persistence.*;
import lombok.*;
/** Đơn hàng. */
@Entity @Table(name = "orders") @Getter @Setter @NoArgsConstructor
public class ShopOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    private Integer accountId;
    @Column(columnDefinition = "NVARCHAR(500)") private String address;
    private String phone;
    private String payment;
    private String status = "PENDING"; // PENDING, SHIPPING, DONE, CANCELLED
    private double total;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER) @JoinColumn(name = "order_id")
    private List<OrderDetail> items = new ArrayList<>();
}
