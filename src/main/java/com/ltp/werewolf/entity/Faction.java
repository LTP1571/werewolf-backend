package com.ltp.werewolf.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;


@Entity
public class Faction {
    @GeneratedValue
    @Id
    private Long id;
    @Column(nullable = false)
    private String name;
    @OneToMany(mappedBy = "faction")
    private List<GameRole> gameRoles = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<GameRole> getGameRoles() {

        return gameRoles;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGameRoles(List<GameRole> gameRoles) {
        this.gameRoles = gameRoles;
    }


}
