package fit.hutech.Minh.Chanh.repositories;

import fit.hutech.Minh.Chanh.entities.ItemInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IItemInvoiceRepository extends
                JpaRepository<ItemInvoice, Long> {
}