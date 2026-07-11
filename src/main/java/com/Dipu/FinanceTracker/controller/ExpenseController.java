package com.Dipu.FinanceTracker.controller;

import com.Dipu.FinanceTracker.dto.ExpenseDTO;
import com.Dipu.FinanceTracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseDTO> addExpense(@RequestBody ExpenseDTO dto) {
        ExpenseDTO expenseDTO = expenseService.addExpense(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getExpense() {
        List<ExpenseDTO> expense = expenseService.getExpense();
        return ResponseEntity.ok(expense);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }

}
