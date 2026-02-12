package org.ego.smartlibrarysystem.repository;

import org.ego.smartlibrarysystem.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
