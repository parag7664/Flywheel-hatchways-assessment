package com.hatchways.spendingapp.controller;

import com.hatchways.spendingapp.service.SpendingService;
import com.hatchways.spendingapp.util.DateRange;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@Validated
@RequestMapping("/api/spendings")
public class SpendingController {

    private final SpendingService spendingService;

    public SpendingController(SpendingService spendingService) {
        this.spendingService = spendingService;
    }


    @GetMapping("")
    public ResponseEntity<Object> index(
            @RequestParam(name = "range") Integer range,
            @RequestParam(name = "frame") String frame,
            @RequestParam(name = "currency", required = false) String currency
    ) {
        range = range == null ? 1 : range;
        frame = frame == null ? DateRange.DAILY : frame;
        currency = currency == null ? "CAD" : currency;

        List<Map<String, Object>> formattedSpendingData = this.spendingService.getSpendingData(range, frame, currency);
        Map<String, Object> data = new HashMap<>();
        data.put("spendings", formattedSpendingData);

        return ResponseEntity.ok(data);
    }
}
