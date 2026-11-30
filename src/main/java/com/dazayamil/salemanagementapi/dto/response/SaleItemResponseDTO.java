package com.dazayamil.salemanagementapi.dto.response;

import java.math.BigDecimal;

// Un renglón de la venta. No se usa solo: va dentro del detalle
public record SaleItemResponseDTO(
        Long productId,
        String productName,
        String productSize,
        int quantity,
        BigDecimal priceAtMoment
) {}