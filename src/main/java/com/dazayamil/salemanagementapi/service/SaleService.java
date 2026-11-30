package com.dazayamil.salemanagementapi.service;

import com.dazayamil.salemanagementapi.dto.request.SaleCreateRequestDTO;
import com.dazayamil.salemanagementapi.dto.request.SaleUpdateRequestDTO;
import com.dazayamil.salemanagementapi.dto.response.DailyReportResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleDetailResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface SaleService {
    List<SaleResponseDTO> getAllSales();
    SaleDetailResponseDTO createSale(SaleCreateRequestDTO dto);
    SaleDetailResponseDTO getSaleById(Long id);
    SaleDetailResponseDTO updateSaleById(Long id, SaleUpdateRequestDTO dto);
    DailyReportResponseDTO getDailyReport(LocalDate date);
    SaleDetailResponseDTO cancelSale(Long id);
}
