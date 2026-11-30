package com.dazayamil.salemanagementapi.controller;

import com.dazayamil.salemanagementapi.dto.request.SaleCreateRequestDTO;
import com.dazayamil.salemanagementapi.dto.request.SaleUpdateRequestDTO;
import com.dazayamil.salemanagementapi.dto.response.DailyReportResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleDetailResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleResponseDTO;
import com.dazayamil.salemanagementapi.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/sales")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
public class SaleController {
    private final SaleService saleService;

    public SaleController(SaleService saleService){
        this.saleService = saleService;
    }

    @GetMapping()
    public ResponseEntity<List<SaleResponseDTO>> getAllSales(){
        return ResponseEntity.ok(saleService.getAllSales());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleDetailResponseDTO> getSaleById(@PathVariable Long id){
        return ResponseEntity.ok(saleService.getSaleById(id));
    }

    // GET /v1/sales/daily-report?date=2026-05-04
    @GetMapping("/daily-report")
    public ResponseEntity<DailyReportResponseDTO> getDailyReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date){
        return ResponseEntity.ok(saleService.getDailyReport(date));
    }

    // POST /v1/sales -> 201 Create con Location header
    @PostMapping
    public ResponseEntity<SaleDetailResponseDTO> createSale(@Valid @RequestBody SaleCreateRequestDTO dto){
        SaleDetailResponseDTO created = saleService.createSale(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.saleId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SaleDetailResponseDTO> updateSale(@PathVariable Long id, @Valid @RequestBody SaleUpdateRequestDTO dto){
        return ResponseEntity.ok(saleService.updateSaleById(id, dto));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<SaleDetailResponseDTO> cancelSale(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.cancelSale(id));
    }
}
