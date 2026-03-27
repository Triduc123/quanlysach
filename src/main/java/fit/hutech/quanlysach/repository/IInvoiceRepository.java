package fit.hutech.quanlysach.repository;

import fit.hutech.quanlysach.entities.Invoice;
import fit.hutech.quanlysach.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IInvoiceRepository extends JpaRepository<Invoice, Long> {
    // Khách hàng: Lấy danh sách hóa đơn của riêng họ
    List<Invoice> findByUserOrderByInvoiceDateDesc(User user);

    // Admin: Lấy tất cả hóa đơn của cả hệ thống
    List<Invoice> findAllByOrderByInvoiceDateDesc();
}