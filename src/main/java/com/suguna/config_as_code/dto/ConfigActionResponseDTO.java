package com.suguna.config_as_code.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.suguna.config_as_code.model.ConfigVersions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConfigActionResponseDTO {
    private  Integer id;
    private  String key;
    private String Environment;
    private  Long currentVersion;
    private Long processedVersion;
    private ConfigVersions.Status status;

    private String processedBy;
    @JsonFormat(pattern="dd/MM/yyyy hh:mm:ss")
    private LocalDateTime appliedAt;

    private String rejectionReason;
}
