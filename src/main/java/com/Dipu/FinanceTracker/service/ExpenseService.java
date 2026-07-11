package com.Dipu.FinanceTracker.service;

import com.Dipu.FinanceTracker.dto.ExpenseDTO;
import com.Dipu.FinanceTracker.entity.CategoryEntity;
import com.Dipu.FinanceTracker.entity.ExpenseEntity;
import com.Dipu.FinanceTracker.entity.ProfileEntity;
import com.Dipu.FinanceTracker.repository.CategoryRepository;
import com.Dipu.FinanceTracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final ProfileService profileService;

    public ExpenseDTO addExpense(ExpenseDTO dto) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category Not found"));
        ExpenseEntity newExpense = toEntity(dto, currentProfile, category);
        newExpense = expenseRepository.save(newExpense);
        return toDTO(newExpense);
    }

    // retrieve all the expense for current user for start to end date
    public List<ExpenseDTO> getExpense() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate  = now.withDayOfMonth(now.lengthOfMonth());
        List<ExpenseEntity> byProfileIdAndDateBetween = expenseRepository.findByProfileIdAndDateBetween(currentProfile.getId(), startDate, endDate);
        return byProfileIdAndDateBetween.stream().map(this::toDTO).toList();
    }

    // delete expense
    public void deleteExpense(Long expenseId) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        ExpenseEntity expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense Not Found"));
        if(!expense.getProfile().getId().equals(currentProfile.getId())) {
            throw new RuntimeException("Unauthorized To Delete Expense");
        }
        expenseRepository.delete(expense);
    }

    // get latest five expense for current user
    public List<ExpenseDTO> getLatest5ExpenseUser() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<ExpenseEntity> entity = expenseRepository.findTop5ByProfileIdOrderByDateDesc(currentProfile.getId());
        return entity.stream().map(this::toDTO).toList();
    }

    // get total expenses for current user
    public BigDecimal getExpenseUser() {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        BigDecimal amount = expenseRepository.findTotalExpenseByProfile(currentProfile.getId());
        return amount != null ? amount : BigDecimal.ZERO;
    }

    //filter expenses
    public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<ExpenseEntity> entities = expenseRepository.findByProfileAndDateBetweenAndNameContainingIgnoreCase(currentProfile.getId(), startDate, endDate, keyword, sort);
        return entities.stream().map(this::toDTO).toList();
    }


    private ExpenseEntity toEntity(ExpenseDTO dto, ProfileEntity profile, CategoryEntity category) {
        return ExpenseEntity
                .builder()
                .name(dto.getName())
                .category(category)
                .profile(profile)
                .icon(dto.getIcon())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .build();
    }

    private ExpenseDTO toDTO(ExpenseEntity entity) {
        return ExpenseDTO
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
