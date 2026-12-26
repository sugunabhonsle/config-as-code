package com.suguna.config_as_code.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;
@Data
@AllArgsConstructor
public class ConfigDiffResponseDTO {
    private Integer id;
    private String key;
    private String environment;
    private Long fromVersion;
    private Long toVersion;
    boolean hasChanges;
    private Map<String, Long> summary;
    private List<ChangeDTO> changes;


}
