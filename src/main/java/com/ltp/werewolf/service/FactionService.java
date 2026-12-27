package com.ltp.werewolf.service;

import com.ltp.werewolf.exception.FactionHasRolesException;
import com.ltp.werewolf.exception.FactionNotFoundException;
import com.ltp.werewolf.repository.FactionRepository;
import com.ltp.werewolf.entity.Faction;
import com.ltp.werewolf.dto.FactionResponse;
import com.ltp.werewolf.dto.CreateFactionRequest;
import com.ltp.werewolf.dto.UpdateFactionRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FactionService {
    private final FactionRepository repository;

    public FactionService(FactionRepository repository) {
        this.repository = repository;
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

    public FactionResponse create(CreateFactionRequest FactionRequest){
        Faction faction = new Faction();
        faction.setName(FactionRequest.getName());
        Faction saved=repository.save(faction);
        return toResponse(saved);
    }

    public FactionResponse update(Long id, UpdateFactionRequest FactionRequest){
        Faction exist=repository.findById(id).orElseThrow(()->new FactionNotFoundException("Faction not found with id: " + id));
        exist.setName(FactionRequest.getName());
        Faction saved=repository.save(exist);
        return toResponse(saved);
    }

    public void delete(Long id) {

        Faction exist=repository.findById(id).orElseThrow(()->new FactionNotFoundException("Faction not found with id: " + id));

        if (exist.getGameRoles().isEmpty()) {
            repository.deleteById(id);
        } else {
            throw new FactionHasRolesException("Faction with the id "+id+" still has roles");
        }


    }

    private FactionResponse toResponse (Faction faction){
        return new FactionResponse(faction.getId(),faction.getName());
    }
}


