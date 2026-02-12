package org.ego.smartlibrarysystem.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private LocalDate publishDate;
    private String category;

    // 状态: available, borrowed, maintenance, lost
    private String status;

    @Column(length = 2048) // 增加长度以支持长URL
    private String coverUrl;

    private String location;

    @Column(length = 2000) // 增加简介长度
    private String description;
}