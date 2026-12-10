package org.example.flowershop.entity;
import java.util.*;
import jakarta.persistence.*;
import lombok.*;
/** Mã giảm giá. */
@Entity @Table(name = "coupons") @Getter @Setter @NoArgsConstructor
public class Coupon {
    @Id private String code;
    @Column(name = "discount_percent") private int percent;
    private int quantity;
}
