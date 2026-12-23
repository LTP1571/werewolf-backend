package com.ltp.werewolf.controller;

import com.ltp.werewolf.dto.GameRoleResponse;
import com.ltp.werewolf.dto.CreateGameRoleRequest;
import com.ltp.werewolf.dto.UpdateGameRoleRequest;
import com.ltp.werewolf.service.GameRoleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/game-roles")
public class GameRoleController {
    private final GameRoleService service;

    public GameRoleController(GameRoleService service) {
        this.service = service;
    }
    @GetMapping
    public List<GameRoleResponse> findAll() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public GameRoleResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<GameRoleResponse> create(@Valid @RequestBody CreateGameRoleRequest request) {
        GameRoleResponse response= service.create(request);
        URI location=URI.create("/api/game-roles/"+response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(response);
    }


    @PutMapping("/{id}")
    public GameRoleResponse update(@PathVariable Long id, @Valid @RequestBody UpdateGameRoleRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
