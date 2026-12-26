package com.suguna.config_as_code.dto;

import com.suguna.config_as_code.model.Config;
import com.suguna.config_as_code.model.ConfigVersions;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class ConfigResponseDTO {
    private Integer id;
    private String key;
    private String environment;
    private Long currentVersion;

    private ConfigVersions.Status status;


}
