package fit.hutech.quanlysach.controllers;

import fit.hutech.quanlysach.entities.Book;
import fit.hutech.quanlysach.services.BookService;
import fit.hutech.quanlysach.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BookService bookService;

    @GetMapping
    public String showCart(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());

        return "cart/cart";
    }

    @PostMapping("/add/{id}")
    @ResponseBody
    public ResponseEntity<Integer> addToCart(@PathVariable("id") Long id) {
        Book book = bookService.getBookById(id);
        if (book != null) {
            cartService.addToCart(book);
        }
        return ResponseEntity.ok(cartService.getTotalItems());
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable("id") Long id) {
        cartService.removeFromCart(id);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }

    // TÔI ĐÃ ĐỔI THÀNH @GetMapping ĐỂ TRÌNH DUYỆT ĐỌC ĐƯỢC NHÉ 👇
    @GetMapping("/checkout")
    public String processCheckout(Principal principal) {
        if (principal != null) {
            // LƯU ĐƠN HÀNG THẬT VÀO DATABASE!
            cartService.saveCartToDatabase(principal.getName());
        }
        return "cart/checkout";
    }
    @GetMapping("/inc/{id}")
    public String increaseQuantity(@PathVariable("id") Long id) {
        cartService.increaseQuantity(id);
        return "redirect:/cart";
    }

    @GetMapping("/dec/{id}")
    public String decreaseQuantity(@PathVariable("id") Long id) {
        cartService.decreaseQuantity(id);
        return "redirect:/cart";
    }
}