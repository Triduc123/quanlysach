package fit.hutech.quanlysach.services;

import fit.hutech.quanlysach.entities.Book;
import fit.hutech.quanlysach.repository.IBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {


    private final IBookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    public void updateBook(Book book) {
        bookRepository.save(book);
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return bookRepository.findByTitleContainingIgnoreCase(keyword); // Nếu có từ khóa thì tìm kiếm
        }
        return bookRepository.findAll(); // Nếu không có từ khóa thì lấy tất cả
    }
    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category);
    }
    public Page<Book> getAllBooksPaginated(int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
        return bookRepository.findAll(pageable);
    }

    public Page<Book> searchBooksPaginated(String keyword, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
        return bookRepository.searchBooks(keyword, pageable);
    }

    public Page<Book> getBooksByCategoryPaginated(String category, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
        return bookRepository.findByCategory(category, pageable);
    }
}