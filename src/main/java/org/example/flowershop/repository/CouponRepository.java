package org.example.flowershop.repository;
import java.util.*;
import org.example.flowershop.entity.*;
import org.springframework.data.jpa.repository.*;
public interface CouponRepository extends JpaRepository<Coupon, String> {
    @Modifying @Query("update Coupon c set c.quantity = c.quantity - 1 where c.code = ?1 and c.quantity > 0")
    int use(String code);
}
