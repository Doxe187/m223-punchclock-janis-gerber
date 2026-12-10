package ch.zli.m223.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;

@ApplicationScoped
public class EntryService {
    @Inject
    private EntryRepository entryRepository;

    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private TagRepository tagRepository;

    @Transactional
    public Entry createEntry(Entry entry, Long categoryId, Set<Long> tagIds) {
        applyRelations(entry, categoryId, tagIds);
        entryRepository.persist(entry);
        return entry;
    }

    public List<Entry> findAll() {
        return entryRepository.listAll();
    }

    public Entry findById(Long id) {
        Entry entry = entryRepository.findById(id);
        if (entry == null) {
            throw new NotFoundException("Entry " + id + " does not exist");
        }
        return entry;
    }

    @Transactional
    public void deleteEntry(Long id) {
        entryRepository.deleteById(id);
    }

    @Transactional
    public Entry updateEntry(Long id, Entry changes, Long categoryId, Set<Long> tagIds) {
        Entry entry = findById(id);
        entry.setCheckIn(changes.getCheckIn());
        entry.setCheckOut(changes.getCheckOut());
        applyRelations(entry, categoryId, tagIds);
        return entry;
    }

    // Replaces category and tags completely (PUT): missing IDs remove the relation.
    private void applyRelations(Entry entry, Long categoryId, Set<Long> tagIds) {
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId);
            if (category == null) {
                throw new NotFoundException("Category " + categoryId + " does not exist");
            }
        }
        entry.setCategory(category);

        List<Tag> tags = List.of();
        if (tagIds != null && !tagIds.isEmpty()) {
            tags = tagRepository.list("id in ?1", tagIds);
            if (tags.size() != tagIds.size()) {
                throw new NotFoundException("One or more tags do not exist");
            }
        }
        entry.setTags(new LinkedHashSet<>(tags));
    }
}
