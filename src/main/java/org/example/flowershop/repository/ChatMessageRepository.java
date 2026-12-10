package org.example.flowershop.repository;
import java.util.*;
import org.example.flowershop.entity.*;
import org.springframework.data.jpa.repository.*;
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {
    List<ChatMessage> findByCustomerIdOrderById(Integer customerId);
}
