package ch.zli.m223.dto;

import ch.zli.m223.model.Entry;

public class EntryDetailMapper {

    public static EntryDetailDto toDto(Entry entry) {
        EntryDetailDto dto = new EntryDetailDto();
        dto.setId(entry.getId());
        dto.setCheckIn(entry.getCheckIn());
        dto.setCheckOut(entry.getCheckOut());
        if (entry.getCategory() != null) {
            dto.setCategory(CategoryMapper.toDto(entry.getCategory()));
        }
        dto.setTags(entry.getTags().stream()
            .map(TagMapper::toDto)
            .toList());
        return dto;
    }
}
