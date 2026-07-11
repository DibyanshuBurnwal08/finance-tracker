package com.Dipu.FinanceTracker.controller;

import com.Dipu.FinanceTracker.service.DashBoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DashBoardController {

    private final DashBoardService dashBoardService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashBoardData() {
        Map<String, Object> dashBoardData = dashBoardService.getDashBoardData();
        System.out.println(dashBoardData);
        System.out.println("using dashvorad controller");
        return ResponseEntity.ok(dashBoardData);
    }

}
