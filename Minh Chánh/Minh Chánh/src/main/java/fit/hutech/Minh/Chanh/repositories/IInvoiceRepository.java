package fit.hutech.Minh.Chanh.repositories;

import fit.hutech.Minh.Chanh.entities.Invoice;
import fit.hutech.Minh.Chanh.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IInvoiceRepository extends JpaRepository<Invoice, Long> {
    @Query("SELECT i FROM Invoice i WHERE i.user = :user ORDER BY i.invoiceDate DESC")
    List<Invoice> findByUser(@Param("user") User user);
}