package fit.hutech.Minh.Chanh.repositories;

import fit.hutech.Minh.Chanh.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICategoryRepository extends
                JpaRepository<Category, Long> {
}