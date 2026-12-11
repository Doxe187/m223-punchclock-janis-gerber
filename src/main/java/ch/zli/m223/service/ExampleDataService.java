package ch.zli.m223.service;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.ApplicationUserRepository;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;
import io.quarkus.runtime.StartupEvent;

@ApplicationScoped
public class ExampleDataService {
    @ConfigProperty(name = "library.demo.enabled", defaultValue = "false")
    boolean enabled;

    void start(@Observes StartupEvent event) {
        if (enabled) {
            seed();
        }
    }

    @Inject EntryRepository entryRepository;
    @Inject CategoryRepository categoryRepository;
    @Inject TagRepository tagRepository;
    @Inject ApplicationUserRepository userRepository;

    public void seed() {
        if (userRepository.count() == 0) {
            createExampleUsers();
        }
        if (entryRepository.count() > 0 || categoryRepository.count() > 0 || tagRepository.count() > 0) {
            return;
        }
        createExampleData();
    }

    // Not private: @Transactional only works on methods the interceptor can reach.
    @Transactional
    public void createExampleData() {
        Category development = createCategory("Entwicklung");
        Category meetings = createCategory("Meetings");

        Tag backend = createTag("Backend");
        Tag frontend = createTag("Frontend");
        Tag remote = createTag("Remote");

        createEntry(LocalDateTime.of(2026, 12, 7, 8, 0), LocalDateTime.of(2026, 12, 7, 12, 0),
            development, Set.of(backend, remote));
        createEntry(LocalDateTime.of(2026, 12, 7, 13, 0), LocalDateTime.of(2026, 12, 7, 14, 30),
            meetings, Set.of(remote));
        createEntry(LocalDateTime.of(2026, 12, 8, 8, 30), LocalDateTime.of(2026, 12, 8, 17, 0),
            development, Set.of(frontend));
        // Entry without category and tags
        createEntry(LocalDateTime.of(2026, 12, 9, 9, 0), LocalDateTime.of(2026, 12, 9, 11, 0),
            null, Set.of());
    }

    @Transactional
    public void createExampleUsers() {
        userRepository.persist(new ApplicationUser("admin", "admin", "Admin"));
        userRepository.persist(new ApplicationUser("user", "user", "User"));
    }

    private Category createCategory(String titel) {
        Category category = new Category();
        category.setTitel(titel);
        categoryRepository.persist(category);
        return category;
    }

    private Tag createTag(String titel) {
        Tag tag = new Tag();
        tag.setTitel(titel);
        tagRepository.persist(tag);
        return tag;
    }

    private void createEntry(LocalDateTime checkIn, LocalDateTime checkOut, Category category, Set<Tag> tags) {
        Entry entry = new Entry();
        entry.setCheckIn(checkIn);
        entry.setCheckOut(checkOut);
        entry.setCategory(category);
        entry.setTags(new LinkedHashSet<>(tags));
        entryRepository.persist(entry);
    }
}