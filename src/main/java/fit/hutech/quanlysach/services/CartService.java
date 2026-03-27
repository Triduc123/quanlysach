package fit.hutech.quanlysach.services;

import fit.hutech.quanlysach.entities.Book;
import fit.hutech.quanlysach.entities.Invoice;
import fit.hutech.quanlysach.entities.ItemInvoice;
import fit.hutech.quanlysach.models.CartItem;
import fit.hutech.quanlysach.repository.IInvoiceRepository;
import fit.hutech.quanlysach.repository.IItemInvoiceRepository;
import fit.hutech.quanlysach.repository.IBookRepository;
import fit.hutech.quanlysach.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@SessionScope
public class CartService {

    private List<CartItem> cartItems = new ArrayList<>();

    @Autowired
    private IInvoiceRepository invoiceRepository;

    @Autowired
    private IItemInvoiceRepository itemInvoiceRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IBookRepository bookRepository;

    // ===== CÁC HÀM XỬ LÝ GIỎ HÀNG CƠ BẢN =====
    public void addToCart(Book book) {
        // Kiểm tra xem sách có trong giỏ chưa
        for (CartItem item : cartItems) {
            // Đã đổi thành getBookId()
            if (item.getBookId().equals(book.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        // Nếu chưa có thì thêm mới
        CartItem newItem = new CartItem();
        // Đã đổi thành setBookId()
        newItem.setBookId(book.getId());
        newItem.setTitle(book.getTitle());
        newItem.setPrice(book.getPrice());
        newItem.setImageUrl(book.getImageUrl());
        newItem.setQuantity(1);
        cartItems.add(newItem);
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void removeFromCart(Long id) {
        // Đã đổi thành getBookId()
        cartItems.removeIf(item -> item.getBookId().equals(id));
    }

    public void clearCart() {
        cartItems.clear();
    }

    public int getTotalItems() {
        return cartItems.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public double getTotalPrice() {
        return cartItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }

    // ===== HÀM LƯU ĐƠN HÀNG THỰC SỰ VÀO DATABASE =====
    @Transactional
    public void saveCartToDatabase(String username) {
        if (cartItems.isEmpty()) return;

        // 1. Tìm người dùng đang mua hàng
        fit.hutech.quanlysach.entities.User user = userRepository.findByUsername(username);

        // 2. Tạo hóa đơn mới
        Invoice invoice = new Invoice();
        invoice.setInvoiceDate(new Date());
        invoice.setUser(user);

        // Tính tổng tiền
        double total = getTotalPrice();
        invoice.setTotal(total);

        // Lưu hóa đơn lấy ID trước
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // 3. Lưu chi tiết từng cuốn sách vào hóa đơn
        for (CartItem item : cartItems) {
            ItemInvoice itemInvoice = new ItemInvoice();
            itemInvoice.setQuantity(item.getQuantity());

            // Tìm sách thực tế trong Database (Đã đổi thành getBookId)
            Book book = bookRepository.findById(item.getBookId()).orElse(null);
            itemInvoice.setBook(book);
            itemInvoice.setInvoice(savedInvoice);

            itemInvoiceRepository.save(itemInvoice);
        }

        // 4. Mua xong thì xóa sạch giỏ hàng trên giao diện
        clearCart();
    }
    public void increaseQuantity(Long bookId) {
        for (CartItem item : cartItems) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
    }

    // Hàm Giảm số lượng
    public void decreaseQuantity(Long bookId) {
        for (CartItem item : cartItems) {
            if (item.getBookId().equals(bookId)) {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cartItems.remove(item); // Nếu = 1 mà trừ tiếp thì xóa luôn
                }
                return;
            }
        }
    }
}