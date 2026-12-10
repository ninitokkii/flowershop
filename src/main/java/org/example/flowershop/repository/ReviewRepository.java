package org.example.flowershop.repository;
import java.util.*;
import org.example.flowershop.entity.*;
import org.springframework.data.jpa.repository.*;
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByProductId(Integer productId);
}
