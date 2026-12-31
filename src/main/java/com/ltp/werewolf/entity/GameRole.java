package com.ltp.werewolf.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
public class GameRole {
    @GeneratedValue
    @Id
    private Long id;
    @NotBlank
    private String name;
    @JoinColumn(name = "faction_id", nullable = false) //bảng game_role sẽ có một cột tên faction_id
    @ManyToOne //nhiều GameRole trỏ về một Faction
    private Faction faction;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Faction getFaction() {
        return faction;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFaction(Faction faction) {
        this.faction = faction;
    }
}
