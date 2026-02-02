package fit.hutech.spring.Nhom3_NguyenChiThanh.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String keyword);

    @Query("SELECT b FROM Book b WHERE "
            + "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "ORDER BY b.id")
    List<Book> searchBooks(@Param("keyword") String keyword);
}
