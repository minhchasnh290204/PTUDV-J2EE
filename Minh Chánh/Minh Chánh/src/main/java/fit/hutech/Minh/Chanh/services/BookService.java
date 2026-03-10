package fit.hutech.Minh.Chanh.services;

import fit.hutech.Minh.Chanh.entities.Book;
import fit.hutech.Minh.Chanh.repositories.IBookRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
public class BookService {
    private final IBookRepository bookRepository;

    public List<Book> getAllBooks(Integer pageNo,
            Integer pageSize,
            String sortBy) {
        return bookRepository.findAllBooks(pageNo, pageSize, sortBy);
    }

    // 1. Lấy sách theo ID (dùng cho Edit)
    public Book getBookById(Long id) {
        Optional<Book> optionalBook = bookRepository.findById(id);
        return optionalBook.orElse(null);
    }

    // 2. Thêm mới sách
    public void addBook(Book book) {
        bookRepository.save(book);
    }

    // 3. Cập nhật sách
    public void updateBook(@NotNull Book book) {
        Book existingBook = bookRepository.findById(book.getId()).orElse(null);
        Objects.requireNonNull(existingBook).setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPrice(book.getPrice());
        existingBook.setCategory(book.getCategory());
        if (book.getImage() != null && !book.getImage().isEmpty()) {
            existingBook.setImage(book.getImage());
        }
        bookRepository.save(existingBook);
    }

    // 4. Xóa sách
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    // 5. Tìm kiếm sách theo từ khóa
    public List<Book> searchBook(String keyword) {
        return bookRepository.searchBook(keyword);
    }
}