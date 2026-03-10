package fit.hutech.Minh.Chanh.controllers;

import fit.hutech.Minh.Chanh.services.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public String showCart(HttpSession session, @NotNull Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        return "book/cart";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable Long id) {
        var cart = cartService.getCart(session);
        cart.removeItem(id); // Kiểm tra lại tên hàm trong Cart.java (removeItem hay removeItems)
        return "redirect:/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session,
            @PathVariable Long id,
            @PathVariable int quantity) {
        var cart = cartService.getCart(session);
        cart.updateItem(id, quantity); // SỬA LỖI: Tên hàm phải khớp với class Cart.java
        return "redirect:/cart"; // SỬA LỖI: Phải redirect để nạp lại dữ liệu
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart"; // Đã xóa khoảng trắng thừa
    }

    @GetMapping("/checkout")
public String checkout(HttpSession session, Model model) {

    var cart = cartService.getCart(session);

    if (cart == null || cart.getCartItems().isEmpty()) {
        return "redirect:/cart";
    }

    double totalPrice = cartService.getSumPrice(session);

    cartService.saveCart(session);
    cartService.removeCart(session);

    model.addAttribute("totalPrice", totalPrice);
    model.addAttribute("orderId", System.currentTimeMillis());
    model.addAttribute("time", java.time.LocalDateTime.now());

    return "book/checkout-success";
}


}