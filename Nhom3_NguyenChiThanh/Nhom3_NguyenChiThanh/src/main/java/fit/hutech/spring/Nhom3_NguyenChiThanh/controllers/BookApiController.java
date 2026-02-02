package fit.hutech.spring.Nhom3_NguyenChiThanh.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Book;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Category;
import fit.hutech.spring.Nhom3_NguyenChiThanh.services.BookService;
import fit.hutech.spring.Nhom3_NguyenChiThanh.services.CategoryService;
import fit.hutech.spring.Nhom3_NguyenChiThanh.viewmodels.BookDto;

@RestController
@RequestMapping("/api/v1/books")
@CrossOrigin(origins = "*")
public class BookApiController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public BookApiController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<BookDto> getAllBooks() {
        return bookService.getAllBooks().stream().map(this::toDto).toList();
    }

    @PostMapping
    public ResponseEntity<?> createBook(@RequestBody BookDto bookDto) {
        if (bookDto.getCategoryId() == null) {
            return ResponseEntity.badRequest().body("categoryId is required");
        }

        Category category = categoryService.getCategoryById(bookDto.getCategoryId());
        if (category == null) {
            return ResponseEntity.badRequest().body("Invalid categoryId: " + bookDto.getCategoryId());
        }

        Book book = new Book();
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setPrice(bookDto.getPrice());
        book.setCategory(category);

        bookService.addBook(book);

        return ResponseEntity.ok(toDto(book));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @RequestBody BookDto bookDto) {
        var existing = bookService.getBookById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Book book = new Book();
        book.setId(id);
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setPrice(bookDto.getPrice());

        if (bookDto.getCategoryId() != null) {
            Category category = categoryService.getCategoryById(bookDto.getCategoryId());
            if (category == null) {
                return ResponseEntity.badRequest().body("Invalid categoryId: " + bookDto.getCategoryId());
            }
            book.setCategory(category);
        } else {
            book.setCategory(existing.get().getCategory());
        }

        bookService.updateBook(book);

        return bookService.getBookById(id)
                .<ResponseEntity<?>>map(updated -> ResponseEntity.ok(toDto(updated)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        var existing = bookService.getBookById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        bookService.deleteBookById(id);
        return ResponseEntity.ok().build();
    }

    private BookDto toDto(Book book) {
        String categoryName = null;
        Long categoryId = null;
        if (book.getCategory() != null) {
            categoryName = book.getCategory().getName();
            categoryId = book.getCategory().getId();
        }

        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                categoryName,
                categoryId);
    }
}
