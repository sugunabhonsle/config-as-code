package com.suguna.config_as_code.dto;

import com.suguna.config_as_code.model.ConfigVersions;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
public class ChangeDTO {
    String path;
    public enum ChangeType{
        ADDED, REMOVED, CHANGED;
    }
    @Enumerated(EnumType.STRING)
    private ChangeType type;
    private List<String> oldValue;
    private List<String> newValue;
}
