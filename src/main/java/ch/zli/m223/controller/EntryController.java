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
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.EntryDto;
import ch.zli.m223.dto.EntryMapper;
import ch.zli.m223.model.Entry;
import ch.zli.m223.service.EntryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.PathParam;

@Path("/entries")
@Tag(name = "Entries", description = "Handling of entries")
public class EntryController {

    @Inject
    EntryService entryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Entries.", description = "Returns a list of all entries.")
    public List<Entry> index() {
        return entryService.findAll();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Creates a new entry.", description = "Creates a new entry and returns the newly added entry.")
    public EntryDto create(@NotNull @Valid EntryDto dto) {
       Entry entry = entryService.createEntry(EntryMapper.toEntity(dto));
       return EntryMapper.toDto(entry);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a entry.", description = "Delete a entry and returns nothing")
    public void deleteEntry(@PathParam("id") Long id) {
      entryService.deleteEntry(id);
    }

    @PATCH
    @Path("/{id}")
    @Operation
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Entry updateEntry(@PathParam("id") Long id, @NotNull @Valid EntryDto dto) {
      return entryService.updateEntry(id, EntryMapper.toEntity(dto));
    }

}
