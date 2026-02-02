package fit.hutech.spring.Nhom3_NguyenChiThanh.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}
