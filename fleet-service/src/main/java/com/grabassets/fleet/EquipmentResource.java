package com.grabassets.fleet;



import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/fleet/equipment")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    @Inject
    EquipmentRepository repository;

    @GET
    public List<Equipment> list() {
        return repository.findAll();
    }

    @POST
    public Equipment create(Equipment equipment) {
        return repository.create(equipment);
    }
}

