package com.suguna.config_as_code.dto;

import ch.qos.logback.core.status.Status;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.suguna.config_as_code.model.ConfigVersions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VersionSummaryDTO {
    Long version;
    private ConfigVersions.Status status;
    String approvedBy;
    @JsonFormat(pattern="dd/MM/yyyy hh:mm:ss")
    LocalDateTime appliedAt;
    String rejectionReason;

}
