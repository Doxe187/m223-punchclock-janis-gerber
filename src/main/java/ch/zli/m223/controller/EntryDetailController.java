package ch.zli.m223.controller;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.EntryDetailDto;
import ch.zli.m223.dto.EntryDetailMapper;
import ch.zli.m223.service.EntryService;

@Path("/entry-details")
@Tag(name = "Entry Details", description = "Entries with their category and tags")
public class EntryDetailController {

    @Inject
    EntryService entryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all entry details.", description = "Returns all entries with their category and tags.")
    public List<EntryDetailDto> index() {
        return entryService.findAll().stream().map(EntryDetailMapper::toDto).toList();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get a single entry detail.", description = "Returns one entry with its category and tags, or 404 if it does not exist.")
    public EntryDetailDto show(@PathParam("id") Long id) {
        return EntryDetailMapper.toDto(entryService.findById(id));
    }
}
