package com.suguna.config_as_code.dto;

import lombok.Data;

@Data
public class ConfigRequestDTO {
    private String key;
    private String environment;
    private String value;


}
