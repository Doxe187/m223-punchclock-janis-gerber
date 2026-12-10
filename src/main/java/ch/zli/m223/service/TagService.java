package ch.zli.m223.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;

@ApplicationScoped
public class TagService {
    @Inject
    private TagRepository tagRepository;

    @Inject
    private EntryRepository entryRepository;

    @Transactional
    public Tag createTag(Tag tag) {
        tagRepository.persist(tag);
        return tag;
    }

    public List<Tag> findAll() {
        return tagRepository.listAll();
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id);
        if (tag == null) {
            throw new NotFoundException();
        }
        for (Entry entry : entryRepository.list("select e from Entry e join e.tags t where t.id = ?1", id)) {
            entry.getTags().remove(tag);
        }
        tagRepository.delete(tag);
    }

    @Transactional
    public Tag updateTag(Long id, Tag changes) {
        Tag tag = tagRepository.findById(id);
        if (tag == null) {
            throw new NotFoundException();
        }
        if (changes.getTitel() != null) {
            tag.setTitel(changes.getTitel());
        }
        return tag;
    }
}
