package org.example.flowershop.entity;
import java.util.*;
import jakarta.persistence.*;
import lombok.*;
/** Tài khoản khách và quản trị. */
@Entity @Table(name = "accounts") @Getter @Setter @NoArgsConstructor
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(unique = true, nullable = false) private String username;
    private String password; // đã băm BCrypt
    @Column(columnDefinition = "NVARCHAR(500)") private String fullName;
    private String phone;
    @Column(columnDefinition = "NVARCHAR(500)") private String address;
    private boolean admin;
}
