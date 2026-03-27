package fit.hutech.quanlysach.controllers;

import fit.hutech.quanlysach.entities.Invoice;
import fit.hutech.quanlysach.entities.User;
import fit.hutech.quanlysach.repository.IInvoiceRepository;
import fit.hutech.quanlysach.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final IInvoiceRepository invoiceRepository;
    private final IUserRepository userRepository;

    @GetMapping
    public String listOrders(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login"; // Chưa đăng nhập thì đuổi về trang login
        }

        // Lấy thông tin user đang đăng nhập
        User user = userRepository.findByUsername(principal.getName());

        // Kiểm tra quyền Admin
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));

        List<Invoice> invoices;
        if (isAdmin) {
            invoices = invoiceRepository.findAllByOrderByInvoiceDateDesc(); // Admin xem tất cả
        } else {
            invoices = invoiceRepository.findByUserOrderByInvoiceDateDesc(user); // User xem của mình
        }

        model.addAttribute("invoices", invoices);
        model.addAttribute("isAdmin", isAdmin);

        // Trả về giao diện (mình sẽ tạo ở bước 3)
        return "cart/order-history";
    }
}