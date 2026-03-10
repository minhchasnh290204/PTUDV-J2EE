package fit.hutech.Minh.Chanh.controllers;

import fit.hutech.Minh.Chanh.entities.User;
import fit.hutech.Minh.Chanh.repositories.IInvoiceRepository;
import fit.hutech.Minh.Chanh.repositories.IUserRepository;
import fit.hutech.Minh.Chanh.services.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final IInvoiceRepository invoiceRepository;
    private final IUserRepository userRepository;

    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    @GetMapping("/register")
    public String register(@NotNull Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
            @NotNull BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            return "user/register";
        }

        try {
            userService.save(user);
            userService.setDefaultRole(user.getUsername());
            return "redirect:/login";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute("errors", new String[] { "Tài khoản, Email hoặc Số điện thoại đã tồn tại!" });

            return "user/register";
        }
    }

    @GetMapping("/purchase-history")
    public String purchaseHistory(@NotNull Model model) {
        // Get current logged-in user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Find user by username
        var optionalUser = userRepository.findByUsername(username);
        
        if (optionalUser.isEmpty()) {
            model.addAttribute("errors", new String[] { "User not found" });
            return "redirect:/login";
        }
        
        User user = optionalUser.get();

        // Get user's invoices
        var invoices = invoiceRepository.findByUser(user);
        model.addAttribute("invoices", invoices);
        model.addAttribute("user", user);

        return "user/purchase-history";
    }
}