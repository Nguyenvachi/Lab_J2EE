package fit.hutech.spring.Nhom3_NguyenChiThanh.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.SessionScope;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.CartItem;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Invoice;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.ItemInvoice;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.BookRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.InvoiceRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.ItemInvoiceRepository;

@Service
@SessionScope
public class CartService {

    private final List<CartItem> cartItems = new ArrayList<>();
    private final BookRepository bookRepository;
    private final InvoiceRepository invoiceRepository;
    private final ItemInvoiceRepository itemInvoiceRepository;

    public CartService(
            BookRepository bookRepository,
            InvoiceRepository invoiceRepository,
            ItemInvoiceRepository itemInvoiceRepository) {
        this.bookRepository = bookRepository;
        this.invoiceRepository = invoiceRepository;
        this.itemInvoiceRepository = itemInvoiceRepository;
    }

    public void addToCart(Long bookId) {
        var bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isEmpty()) {
            return;
        }

        var book = bookOpt.get();

        for (CartItem item : cartItems) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }

        Double price = book.getPrice();
        if (price == null) {
            price = 0.0;
        }

        cartItems.add(new CartItem(book.getId(), book.getTitle(), price, 1));
    }

    public void updateCart(Long bookId, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    public void removeFromCart(Long bookId) {
        cartItems.removeIf(item -> item.getBookId().equals(bookId));
    }

    public void clearCart() {
        cartItems.clear();
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public double getTotalAmount() {
        return cartItems.stream()
                .mapToDouble(item -> {
                    double price = item.getPrice() == null ? 0.0 : item.getPrice();
                    return price * item.getQuantity();
                })
                .sum();
    }

    @Transactional
    public void saveCart(Invoice invoice) {
        if (cartItems.isEmpty()) {
            return;
        }

        invoice.setInvoiceDate(new Date());
        invoice.setTotalAmount(getTotalAmount());
        Invoice savedInvoice = invoiceRepository.save(invoice);

        for (CartItem item : cartItems) {
            var bookOpt = bookRepository.findById(item.getBookId());
            if (bookOpt.isEmpty()) {
                continue;
            }

            ItemInvoice detail = new ItemInvoice();
            detail.setInvoice(savedInvoice);
            detail.setBook(bookOpt.get());
            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getPrice());
            itemInvoiceRepository.save(detail);
        }

        clearCart();
    }
}
