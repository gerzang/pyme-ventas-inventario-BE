package com.pyme.backend.mapper;

import com.pyme.backend.dto.response.InventoryMovementResponse;
import com.pyme.backend.entity.InventoryMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMovementMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    InventoryMovementResponse toResponse(InventoryMovement movement);
}
