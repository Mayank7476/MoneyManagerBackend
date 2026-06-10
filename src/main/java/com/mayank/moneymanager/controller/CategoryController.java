package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.dto.CategoryDTO;
import com.mayank.moneymanager.service.CategoryService;
import java.util.List;
import lombok.Generated;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping({"/categories"})
public class CategoryController {
   private final CategoryService categoryService;

   @PostMapping
   public ResponseEntity<CategoryDTO> saveCategory(@RequestBody CategoryDTO categoryDTO) {
      CategoryDTO savedCategory = this.categoryService.saveCategory(categoryDTO);
      return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
   }

   @GetMapping
   public ResponseEntity<List<CategoryDTO>> getCategories() {
      List<CategoryDTO> categories = this.categoryService.getAllCategoriesForCurrentUser();
      return ResponseEntity.status(HttpStatus.OK).body(categories);
   }

   @GetMapping({"/{type}"})
   public ResponseEntity<List<CategoryDTO>> getCategoriesByTypeForCurrentUser(@PathVariable String type) {
      List<CategoryDTO> list = this.categoryService.getCategoriesByTypeForCurrentUser(type);
      return ResponseEntity.status(HttpStatus.OK).body(list);
   }

   @PutMapping({"/{categoryId}"})
   public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Long categoryId, @RequestBody CategoryDTO categoryDTO) {
      CategoryDTO updatedCategory = this.categoryService.updateCategory(categoryId, categoryDTO);
      return ResponseEntity.status(HttpStatus.OK).body(updatedCategory);
   }

}
