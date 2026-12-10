package ch.zli.m223.dto;

import java.util.stream.Collectors;

import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;

public class EntryMapper {

    public static Entry toEntity(EntryDto dto) {
        Entry entry = new Entry();
        entry.setCheckIn(dto.getCheckIn());
        entry.setCheckOut(dto.getCheckOut());
        return entry;
    }

    public static EntryDto toDto(Entry entry) {
        EntryDto dto = new EntryDto();
        dto.setId(entry.getId());
        dto.setCheckIn(entry.getCheckIn());
        dto.setCheckOut(entry.getCheckOut());
        if (entry.getCategory() != null) {
            dto.setCategoryId(entry.getCategory().getId());
        }
        dto.setTagIds(entry.getTags().stream()
            .map(Tag::getId)
            .collect(Collectors.toSet()));
        return dto;
    }
}
