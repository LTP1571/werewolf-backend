package com.ltp.werewolf.controller;

import com.ltp.werewolf.service.FactionService;
import com.ltp.werewolf.dto.FactionResponse;
import com.ltp.werewolf.dto.CreateFactionRequest;
import com.ltp.werewolf.dto.UpdateFactionRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/factions")
public class FactionController {
    private final FactionService service;

    public FactionController(FactionService service) {
        this.service = service;
    }

    @GetMapping
    public List<FactionResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FactionResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<FactionResponse> create(@Valid @RequestBody CreateFactionRequest request) {
        FactionResponse response= service.create(request);
        URI location=URI.create("/api/factions/"+response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(response);
    }

    @PutMapping("/{id}")
    public FactionResponse update(@PathVariable Long id, @Valid @RequestBody UpdateFactionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
