package com.mayank.moneymanager.service;

import com.mayank.moneymanager.dto.CategoryDTO;
import com.mayank.moneymanager.entity.CategoryEntity;
import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.repository.CategoryRepository;
import java.util.List;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
   private final ProfileService profileService;
   private final CategoryRepository categoryRepository;

   private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profile) {
      return CategoryEntity.builder().name(categoryDTO.getName()).icon(categoryDTO.getIcon()).profile(profile).type(categoryDTO.getType()).build();
   }

   private CategoryDTO toDTO(CategoryEntity entity) {
      return CategoryDTO.builder().id(entity.getId()).profileId(entity.getProfile() != null ? entity.getProfile().getId() : null).name(entity.getName()).icon(entity.getIcon()).createdAt(entity.getCreatedAt()).updatedAt(entity.getUpdatedAt()).type(entity.getType()).build();
   }

   public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      if (this.categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())) {
         throw new RuntimeException("Category already exists with this name");
      } else {
         CategoryEntity newCategory = this.toEntity(categoryDTO, profile);
         newCategory = (CategoryEntity)this.categoryRepository.save(newCategory);
         return this.toDTO(newCategory);
      }
   }

   public List<CategoryDTO> getAllCategoriesForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      List<CategoryEntity> categories = this.categoryRepository.findByProfileId(profile.getId());
      return categories.stream().map(this::toDTO).toList();
   }

   public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      List<CategoryEntity> entities = this.categoryRepository.findByTypeAndProfileId(type, profile.getId());
      return entities.stream().map(this::toDTO).toList();
   }

   public CategoryDTO updateCategory(Long categoryId, CategoryDTO dto) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      CategoryEntity existingCategory = (CategoryEntity)this.categoryRepository.findByIdAndProfileId(categoryId, profile.getId()).orElseThrow(() -> new RuntimeException("Category Not Found"));
      existingCategory.setName(dto.getName());
      existingCategory.setIcon(dto.getIcon());
      existingCategory = (CategoryEntity)this.categoryRepository.save(existingCategory);
      return this.toDTO(existingCategory);
   }

   @Generated
   public CategoryService(final ProfileService profileService, final CategoryRepository categoryRepository) {
      this.profileService = profileService;
      this.categoryRepository = categoryRepository;
   }
}
