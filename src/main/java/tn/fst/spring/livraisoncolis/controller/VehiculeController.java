package tn.fst.spring.livraisoncolis.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.spring.livraisoncolis.dto.VehiculeRequest;
import tn.fst.spring.livraisoncolis.dto.VehiculeResponse;
import tn.fst.spring.livraisoncolis.service.IVehiculeService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<VehiculeResponse> retrieveAllVehicules() {
        return vehiculeService.retrieveAllVehicules();
    }

    @GetMapping("/disponibles")
    public List<VehiculeResponse> vehiculesDisponibles(@RequestParam double charge) {
        return vehiculeService.vehiculesDisponibles(charge);
    }

    @GetMapping("/{id}")
    public VehiculeResponse retrieveVehicule(@PathVariable Long id) {
        return vehiculeService.retrieveVehicule(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponse addVehicule(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.addVehicule(request);
    }

    @PutMapping("/{id}")
    public VehiculeResponse modifyVehicule(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeRequest request
    ) {
        return vehiculeService.modifyVehicule(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeVehicule(@PathVariable Long id) {
        vehiculeService.removeVehicule(id);
    }
}
