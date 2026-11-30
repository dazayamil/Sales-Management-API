package com.dazayamil.salemanagementapi.dto.response;

import com.dazayamil.salemanagementapi.model.enums.Payment;
import com.dazayamil.salemanagementapi.model.enums.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// La venta completa: resumen + quién la cargó + sus renglones
public record SaleDetailResponseDTO(
        Long saleId,
        LocalDateTime createdAt,
        Payment paymentMethod,
        BigDecimal totalAmount,
        Status status,
        String username,
        List<SaleItemResponseDTO> items
) {}
