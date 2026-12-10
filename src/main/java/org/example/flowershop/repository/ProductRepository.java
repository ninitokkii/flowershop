package org.example.flowershop.repository;
import java.util.*;
import org.example.flowershop.entity.*;
import org.springframework.data.jpa.repository.*;
public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findByCategory_CategoryId(Integer categoryId);
    List<Product> findByProductNameContainingIgnoreCase(String keyword);
    /** Trừ kho một cách an toàn; số âm nghĩa là hoàn kho. */
    @Modifying @Query("update Product p set p.stock = p.stock - ?2, p.sold = p.sold + ?2 where p.productId = ?1 and p.stock >= ?2")
    int take(Integer id, int quantity);
}
