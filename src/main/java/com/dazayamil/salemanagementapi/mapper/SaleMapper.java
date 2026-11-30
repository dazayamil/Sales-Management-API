package com.dazayamil.salemanagementapi.mapper;

import com.dazayamil.salemanagementapi.dto.response.SaleDetailResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleItemResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleResponseDTO;
import com.dazayamil.salemanagementapi.model.entity.Sale;
import com.dazayamil.salemanagementapi.model.entity.SaleItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SaleMapper {

    // Resumen (listado)
    @Mapping(source = "id", target = "saleId")
    SaleResponseDTO toResponseDTO(Sale sale);

    List<SaleResponseDTO> toResponseDTOList(List<Sale> sales);

    // Detalle: "user.username" entra al objeto User y toma solo el username
    @Mapping(source = "id", target = "saleId")
    @Mapping(source = "user.username", target = "username")
    SaleDetailResponseDTO toDetailDTO(Sale sale);

    // Un renglón: toma el id y el nombre desde el producto
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    SaleItemResponseDTO toItemDTO(SaleItem item);
}
