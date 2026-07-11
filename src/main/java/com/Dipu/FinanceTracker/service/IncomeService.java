package com.Dipu.FinanceTracker.service;

import com.Dipu.FinanceTracker.dto.ExpenseDTO;
import com.Dipu.FinanceTracker.dto.IncomeDTO;
import com.Dipu.FinanceTracker.entity.CategoryEntity;
import com.Dipu.FinanceTracker.entity.ExpenseEntity;
import com.Dipu.FinanceTracker.entity.IncomeEntity;
import com.Dipu.FinanceTracker.entity.ProfileEntity;
import com.Dipu.FinanceTracker.repository.CategoryRepository;
import com.Dipu.FinanceTracker.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {

    private final CategoryRepository categoryRepository;
    private final IncomeRepository incomeRepository;
    private final ProfileService profileService;

    public IncomeDTO addIncome(IncomeDTO dto) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category Not Found"));
        IncomeEntity entity = toEntity(dto, currentProfile, category);
        entity = incomeRepository.save(entity);
        return toDTO(entity);
    }

    public List<IncomeDTO> getIncome() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate  = now.withDayOfMonth(now.lengthOfMonth());
        List<IncomeEntity> byProfileIdAndDateBetween = incomeRepository.findByProfileIdAndDateBetween(currentProfile.getId(), startDate, endDate);
        return byProfileIdAndDateBetween.stream().map(this::toDTO).toList();
    }

    public void deleteIncome(Long incomeId) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        IncomeEntity income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new RuntimeException("Income Not Found"));
        if(!income.getProfile().getId().equals(currentProfile.getId())) {
            throw new RuntimeException("Unauthorized To Delete Income");
        }
        incomeRepository.delete(income);
    }

    // get latest five income for current user
    public List<IncomeDTO> getLatest5IncomeUser() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<IncomeEntity> entity = incomeRepository.findTop5ByProfileIdOrderByDateDesc(currentProfile.getId());
        return entity.stream().map(this::toDTO).toList();
    }

    // get total income for current user
    public BigDecimal getIncomeUser() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        BigDecimal amount = incomeRepository.findTotalIncomeByProfile(currentProfile.getId());
        return amount != null ? amount : BigDecimal.ZERO;
    }

    // filter incomes
    public List<IncomeDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<IncomeEntity> entities = incomeRepository.findByProfileAndDateBetweenAndNameContainingIgnoreCase(currentProfile.getId(), startDate, endDate, keyword, sort);
        return entities.stream().map(this::toDTO).toList();
    }

    private IncomeEntity toEntity(IncomeDTO dto, ProfileEntity profile, CategoryEntity category) {
        return IncomeEntity
                .builder()
                .name(dto.getName())
                .category(category)
                .profile(profile)
                .icon(dto.getIcon())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .build();
    }

    private IncomeDTO toDTO(IncomeEntity entity) {
        return IncomeDTO
                .builder()
                .id(entity.getId())
                .icon(entity.getIcon())
                .name(entity.getName())
                .date(entity.getDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .amount(entity.getAmount())
                .categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null)
                .categoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A")
                .build();
    }

}
