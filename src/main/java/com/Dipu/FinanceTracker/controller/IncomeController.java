package com.Dipu.FinanceTracker.controller;

import com.Dipu.FinanceTracker.dto.ExpenseDTO;
import com.Dipu.FinanceTracker.dto.IncomeDTO;
import com.Dipu.FinanceTracker.service.ExpenseService;
import com.Dipu.FinanceTracker.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("incomes")
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<IncomeDTO> addIncome(@RequestBody IncomeDTO dto) {
        IncomeDTO incomeDTO = incomeService.addIncome(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(incomeDTO);
    }

    @GetMapping
    public ResponseEntity<List<IncomeDTO>> getIncome() {
        List<IncomeDTO> income = incomeService.getIncome();
        return ResponseEntity.ok(income);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
        incomeService.deleteIncome(id);
        return ResponseEntity.noContent().build();
    }

}
