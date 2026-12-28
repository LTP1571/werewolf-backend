package com.ltp.werewolf.service;

import com.ltp.werewolf.dto.CreateGameRoleRequest;
import com.ltp.werewolf.dto.GameRoleResponse;
import com.ltp.werewolf.dto.UpdateGameRoleRequest;
import com.ltp.werewolf.entity.Faction;
import com.ltp.werewolf.entity.GameRole;
import com.ltp.werewolf.exception.FactionNotFoundException;
import com.ltp.werewolf.exception.GameRoleNotFoundException;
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
public class GameRoleServiceTest {
    @Mock
    private GameRoleRepository repository;
    @Mock
    private FactionRepository factionRepository;
    @InjectMocks
    private GameRoleService service;

    private static Faction faction(Long id, String name) {
        Faction faction = new Faction();
        faction.setId(id);
        faction.setName(name);
        return faction;
    }

    private static GameRole gameRole(Long id, String name, Faction faction) {
        GameRole gameRole = new GameRole();
        gameRole.setId(id);
        gameRole.setName(name);
        gameRole.setFaction(faction);
        return gameRole;
    }

    // ===== findAll =====

    @Test
    public void findAll_shouldReturnListOfGameRoleResponse() {
        Faction villagers = faction(1L, "Villagers");
        when(repository.findAllWithFaction())
                .thenReturn(List.of(gameRole(10L, "Seer", villagers), gameRole(11L, "Witch", villagers)));

        List<GameRoleResponse> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).getId());
        assertEquals("Seer", result.get(0).getName());
        assertEquals(11L, result.get(1).getId());
        assertEquals("Villagers", result.get(1).getFaction().getName());
    }

    // ===== findById =====

    @Test
    public void findById_whenIdExists_shouldReturnGameRoleResponse() {
        when(repository.findById(2L))
                .thenReturn(Optional.of(gameRole(2L, "Seer", faction(1L, "Villagers"))));

        GameRoleResponse result = service.findById(2L);

        assertEquals(2L, result.getId());
        assertEquals("Seer", result.getName());
        assertEquals("Villagers", result.getFaction().getName());
    }

    @Test
    public void findById_whenIdNotExists_shouldThrowGameRoleNotFoundException() {
        when(repository.findById(80L)).thenReturn(Optional.empty());

        assertThrows(GameRoleNotFoundException.class, () -> service.findById(80L));
    }

    // ===== create =====

    @Test
    public void create_whenHasFaction_shouldReturnGameRoleResponse() {
        CreateGameRoleRequest request = new CreateGameRoleRequest();
        request.setName("Seer");
        request.setFactionId(1L);
        when(factionRepository.findById(1L)).thenReturn(Optional.of(faction(1L, "Villagers")));

        GameRoleResponse response = service.create(request);

        assertEquals("Seer", response.getName());
        assertEquals(1L, response.getFaction().getId());
        assertEquals("Villagers", response.getFaction().getName());
        verify(repository).save(any(GameRole.class));
    }

    @Test
    public void create_whenHasNoFaction_shouldThrowFactionNotFoundException() {
        CreateGameRoleRequest request = new CreateGameRoleRequest();
        request.setName("Seer");
        request.setFactionId(1L);
        when(factionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(FactionNotFoundException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    // ===== update =====

    @Test
    public void update_whenGameRoleAndFactionExist_shouldReturnGameRoleResponse() {
        GameRole exist = gameRole(1L, "Seer", faction(2L, "Villagers"));
        UpdateGameRoleRequest request = new UpdateGameRoleRequest();
        request.setName("Alpha Wolf");
        request.setFactionId(5L);
        when(repository.findById(1L)).thenReturn(Optional.of(exist));
        when(factionRepository.findById(5L)).thenReturn(Optional.of(faction(5L, "Werewolves")));

        GameRoleResponse response = service.update(1L, request);

        assertEquals(1L, response.getId());
        assertEquals("Alpha Wolf", response.getName());
        assertEquals(5L, response.getFaction().getId());
        verify(repository).save(exist);
    }

    @Test
    public void update_whenGameRoleNotExists_shouldThrowGameRoleNotFoundException() {
        UpdateGameRoleRequest request = new UpdateGameRoleRequest();
        request.setName("Seer");
        request.setFactionId(5L);
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(GameRoleNotFoundException.class, () -> service.update(1L, request));
        verify(factionRepository, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    public void update_whenFactionNotExists_shouldThrowFactionNotFoundException() {
        GameRole exist = gameRole(1L, "Seer", faction(1L, "Villagers"));
        UpdateGameRoleRequest request = new UpdateGameRoleRequest();
        request.setName("Seer");
        request.setFactionId(99L);
        when(repository.findById(1L)).thenReturn(Optional.of(exist));
        when(factionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(FactionNotFoundException.class, () -> service.update(1L, request));
        verify(repository, never()).save(any());
    }

    // ===== delete =====

    @Test
    public void delete_whenGameRoleExists_shouldCallDeleteById() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    public void delete_whenGameRoleNotExists_shouldThrowGameRoleNotFoundException() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThrows(GameRoleNotFoundException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(any());
    }
}
