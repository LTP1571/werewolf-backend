package com.ltp.werewolf.repository;

import com.ltp.werewolf.entity.Faction;
import com.ltp.werewolf.entity.GameRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GameRoleRepository extends JpaRepository<GameRole, Long> {

    @Query("select r from GameRole r join fetch r.faction")
    List<GameRole> findAllWithFaction();
    boolean existsByFactionId(Long factionId);
}
