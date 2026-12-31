package tn.fst.spring.livraisoncolis.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
import tn.fst.spring.livraisoncolis.dto.TourneeRequest;
import tn.fst.spring.livraisoncolis.dto.TourneeResponse;
import tn.fst.spring.livraisoncolis.service.ITourneeService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tournees")
@RequiredArgsConstructor
public class TourneeController {

    private final ITourneeService tourneeService;

    @GetMapping
    public List<TourneeResponse> retrieveTournees(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return tourneeService.retrieveTournees(date);
    }

    @GetMapping("/{id}")
    public TourneeResponse retrieveTournee(@PathVariable Long id) {
        return tourneeService.retrieveTournee(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TourneeResponse addTournee(@Valid @RequestBody TourneeRequest request) {
        return tourneeService.addTournee(request);
    }

    @PutMapping("/{id}")
    public TourneeResponse modifyTournee(
            @PathVariable Long id,
            @Valid @RequestBody TourneeRequest request
    ) {
        return tourneeService.modifyTournee(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTournee(@PathVariable Long id) {
        tourneeService.removeTournee(id);
    }

    @PostMapping("/{id}/colis/{idColis}")
    public TourneeResponse affecterColis(
            @PathVariable Long id,
            @PathVariable Long idColis
    ) {
        return tourneeService.affecterColis(id, idColis);
    }

    @DeleteMapping("/{id}/colis/{idColis}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerColis(
            @PathVariable Long id,
            @PathVariable Long idColis
    ) {
        tourneeService.retirerColis(id, idColis);
    }

    @PostMapping("/{id}/demarrer")
    public TourneeResponse demarrer(@PathVariable Long id) {
        return tourneeService.demarrer(id);
    }

    @PostMapping("/{id}/terminer")
    public TourneeResponse terminer(@PathVariable Long id) {
        return tourneeService.terminer(id);
    }
}
