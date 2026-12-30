package com.pyme.backend.mapper;

import com.pyme.backend.dto.response.SaleItemResponse;
import com.pyme.backend.dto.response.SaleResponse;
import com.pyme.backend.entity.Sale;
import com.pyme.backend.entity.SaleItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaleMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    SaleResponse toResponse(Sale sale);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    SaleItemResponse toItemResponse(SaleItem saleItem);
}
