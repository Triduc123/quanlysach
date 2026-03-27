package fit.hutech.quanlysach.repository;

import fit.hutech.quanlysach.entities.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IBookRepository extends JpaRepository<Book, Long> {


    List<Book> findByCategory(String category);
    List<Book> findByTitleContainingIgnoreCase(String keyword);



    //Lọc danh mục có kèm Phân trang
    Page<Book> findByCategory(String category, Pageable pageable);

    //Tìm kiếm
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);
}