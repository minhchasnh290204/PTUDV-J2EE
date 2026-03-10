package fit.hutech.Minh.Chanh.controllers;

import fit.hutech.Minh.Chanh.daos.Item;
import fit.hutech.Minh.Chanh.entities.Book;
import fit.hutech.Minh.Chanh.services.BookService;
import fit.hutech.Minh.Chanh.services.CategoryService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
        private final BookService bookService;
        private final CategoryService categoryService;
        private final fit.hutech.Minh.Chanh.services.CartService cartService;

        // Max file size: 2MB
        private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;
        private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};
        private static final String UPLOAD_DIRECTORY = "uploads";

        // Helper method to validate image file
        private boolean isValidImageFile(MultipartFile file) {
                if (file.getSize() > MAX_FILE_SIZE) {
                        return false;
                }
                String contentType = file.getContentType();
                for (String type : ALLOWED_IMAGE_TYPES) {
                        if (type.equals(contentType)) {
                                return true;
                        }
                }
                return false;
        }

        // Helper method to get file size in MB
        private static String getFileSizeInMB(long bytes) {
                return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        }

        // Helper method to save image file
        private String saveImageFile(MultipartFile imageFile) throws IOException {
                // Create uploads directory if not exists
                Path uploadPath = Paths.get(UPLOAD_DIRECTORY);
                if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                }

                // Generate unique filename
                String originalFilename = imageFile.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String filename = UUID.randomUUID().toString() + fileExtension;

                // Save file
                Path filePath = uploadPath.resolve(filename);
                Files.write(filePath, imageFile.getBytes());

                // Return relative path for storage in DB
                return "/uploads/" + filename;
        }

        // --- READ (Xem danh sách) ---
        @GetMapping
        public String showAllBooks(
                        @NotNull Model model,
                        @RequestParam(defaultValue = "0") Integer pageNo,
                        @RequestParam(defaultValue = "20") Integer pageSize,
                        @RequestParam(defaultValue = "id") String sortBy) {
                model.addAttribute("books", bookService.getAllBooks(pageNo,
                                pageSize, sortBy));
                model.addAttribute("currentPage", pageNo);
                model.addAttribute("categories", categoryService.getAllCategories());
                model.addAttribute("totalPages",
                                bookService.getAllBooks(pageNo, pageSize, sortBy).size() / pageSize);
                return "book/list";
        }

        // --- CREATE (Thêm mới) ---
        @GetMapping("/add")
        public String addBookForm(Model model) {
                model.addAttribute("book", new Book());
                model.addAttribute("categories", categoryService.getAllCategories()); // Để chọn danh mục
                return "book/add";
        }

        @PostMapping("/add")
        public String addBook(
                        @Valid @ModelAttribute("book") Book book,
                        @NotNull BindingResult bindingResult,
                        @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                        Model model) {
                if (bindingResult.hasErrors()) {
                        var errors = bindingResult.getAllErrors()
                                        .stream()
                                        .map(DefaultMessageSourceResolvable::getDefaultMessage)
                                        .toArray(String[]::new);
                        model.addAttribute("errors", errors);
                        model.addAttribute("categories",
                                        categoryService.getAllCategories());
                        return "book/add";
                }
                // Handle image upload
                if (imageFile != null && !imageFile.isEmpty()) {
                        // Validate image file
                        if (!isValidImageFile(imageFile)) {
                                String errorMsg = "Invalid image file! ";
                                if (imageFile.getSize() > MAX_FILE_SIZE) {
                                        errorMsg += "File size is " + getFileSizeInMB(imageFile.getSize()) 
                                                + " (max 2MB allowed).";
                                } else {
                                        errorMsg += "Allowed formats: JPG, PNG, GIF, WebP.";
                                }
                                model.addAttribute("errors", new String[] { errorMsg });
                                model.addAttribute("categories", categoryService.getAllCategories());
                                return "book/add";
                        }

                        try {
                                String imagePath = saveImageFile(imageFile);
                                book.setImage(imagePath);
                        } catch (IOException e) {
                                model.addAttribute("errors", new String[] { "Failed to upload image: " + e.getMessage() });
                                model.addAttribute("categories", categoryService.getAllCategories());
                                return "book/add";
                        }
                }
                bookService.addBook(book);
                return "redirect:/books";
        }

        // --- UPDATE (Sửa) ---
        @GetMapping("/edit/{id}")
        public String editBookForm(@NotNull Model model, @PathVariable long id) {
                var book = java.util.Optional.ofNullable(bookService.getBookById(id));

                model.addAttribute("book", book.orElseThrow(() -> new IllegalArgumentException("Book not found")));
                model.addAttribute("categories", categoryService.getAllCategories());

                return "book/edit";
        }

        @PostMapping("/edit")
        public String editBook(@Valid @ModelAttribute("book") Book book,
                        @NotNull BindingResult bindingResult,
                        @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                        Model model) {
                if (bindingResult.hasErrors()) {
                        var errors = bindingResult.getAllErrors()
                                        .stream()
                                        .map(DefaultMessageSourceResolvable::getDefaultMessage)
                                        .toArray(String[]::new);
                        model.addAttribute("errors", errors);
                        model.addAttribute("categories",
                                        categoryService.getAllCategories());
                        return "book/edit";
                }
                // Handle image upload
                if (imageFile != null && !imageFile.isEmpty()) {
                        // Validate image file
                        if (!isValidImageFile(imageFile)) {
                                String errorMsg = "Invalid image file! ";
                                if (imageFile.getSize() > MAX_FILE_SIZE) {
                                        errorMsg += "File size is " + getFileSizeInMB(imageFile.getSize()) 
                                                + " (max 2MB allowed).";
                                } else {
                                        errorMsg += "Allowed formats: JPG, PNG, GIF, WebP.";
                                }
                                model.addAttribute("errors", new String[] { errorMsg });
                                model.addAttribute("categories", categoryService.getAllCategories());
                                return "book/edit";
                        }

                        try {
                                String imagePath = saveImageFile(imageFile);
                                book.setImage(imagePath);
                        } catch (IOException e) {
                                model.addAttribute("errors", new String[] { "Failed to upload image: " + e.getMessage() });
                                model.addAttribute("categories", categoryService.getAllCategories());
                                return "book/edit";
                        }
                }
                bookService.updateBook(book);
                return "redirect:/books";
        }

        // --- DELETE (Xóa) ---
        @GetMapping("/delete/{id}")
        public String deleteBook(@PathVariable long id) {
                Book book = bookService.getBookById(id);

                if (book != null) {
                        bookService.deleteBook(id);
                } else {
                        throw new IllegalArgumentException("Book not found");
                }

                return "redirect:/books";
        }
        // --- ADD TO CART ---

        @PostMapping("/add-to-cart")
        public String addToCart(HttpSession session,
                        @RequestParam long id,
                        @RequestParam String name,
                        @RequestParam double price,
                        @RequestParam(defaultValue = "1") int quantity) {
                var cart = cartService.getCart(session);
                cart.addItems(new Item(id, name, price, quantity));
                cartService.updateCart(session, cart);
                return "redirect:/books";
        }

        // --- SEARCH (Tìm kiếm sách) ---

        @GetMapping("/search")
        public String searchBook(
                        @NotNull Model model,
                        @RequestParam String keyword,
                        @RequestParam(defaultValue = "0") Integer pageNo,
                        @RequestParam(defaultValue = "20") Integer pageSize,
                        @RequestParam(defaultValue = "id") String sortBy) {
                model.addAttribute("books", bookService.searchBook(keyword));
                model.addAttribute("currentPage", pageNo);
                model.addAttribute("totalPages",
                                bookService
                                                .getAllBooks(pageNo, pageSize, sortBy)
                                                .size() / pageSize);
                model.addAttribute("categories",
                                categoryService.getAllCategories());
                return "book/list";
        }
}