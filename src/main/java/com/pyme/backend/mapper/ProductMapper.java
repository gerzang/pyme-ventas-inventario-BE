package com.pyme.backend.mapper;

import com.pyme.backend.dto.response.ProductResponse;
import com.pyme.backend.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(target = "lowStock", expression = "java(product.getStock() != null && product.getMinStock() != null && product.getStock() <= product.getMinStock())")
    ProductResponse toResponse(Product product);


    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(target = "costPrice", ignore = true)
    @Mapping(target = "lowStock", expression = "java(product.getStock() != null && product.getMinStock() != null && product.getStock() <= product.getMinStock())")
    ProductResponse toSellerResponse(Product product);
}
