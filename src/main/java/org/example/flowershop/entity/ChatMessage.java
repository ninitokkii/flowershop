package org.example.flowershop.entity;
import java.util.*;
import jakarta.persistence.*;
import lombok.*;
/** Tin nhắn giữa khách và quản trị. */
@Entity @Table(name = "chat_messages") @Getter @Setter @NoArgsConstructor
public class ChatMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    private Integer customerId;
    private boolean fromAdmin;
    @Column(columnDefinition = "NVARCHAR(500)") private String content;
}
