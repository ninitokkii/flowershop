package org.example.flowershop.repository;
import java.util.*;
import org.example.flowershop.entity.*;
import org.springframework.data.jpa.repository.*;
public interface ShopOrderRepository extends JpaRepository<ShopOrder, Integer> {
    List<ShopOrder> findByAccountIdOrderByIdDesc(Integer accountId);
    boolean existsByAccountIdAndStatusAndItems_ProductId(Integer accountId, String status, Integer productId);
    @Modifying @Query("update ShopOrder o set o.status = ?3 where o.id = ?1 and o.status = ?2")
    int move(Integer id, String from, String to);
}
