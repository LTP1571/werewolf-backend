package com.ltp.werewolf.service;

import com.ltp.werewolf.dto.CreateFactionRequest;
import com.ltp.werewolf.dto.FactionResponse;
import com.ltp.werewolf.dto.UpdateFactionRequest;
import com.ltp.werewolf.entity.Faction;
import com.ltp.werewolf.exception.FactionHasRolesException;
import com.ltp.werewolf.exception.FactionNotFoundException;
import com.ltp.werewolf.repository.FactionRepository;
import com.ltp.werewolf.repository.GameRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FactionServiceTest {
    @Mock
    private FactionRepository repository;
    @Mock
    private GameRoleRepository gameRoleRepository;
    @InjectMocks
    private FactionService service;

    private static Faction faction(Long id, String name) {
        Faction faction = new Faction();
        faction.setId(id);
        faction.setName(name);
        return faction;
    }

    // ===== findAll =====

    @Test
    public void findAll_shouldReturnListOfFactionResponse() {
        when(repository.findAll()).thenReturn(List.of(faction(1L, "Villagers"), faction(2L, "Werewolves")));

        List<FactionResponse> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Villagers", result.get(0).getName());
        assertEquals(2L, result.get(1).getId());
        assertEquals("Werewolves", result.get(1).getName());
    }

    // ===== findById =====

    @Test
    public void findById_whenIdExists_shouldReturnFactionResponse() {
        when(repository.findById(1L)).thenReturn(Optional.of(faction(1L, "Villagers")));

        FactionResponse result = service.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Villagers", result.getName());
    }

    @Test
    public void findById_whenIdNotExists_shouldThrowFactionNotFoundException() {
        when(repository.findById(80L)).thenReturn(Optional.empty());

        assertThrows(FactionNotFoundException.class, () -> service.findById(80L));
    }

    // ===== create =====

    @Test
    public void create_shouldReturnFactionResponse() {
        CreateFactionRequest request = new CreateFactionRequest();
        request.setName("Villagers");
        when(repository.save(any(Faction.class))).thenReturn(faction(1L, "Villagers"));

        FactionResponse result = service.create(request);

        assertEquals(1L, result.getId());
        assertEquals("Villagers", result.getName());
        verify(repository).save(any(Faction.class));
    }

    // ===== update =====

    @Test
    public void update_whenIdExists_shouldReturnFactionResponse() {
        Faction exist = faction(1L, "Villagers");
        UpdateFactionRequest request = new UpdateFactionRequest();
        request.setName("Werewolves");
        when(repository.findById(1L)).thenReturn(Optional.of(exist));
        when(repository.save(exist)).thenReturn(exist);

        FactionResponse result = service.update(1L, request);

        assertEquals(1L, result.getId());
        assertEquals("Werewolves", result.getName());
        verify(repository).save(exist);
    }

    @Test
    public void update_whenIdNotExists_shouldThrowFactionNotFoundException() {
        UpdateFactionRequest request = new UpdateFactionRequest();
        request.setName("Werewolves");
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(FactionNotFoundException.class, () -> service.update(1L, request));
        verify(repository, never()).save(any());
    }

    // ===== delete =====

    @Test
    public void delete_whenFactionHasNoRoles_shouldCallDeleteById() {
        when(repository.findById(1L)).thenReturn(Optional.of(faction(1L, "Villagers")));
        when(gameRoleRepository.existsByFactionId(1L)).thenReturn(false);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    public void delete_whenFactionHasRoles_shouldThrowFactionHasRolesException() {
        when(repository.findById(1L)).thenReturn(Optional.of(faction(1L, "Villagers")));
        when(gameRoleRepository.existsByFactionId(1L)).thenReturn(true);

        assertThrows(FactionHasRolesException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    public void delete_whenIdNotExists_shouldThrowFactionNotFoundException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(FactionNotFoundException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(any());
    }
}
