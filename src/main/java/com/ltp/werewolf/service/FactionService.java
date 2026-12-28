package com.ltp.werewolf.service;

import com.ltp.werewolf.exception.FactionHasRolesException;
import com.ltp.werewolf.exception.FactionNotFoundException;
import com.ltp.werewolf.repository.FactionRepository;
import com.ltp.werewolf.entity.Faction;
import com.ltp.werewolf.dto.FactionResponse;
import com.ltp.werewolf.dto.CreateFactionRequest;
import com.ltp.werewolf.dto.UpdateFactionRequest;
import com.ltp.werewolf.repository.GameRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class FactionService {
    private final FactionRepository repository;
    private final GameRoleRepository gameRoleRepository;

    public FactionService(FactionRepository repository, GameRoleRepository gameRoleRepository) {
        this.repository = repository;
        this.gameRoleRepository = gameRoleRepository;
    }

    public List<FactionResponse> findAll(){
        List<Faction> factions=repository.findAll();
        List<FactionResponse> result=new ArrayList<>();
        for (int i=0;i<factions.size();i++){
            Faction t=factions.get(i);
            result.add(toResponse(t));
        }
        return result;
    }

    public FactionResponse findById(Long id){
        Faction exist=repository.findById(id).orElseThrow(()->new FactionNotFoundException("Faction not found with id: " + id));
        return toResponse(exist);
    }
    @Transactional
    public FactionResponse create(CreateFactionRequest request ){
        Faction faction = new Faction();
        faction.setName(request .getName());
        Faction saved=repository.save(faction);
        return toResponse(saved);
    }
    @Transactional
    public FactionResponse update(Long id, UpdateFactionRequest request ){
        Faction exist=repository.findById(id).orElseThrow(()->new FactionNotFoundException("Faction not found with id: " + id));
        exist.setName(request .getName());
        Faction saved=repository.save(exist);
        return toResponse(saved);
    }
    @Transactional
    public void delete(Long id) {

        Faction exist=repository.findById(id).orElseThrow(()->new FactionNotFoundException("Faction not found with id: " + id));

        if (!gameRoleRepository.existsByFactionId(exist.getId())) {
            repository.deleteById(id);
        } else {
            throw new FactionHasRolesException("Faction with the id "+id+" still has roles");
        }


    }

    private FactionResponse toResponse (Faction faction){
        return new FactionResponse(faction.getId(),faction.getName());
    }
}


