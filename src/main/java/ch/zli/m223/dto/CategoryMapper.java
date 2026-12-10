package ch.zli.m223.dto;

import ch.zli.m223.model.Category;

public class CategoryMapper {

    public static Category toEntity(CategoryDto dto) {
        Category category = new Category();
        category.setTitel(dto.getTitel());
        return category;
    }

    public static CategoryDto toDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setTitel(category.getTitel());
        return dto;
    }
}
