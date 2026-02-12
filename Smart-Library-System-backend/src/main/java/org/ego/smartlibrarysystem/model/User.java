package org.ego.smartlibrarysystem.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;
    private String password;
    private String name;

    // 角色: admin, reader
    private String role;

    // 状态: active, frozen
    private String status;

    private String contact;

    @Column(length = 2048)
    private String avatar; // 新增头像链接

    private LocalDate joinedDate;
}