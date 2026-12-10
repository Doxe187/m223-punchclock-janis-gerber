package ch.zli.m223.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import ch.zli.m223.model.Category;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;

@ApplicationScoped
public class CategoryService {
    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private EntryRepository entryRepository;

    @Transactional
    public Category createCategory(Category category) {
        categoryRepository.persist(category);
        return category;
    }

    public List<Category> findAll() {
        return categoryRepository.listAll();
    }

    @Transactional
    public void deleteCategory(Long id) {
        entryRepository.update("category = null where category.id = ?1", id);
        categoryRepository.deleteById(id);
    }

    @Transactional
    public Category updateCategory(Long id, Category changes) {
        Category category = categoryRepository.findById(id);
        if (category == null) {
            throw new NotFoundException();
        }
        if (changes.getTitel() != null) {
            category.setTitel(changes.getTitel());
        }
        return category;
    }
}
