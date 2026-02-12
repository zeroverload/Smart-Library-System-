package org.ego.smartlibrarysystem.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long bookId;
    private Integer rating; // 1-5

    @Column(length = 1000)
    private String content;

    private LocalDate date;

    // 非数据库持久化字段，用于返回给前端显示用户名
    @Transient
    private String userName;
}
