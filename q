[1mdiff --git i/src/main/java/ch/zli/m223/controller/EntryController.java w/src/main/java/ch/zli/m223/controller/EntryController.java[m
[1mindex 62b5aef..c1fe504 100644[m
[1m--- i/src/main/java/ch/zli/m223/controller/EntryController.java[m
[1m+++ w/src/main/java/ch/zli/m223/controller/EntryController.java[m
[36m@@ -33,8 +33,8 @@[m [mpublic class EntryController {[m
     @GET[m
     @Produces(MediaType.APPLICATION_JSON)[m
     @Operation(summary = "Index all Entries.", description = "Returns a list of all entries.")[m
[31m-    public List<Entry> index() {[m
[31m-        return entryService.findAll();[m
[32m+[m[32m    public List<EntryDto> index() {[m
[32m+[m[32m        return entryService.findAll().stream().map(EntryMapper::toDto).toList();[m
     }[m
 [m
     @POST[m
[36m@@ -42,7 +42,8 @@[m [mpublic class EntryController {[m
     @Consumes(MediaType.APPLICATION_JSON)[m
     @Operation(summary = "Creates a new entry.", description = "Creates a new entry and returns the newly added entry.")[m
     public EntryDto create(@NotNull @Valid EntryDto dto) {[m
[31m-       Entry entry = entryService.createEntry(EntryMapper.toEntity(dto));[m
[32m+[m[32m       Entry entry = entryService.createEntry([m
[32m+[m[32m           EntryMapper.toEntity(dto), dto.getCategoryId(), dto.getTagIds());[m
        return EntryMapper.toDto(entry);[m
     }[m
 [m
[36m@@ -58,8 +59,9 @@[m [mpublic class EntryController {[m
     @Operation[m
     @Produces(MediaType.APPLICATION_JSON)[m
     @Consumes(MediaType.APPLICATION_JSON)[m
[31m-    public Entry updateEntry(@PathParam("id") Long id, @NotNull @Valid EntryDto dto) {[m
[31m-      return entryService.updateEntry(id, EntryMapper.toEntity(dto));[m
[32m+[m[32m    public EntryDto updateEntry(@PathParam("id") Long id, @NotNull @Valid EntryDto dto) {[m
[32m+[m[32m      Entry entry = entryService.updateEntry([m
[32m+[m[32m          id, EntryMapper.toEntity(dto), dto.getCategoryId(), dto.getTagIds());[m
[32m+[m[32m      return EntryMapper.toDto(entry);[m
     }[m
[1;35m-[m
 }[m
[1mdiff --git i/src/main/java/ch/zli/m223/dto/EntryDto.java w/src/main/java/ch/zli/m223/dto/EntryDto.java[m
[1mindex 064d5a7..f9a2f4a 100644[m
[1m--- i/src/main/java/ch/zli/m223/dto/EntryDto.java[m
[1m+++ w/src/main/java/ch/zli/m223/dto/EntryDto.java[m
[36m@@ -1,6 +1,7 @@[m
 package ch.zli.m223.dto;[m
 [m
 import java.time.LocalDateTime;[m
[32m+[m[32mimport java.util.Set;[m
 [m
 import org.eclipse.microprofile.openapi.annotations.media.Schema;[m
 [m
[36m@@ -19,6 +20,9 @@[m [mpublic class EntryDto {[m
     @NotNull(message = "Check-out date cannot be null")[m
     private LocalDateTime checkOut;[m
 [m
[32m+[m[32m    private Long categoryId;[m
[32m+[m[32m    private Set<Long> tagIds;[m
[1;36m+[m
     public Long getId() {[m
         return id;[m
     }[m
[36m@@ -42,4 +46,20 @@[m [mpublic class EntryDto {[m
     public void setCheckOut(LocalDateTime checkOut) {[m
         this.checkOut = checkOut;[m
     }[m
[1;36m+[m
[32m+[m[32m    public Long getCategoryId() {[m
[32m+[m[32m        return categoryId;[m
[32m+[m[32m    }[m
[1;36m+[m
[32m+[m[32m    public void setCategoryId(Long categoryId) {[m
[32m+[m[32m        this.categoryId = categoryId;[m
[32m+[m[32m    }[m
[1;36m+[m
[32m+[m[32m    public Set<Long> getTagIds() {[m
[32m+[m[32m        return tagIds;[m
[32m+[m[32m    }[m
[1;36m+[m
[32m+[m[32m    public void setTagIds(Set<Long> tagIds) {[m
[32m+[m[32m        this.tagIds = tagIds;[m
[32m+[m[32m    }[m
 }[m
[1mdiff --git i/src/main/java/ch/zli/m223/dto/EntryMapper.java w/src/main/java/ch/zli/m223/dto/EntryMapper.java[m
[1mindex a676c22..4b82a9f 100644[m
[1m--- i/src/main/java/ch/zli/m223/dto/EntryMapper.java[m
[1m+++ w/src/main/java/ch/zli/m223/dto/EntryMapper.java[m
[36m@@ -1,6 +1,9 @@[m
 package ch.zli.m223.dto;[m
 [m
[32m+[m[32mimport java.util.stream.Collectors;[m
[1;36m+[m
 import ch.zli.m223.model.Entry;[m
[32m+[m[32mimport ch.zli.m223.model.Tag;[m
 [m
 public class EntryMapper {[m
 [m
[36m@@ -16,6 +19,12 @@[m [mpublic class EntryMapper {[m
         dto.setId(entry.getId());[m
         dto.setCheckIn(entry.getCheckIn());[m
         dto.setCheckOut(entry.getCheckOut());[m
[32m+[m[32m        if (entry.getCategory() != null) {[m
[32m+[m[32m            dto.setCategoryId(entry.getCategory().getId());[m
[32m+[m[32m        }[m
[32m+[m[32m        dto.setTagIds(entry.getTags().stream()[m
[32m+[m[32m            .map(Tag::getId)[m
[32m+[m[32m            .collect(Collectors.toSet()));[m
         return dto;[m
     }[m
 }[m
[1mdiff --git i/src/main/java/ch/zli/m223/model/Entry.java w/src/main/java/ch/zli/m223/model/Entry.java[m
[1mindex ef3d2a3..6a19ab7 100644[m
[1m--- i/src/main/java/ch/zli/m223/model/Entry.java[m
[1m+++ w/src/main/java/ch/zli/m223/model/Entry.java[m
[36m@@ -5,9 +5,23 @@[m [mimport jakarta.persistence.*;[m
 import org.eclipse.microprofile.openapi.annotations.media.Schema;[m
 [m
 import java.time.LocalDateTime;[m
[32m+[m[32mimport java.util.LinkedHashSet;[m
[32m+[m[32mimport java.util.Set;[m
 [m
 @Entity[m
 public class Entry {[m
[32m+[m[32m  @ManyToOne[m
[32m+[m[32m  @JoinColumn(name = "category_id")[m
[32m+[m[32m  private Category category;[m
[32m+[m[41m  [m
[32m+[m[32m  @ManyToMany[m
[32m+[m[32m  @JoinTable([m
[32m+[m[32m    name = "entry_tag",[m
[32m+[m[32m    joinColumns = @JoinColumn (name = "entry_id" ),[m
[32m+[m[32m    inverseJoinColumns = @JoinColumn (name = "tag_id")[m
[32m+[m[32m  )[m
[32m+[m[32m  private Set<Tag> tags = new LinkedHashSet<>();[m
[1;36m+[m
   @Id[m
   @GeneratedValue(strategy = GenerationType.IDENTITY)[m
   @Schema(readOnly = true)[m
[36m@@ -42,4 +56,20 @@[m [mpublic class Entry {[m
   public void setCheckOut(LocalDateTime checkOut) {[m
     this.checkOut = checkOut;[m
   }[m
[1;35m-}[m
\ No newline at end of file[m
[1;36m+[m
[32m+[m[32m  public Category getCategory() {[m
[32m+[m[32m    return category;[m
[32m+[m[32m  }[m
[1;36m+[m
[32m+[m[32m  public void setCategory(Category category) {[m
[32m+[m[32m    this.category = category;[m
[32m+[m[32m  }[m
[1;36m+[m
[32m+[m[32m  public Set<Tag> getTags() {[m
[32m+[m[32m    return tags;[m
[32m+[m[32m  }[m
[1;36m+[m
[32m+[m[32m  public void setTags(Set<Tag> tags) {[m
[32m+[m[32m    this.tags = tags;[m
[32m+[m[32m  }[m
[1;36m+[m[1;36m}[m
[1mdiff --git i/src/main/java/ch/zli/m223/service/EntryService.java w/src/main/java/ch/zli/m223/service/EntryService.java[m
[1mindex c7bad8c..ccc08ce 100644[m
[1m--- i/src/main/java/ch/zli/m223/service/EntryService.java[m
[1m+++ w/src/main/java/ch/zli/m223/service/EntryService.java[m
[36m@@ -1,21 +1,36 @@[m
 package ch.zli.m223.service;[m
 [m
[32m+[m[32mimport java.util.LinkedHashSet;[m
 import java.util.List;[m
[32m+[m[32mimport java.util.Set;[m
 [m
 import jakarta.enterprise.context.ApplicationScoped;[m
 import jakarta.inject.Inject;[m
 import jakarta.transaction.Transactional;[m
[32m+[m[32mimport jakarta.ws.rs.BadRequestException;[m
[32m+[m[32mimport jakarta.ws.rs.NotFoundException;[m
 [m
[32m+[m[32mimport ch.zli.m223.model.Category;[m
 import ch.zli.m223.model.Entry;[m
[32m+[m[32mimport ch.zli.m223.model.Tag;[m
[32m+[m[32mimport ch.zli.m223.repository.CategoryRepository;[m
 import ch.zli.m223.repository.EntryRepository;[m
[32m+[m[32mimport ch.zli.m223.repository.TagRepository;[m
 [m
 @ApplicationScoped[m
 public class EntryService {[m
     @Inject[m
     private EntryRepository entryRepository;[m
 [m
[32m+[m[32m    @Inject[m
[32m+[m[32m    private CategoryRepository categoryRepository;[m
[1;36m+[m
[32m+[m[32m    @Inject[m
[32m+[m[32m    private TagRepository tagRepository;[m
[1;36m+[m
     @Transactional[m
[31m-    public Entry createEntry(Entry entry) {[m
[32m+[m[32m    public Entry createEntry(Entry entry, Long categoryId, Set<Long> tagIds) {[m
[32m+[m[32m        applyRelations(entry, categoryId, tagIds);[m
         entryRepository.persist(entry);[m
         return entry;[m
     }[m
[36m@@ -30,14 +45,35 @@[m [mpublic class EntryService {[m
     }[m
 [m
     @Transactional[m
[31m-    public Entry updateEntry(Long id, Entry changes) {[m
[32m+[m[32m    public Entry updateEntry(Long id, Entry changes, Long categoryId, Set<Long> tagIds) {[m
         Entry entry = entryRepository.findById(id);[m
[32m+[m[32m        if (entry == null) {[m
[32m+[m[32m            throw new NotFoundException();[m
[32m+[m[32m        }[m
         if (changes.getCheckIn() != null) {[m
             entry.setCheckIn(changes.getCheckIn());[m
         }[m
         if (changes.getCheckOut() != null) {[m
             entry.setCheckOut(changes.getCheckOut());[m
         }[m
[32m+[m[32m        applyRelations(entry, categoryId, tagIds);[m
         return entry;[m
     }[m
[1;36m+[m
[32m+[m[32m    private void applyRelations(Entry entry, Long categoryId, Set<Long> tagIds) {[m
[32m+[m[32m        if (categoryId != null) {[m
[32m+[m[32m            Category category = categoryRepository.findById(categoryId);[m
[32m+[m[32m            if (category == null) {[m
[32m+[m[32m                throw new BadRequestException("Category " + categoryId + " does not exist");[m
[32m+[m[32m            }[m
[32m+[m[32m            entry.setCategory(category);[m
[32m+[m[32m        }[m
[32m+[m[32m        if (tagIds != null) {[m
[32m+[m[32m            List<Tag> tags = tagIds.isEmpty() ? List.of() : tagRepository.list("id in ?1", tagIds);[m
[32m+[m[32m            if (tags.size() != tagIds.size()) {[m
[32m+[m[32m                throw new BadRequestException("One or more tags do not exist");[m
[32m+[m[32m            }[m
[32m+[m[32m            entry.setTags(new LinkedHashSet<>(tags));[m
[32m+[m[32m        }[m
[32m+[m[32m    }[m
 }[m
