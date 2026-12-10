package ch.zli.m223.dto;

import ch.zli.m223.model.Tag;

public class TagMapper {

    public static Tag toEntity(TagDto dto) {
        Tag tag = new Tag();
        tag.setTitel(dto.getTitel());
        return tag;
    }

    public static TagDto toDto(Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setTitel(tag.getTitel());
        return dto;
    }
}
