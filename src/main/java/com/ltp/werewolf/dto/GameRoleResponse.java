package com.ltp.werewolf.dto;



public class GameRoleResponse {
    private Long id;
    private String name;
    private FactionResponse faction;

    public GameRoleResponse(Long id, String name, FactionResponse faction) {
        this.id = id;
        this.name = name;
        this.faction = faction;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public FactionResponse getFaction() {
        return faction;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFaction(FactionResponse faction) {
        this.faction = faction;
    }
}
