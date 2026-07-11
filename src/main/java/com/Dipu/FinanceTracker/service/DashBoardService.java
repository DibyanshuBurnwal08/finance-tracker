package com.Dipu.FinanceTracker.service;

import com.Dipu.FinanceTracker.dto.ExpenseDTO;
import com.Dipu.FinanceTracker.dto.IncomeDTO;
import com.Dipu.FinanceTracker.dto.RecentTransactionDTO;
import com.Dipu.FinanceTracker.entity.ProfileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Stream.concat;

@Service
@RequiredArgsConstructor
public class DashBoardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    public Map<String, Object> getDashBoardData() {
        System.out.println("Using databoard servies");
        HashMap<String, Object> returnValue = new LinkedHashMap<>();
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<IncomeDTO> latestIncome = incomeService.getLatest5IncomeUser();
        List<ExpenseDTO> latestExpense = expenseService.getLatest5ExpenseUser();
        List<RecentTransactionDTO> recentTransaction = concat(latestIncome.stream().map(income ->
                        RecentTransactionDTO.builder()
                                .id(income.getId())
                                .name(income.getName())
                                .profileId(currentProfile.getId())
                                .icon(income.getIcon())
                                .amount(income.getAmount())
                                .date(income.getDate())
                                .createdAt(income.getCreatedAt())
                                .updatedAt(income.getUpdatedAt())
                                .type("income")
                                .build()),
                latestExpense.stream().map(expense ->
                        RecentTransactionDTO.builder()
                                .id(expense.getId())
                                .name(expense.getName())
                                .profileId(currentProfile.getId())
                                .icon(expense.getIcon())
                                .amount(expense.getAmount())
                                .date(expense.getDate())
                                .createdAt(expense.getCreatedAt())
                                .updatedAt(expense.getUpdatedAt())
                                .type("income")
                                .build()))
                .sorted((a, b) -> {
                    return b.getDate().compareTo(a.getDate());
                }).toList();
        returnValue.put("totalBalance",
                incomeService.getIncomeUser()
                        .subtract(expenseService.getExpenseUser()));
        returnValue.put("total income", incomeService.getIncomeUser());
        returnValue.put("total expense", expenseService.getExpenseUser());
        returnValue.put("latest 5 income ", latestIncome);
        returnValue.put("latest 5 expense", latestExpense);
        returnValue.put("Recent Transaction",recentTransaction);
        return returnValue;
    }

}
