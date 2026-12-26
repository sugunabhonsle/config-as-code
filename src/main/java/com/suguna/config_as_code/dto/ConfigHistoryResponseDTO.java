package com.suguna.config_as_code.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ConfigHistoryResponseDTO {
    private Integer id;
    private String key;
    private String environment;
    private Long currentVersion;
    private  List<VersionSummaryDTO> versions;
}
