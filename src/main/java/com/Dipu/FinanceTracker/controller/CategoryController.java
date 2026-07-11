package com.Dipu.FinanceTracker.controller;

import com.Dipu.FinanceTracker.dto.CategoryDTO;
import com.Dipu.FinanceTracker.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/saveCategories")
    public CategoryDTO saveCategory(@RequestBody CategoryDTO categoryDTO) {
         return categoryService.saveCategory(categoryDTO);
    }

    @GetMapping("/getCategories")
    public ResponseEntity<List<CategoryDTO>> categoriesCurrentUser() {
        List<CategoryDTO> categories = categoryService.getCategoriesForCurrentUser();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{type}")
    public ResponseEntity<List<CategoryDTO>> getByTypeAndProfile(@PathVariable String type) {
        List<CategoryDTO> categoriesByTypeCurrentUser = categoryService.getCategoriesByTypeCurrentUser(type);
        return ResponseEntity.ok(categoriesByTypeCurrentUser);
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Long categoryId, @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO updatedCategory = categoryService.updateCategory(categoryId, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }

}
