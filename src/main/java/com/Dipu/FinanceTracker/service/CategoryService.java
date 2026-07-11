package com.Dipu.FinanceTracker.service;

import com.Dipu.FinanceTracker.dto.CategoryDTO;
import com.Dipu.FinanceTracker.entity.CategoryEntity;
import com.Dipu.FinanceTracker.entity.ProfileEntity;
import com.Dipu.FinanceTracker.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;

    public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        if(categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), currentProfile.getId())) {
            throw new RuntimeException("Category with the name already exits");
        }
        CategoryEntity entity = toEntity(categoryDTO, currentProfile);
        entity = categoryRepository.save(entity);
        return toDTO(entity);
    }

    // get category current user
    public List<CategoryDTO> getCategoriesForCurrentUser() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<CategoryEntity> categories = categoryRepository.findByProfileId(currentProfile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    // get categories by type
    public List<CategoryDTO> getCategoriesByTypeCurrentUser(String type) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<CategoryEntity> byTypeAndProfileId = categoryRepository.findByTypeAndProfile_Id(type, currentProfile.getId());
        return byTypeAndProfileId.stream().map(this::toDTO).toList();
    }

    // update category
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO dto) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        CategoryEntity existingCategory = categoryRepository.findByIdAndProfile_Id(categoryId, currentProfile.getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        existingCategory.setName(dto.getName());
        existingCategory.setIcon(dto.getIcon());
        existingCategory = categoryRepository.save(existingCategory);
        return toDTO(existingCategory);
    }

    private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profile) {
        return CategoryEntity
                .builder()
                .id(categoryDTO.getId())
                .name(categoryDTO.getName())
                .icon(categoryDTO.getIcon())
                .type(categoryDTO.getType())
                .profile(profile)
                .build();
    }

    private CategoryDTO toDTO(CategoryEntity categoryEntity) {
        return CategoryDTO
                .builder()
                .id(categoryEntity.getId())
                .name(categoryEntity.getName())
                .icon(categoryEntity.getIcon())
                .type(categoryEntity.getType())
                .profileId(categoryEntity.getProfile() != null ? categoryEntity.getProfile().getId() : null)
                .createdAt(categoryEntity.getCreatedAt())
                .updatedAt(categoryEntity.getUpdatedAt())
                .build();
    }

}
