package ch.zli.m223.controller;

import java.util.List;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.EntryDTO;
import ch.zli.m223.model.Entry;
import ch.zli.m223.service.EntryService;

@Path("/entries")
@Tag(name = "Entries", description = "Handling of entries")
public class EntryController {

    @Inject
    EntryService entryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Entry> index() {
        return entryService.findAll();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Entry create(EntryDTO dto) {
        Entry entry = toEntity(dto);
        return entryService.createEntry(entry);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        entryService.deleteEntry(id);
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Entry update(@PathParam("id") Long id, EntryDTO dto) {
        Entry entry = toEntity(dto);
        return entryService.updateEntry(id, entry);
    }

    private Entry toEntity(EntryDTO dto) {

        if (dto == null || dto.checkIn == null || dto.checkOut == null) {
            throw new BadRequestException("Check-In and Check-Out are required.");
        }

        if (!dto.checkIn.isBefore(dto.checkOut)) {
            throw new BadRequestException("Check-In must be before Check-Out.");
        }

        Entry entry = new Entry();
        entry.setCheckIn(dto.checkIn);
        entry.setCheckOut(dto.checkOut);

        return entry;
    }
}