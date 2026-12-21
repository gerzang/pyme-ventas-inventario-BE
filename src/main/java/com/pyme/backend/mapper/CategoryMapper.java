package com.pyme.backend.mapper;

import com.pyme.backend.dto.response.CategoryResponse;
import com.pyme.backend.entity.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toResponse(Category category);
}
