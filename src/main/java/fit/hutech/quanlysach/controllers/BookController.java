package fit.hutech.quanlysach.controllers;

import fit.hutech.quanlysach.entities.Book;
import fit.hutech.quanlysach.services.BookService;
import fit.hutech.quanlysach.services.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Base64;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CartService cartService;

    @GetMapping
    public String showAllBooks(Model model,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "category", required = false) String category,
                               @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
                               Principal principal) {

        int pageSize = 8; // MỘT TRANG HIỂN THỊ TỐI ĐA 8 CUỐN SÁCH
        Page<Book> page;

        // KIỂM TRA ĐIỀU KIỆN LỌC ĐỂ PHÂN TRANG TƯƠNG ỨNG
        if (category != null && !category.isEmpty()) {
            page = bookService.getBooksByCategoryPaginated(category, pageNo, pageSize);
        } else if (keyword != null && !keyword.isEmpty()) {
            page = bookService.searchBooksPaginated(keyword, pageNo, pageSize);
        } else {
            page = bookService.getAllBooksPaginated(pageNo, pageSize);
        }

        // Đẩy dữ liệu ra giao diện
        model.addAttribute("books", page.getContent()); // Lấy danh sách sách của trang hiện tại
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        model.addAttribute("keyword", keyword);
        model.addAttribute("currentCategory", category);
        model.addAttribute("totalCartItems", cartService.getTotalItems());

        // BẮT TRỰC TIẾP NGƯỜI DÙNG TỪ BACKEND ĐỂ ÉP GIAO DIỆN HIỂN THỊ
        if (principal != null) {
            model.addAttribute("username", principal.getName());

            // Kiểm tra xem tài khoản này có quyền ADMIN không
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
            model.addAttribute("isAdmin", isAdmin);
        }

        return "book/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        return "book/add";
    }

    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") Book book, BindingResult bindingResult,
                          @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        if (bindingResult.hasErrors()) return "book/add";
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String base64Image = Base64.getEncoder().encodeToString(imageFile.getBytes());
                book.setImageUrl("data:" + imageFile.getContentType() + ";base64," + base64Image);
            } catch (Exception e) { e.printStackTrace(); }
        }
        bookService.addBook(book);
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.getBookById(id);
        if (book != null) {
            model.addAttribute("book", book);
            return "book/edit";
        }
        return "redirect:/books";
    }

    @PostMapping("/edit")
    public String updateBook(@Valid @ModelAttribute("book") Book book, BindingResult bindingResult,
                             @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        if (bindingResult.hasErrors()) return "book/edit";
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String base64Image = Base64.getEncoder().encodeToString(imageFile.getBytes());
                book.setImageUrl("data:" + imageFile.getContentType() + ";base64," + base64Image);
            } catch (Exception e) { e.printStackTrace(); }
        }
        bookService.updateBook(book);
        return "redirect:/books";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable("id") Long id) {
        bookService.deleteBook(id);
        return "redirect:/books";
    }

    @GetMapping("/detail/{id}")
    public String showBookDetail(@PathVariable("id") Long id, Model model, Principal principal) {
        Book book = bookService.getBookById(id);
        if (book == null) return "redirect:/books";

        model.addAttribute("book", book);
        model.addAttribute("totalCartItems", cartService.getTotalItems());

        // Gửi thông tin user để hiện header đồng bộ
        if (principal != null) {
            model.addAttribute("username", principal.getName());
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
            model.addAttribute("isAdmin", isAdmin);
        }
        return "book/detail";
    }
}