package com.ltp.werewolf.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateGameRoleRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotNull
    private Long factionId;

    public String getName() {
        return name;
    }

    public Long getFactionId() {
        return factionId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFactionId(Long factionId) {
        this.factionId = factionId;
    }
}
