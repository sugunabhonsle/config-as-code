package com.suguna.config_as_code.dto;

import com.suguna.config_as_code.model.ConfigVersions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor

public class ConfigDetailDTO {
    private Integer id;
    private String key;
    private String environment;
    private Long currentVersion;
    private String value;

}


