package fit.hutech.spring.Nhom3_NguyenChiThanh.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Book;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.BookRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.CategoryRepository;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookService(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    // Lấy tất cả sách
    public List<Book> getAllBooks() {
        return bookRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllBooks();
        }
        return bookRepository.searchBooks(keyword.trim());
    }

    // Lấy sách theo ID
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    // Thêm sách mới
    public void addBook(Book book) {
        attachCategoryReference(book);
        bookRepository.save(book);
    }

    // Cập nhật sách
    public void updateBook(Book book) {
        if (book.getId() == null) {
            return;
        }

        var existing = bookRepository.findById(book.getId());
        if (existing.isEmpty()) {
            return;
        }

        Book bookUpdate = existing.get();
        bookUpdate.setTitle(book.getTitle());
        bookUpdate.setAuthor(book.getAuthor());
        bookUpdate.setPrice(book.getPrice());
        bookUpdate.setCategory(book.getCategory());
        attachCategoryReference(bookUpdate);
        bookRepository.save(bookUpdate);
    }

    // Xóa sách
    public void deleteBookById(Long id) {
        bookRepository.deleteById(id);
    }

    private void attachCategoryReference(Book book) {
        if (book.getCategory() == null || book.getCategory().getId() == null) {
            return;
        }
        book.setCategory(categoryRepository.getReferenceById(book.getCategory().getId()));
    }
}
