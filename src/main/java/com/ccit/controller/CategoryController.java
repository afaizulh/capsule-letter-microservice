package com.ccit.controller;

import com.ccit.model.Category;
import com.ccit.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @PostMapping
    public Category createCategory(@RequestBody Category req) {
        if (req.getName() == null || req.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nama kategori wajib diisi");
        }
        String slug = req.getName().toLowerCase().trim().replaceAll("[^a-z0-9]+", "-");
        if (categoryRepository.existsBySlug(slug)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategori sudah ada");
        }
        req.setSlug(slug);
        return categoryRepository.save(req);
    }

    @PutMapping("/{id}")
    public Category updateCategory(@PathVariable Long id, @RequestBody Category req) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategori tidak ditemukan"));

        if (req.getName() == null || req.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nama kategori wajib diisi");
        }
        String slug = req.getName().toLowerCase().trim().replaceAll("[^a-z0-9]+", "-");
        if (!slug.equals(category.getSlug()) && categoryRepository.existsBySlug(slug)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategori sudah ada");
        }
        category.setName(req.getName());
        category.setSlug(slug);
        return categoryRepository.save(category);
    }

    // Hapus kategori
    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategori tidak ditemukan");
        }
        categoryRepository.deleteById(id);
        return Map.of("message", "Kategori berhasil dihapus");
    }
}