package com.ltp.werewolf.service;

import com.ltp.werewolf.exception.FactionNotFoundException;
import com.ltp.werewolf.repository.FactionRepository;
import com.ltp.werewolf.exception.GameRoleNotFoundException;
import com.ltp.werewolf.repository.GameRoleRepository;
import com.ltp.werewolf.entity.Faction;
import com.ltp.werewolf.entity.GameRole;
import com.ltp.werewolf.dto.FactionResponse;
import com.ltp.werewolf.dto.GameRoleResponse;
import com.ltp.werewolf.dto.CreateGameRoleRequest;
import com.ltp.werewolf.dto.UpdateGameRoleRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GameRoleService {
    private final GameRoleRepository repository;
    private final FactionRepository factionRepository;

    public GameRoleService(GameRoleRepository repository, FactionRepository factionRepository) {

        this.repository = repository;
        this.factionRepository = factionRepository;
    }


    public List<GameRoleResponse> findAll() {
        List<GameRole> gameRoles = repository.findAllWithFaction();
        List<GameRoleResponse> result = new ArrayList<>();
        for (int i = 0; i < gameRoles.size(); i++) {
            GameRole t = gameRoles.get(i);
            result.add(toResponse(t));
        }
        return result;
    }

    public GameRoleResponse findById(Long id) {
        GameRole exist = repository.findById(id).
                orElseThrow(() -> new GameRoleNotFoundException("Game role not found with id: " + id));
        return toResponse(exist);
    }
    @Transactional
    public GameRoleResponse create(CreateGameRoleRequest request) {
        GameRole gameRole = new GameRole();
        gameRole.setName(request.getName());
        Faction exist = factionRepository.
                findById(request.getFactionId()).
                orElseThrow(() -> new FactionNotFoundException("Faction not found with id: " + request.getFactionId()));
        gameRole.setFaction(exist);
        repository.save(gameRole);
        return toResponse(gameRole);
    }
    @Transactional
    public GameRoleResponse update(Long id, UpdateGameRoleRequest request){
        GameRole exist1 = repository.
                findById(id).
                orElseThrow(() -> new GameRoleNotFoundException("Game role not found with id: " + id));
        exist1.setName(request.getName());
        Faction exist = factionRepository.
                findById(request.getFactionId()).
                orElseThrow(() -> new FactionNotFoundException("Faction not found with id: " + request.getFactionId()));
        exist1.setFaction(exist);
        repository.save(exist1);
        return toResponse(exist1);

    }
    @Transactional
    public void delete(Long id){
        boolean result=repository.existsById(id);

        if (result){
            repository.deleteById(id);
        }
        else {
            throw new GameRoleNotFoundException("Game role not found with id: " + id);
        }

    }


    private FactionResponse toFactionResponse(Faction faction) {
        return new FactionResponse(faction.getId(), faction.getName());
    }


    private GameRoleResponse toResponse(GameRole gameRole) {
        return new GameRoleResponse(gameRole.getId(), gameRole.getName(), toFactionResponse(gameRole.getFaction()));
    }


}
