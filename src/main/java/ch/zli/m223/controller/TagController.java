package ch.zli.m223.controller;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;

import ch.zli.m223.dto.TagDto;
import ch.zli.m223.dto.TagMapper;
import ch.zli.m223.model.Tag;
import ch.zli.m223.service.TagService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.PathParam;

@Path("/tags")
@org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Tags", description = "Handling of tags")
public class TagController {

    @Inject
    TagService tagService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Tags.", description = "Returns a list of all tags.")
    public List<Tag> index() {
        return tagService.findAll();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Creates a new tag.", description = "Creates a new tag and returns the newly added tag.")
    public TagDto create(@NotNull @Valid TagDto dto) {
       Tag tag = tagService.createTag(TagMapper.toEntity(dto));
       return TagMapper.toDto(tag);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a tag.", description = "Delete a tag and returns nothing")
    public void deleteTag(@PathParam("id") Long id) {
      tagService.deleteTag(id);
    }

    @PATCH
    @Path("/{id}")
    @Operation(summary = "Updates a tag.", description = "Updates the title of a tag and returns the updated tag.")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Tag updateTag(@PathParam("id") Long id, @NotNull @Valid TagDto dto) {
      return tagService.updateTag(id, TagMapper.toEntity(dto));
    }
}
