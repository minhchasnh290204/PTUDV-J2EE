package fit.hutech.Minh.Chanh.services;

import fit.hutech.Minh.Chanh.entities.Category;
import fit.hutech.Minh.Chanh.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ICategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public void saveCategory(Category category) {
        categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        var opt = categoryRepository.findById(id);
        if (opt.isPresent()) {
            var category = opt.get();
            if (category.getBooks() != null && !category.getBooks().isEmpty()) {
                throw new IllegalStateException("Category has associated books and cannot be deleted.");
            }
            categoryRepository.deleteById(id);
        }
    }
}