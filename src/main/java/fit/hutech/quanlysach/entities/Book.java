package fit.hutech.quanlysach.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    @NotBlank(message = "Tên sách không được để trống")
    @Size(max = 100, message = "Tên sách không được vượt quá 100 ký tự")
    private String title;

    @Column(name = "author")
    @NotBlank(message = "Tác giả không được để trống")
    private String author;

    @Column(name = "price")
    @NotNull(message = "Giá tiền không được để trống")
    @Min(value = 0, message = "Giá tiền không thể là số âm")
    private Double price;

    @Column(name = "category")
    @NotBlank(message = "Thể loại không được để trống")
    private String category;

    @Column(name = "image_url", columnDefinition = "LONGTEXT")
    private String imageUrl;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    @ToString.Exclude
    private java.util.List<ItemInvoice> itemInvoices = new java.util.ArrayList<>();
}