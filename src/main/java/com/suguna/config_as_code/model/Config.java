package com.suguna.config_as_code.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Component
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Config {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String key;
    private String environment;
    @OneToMany(mappedBy = "config")
    private List<ConfigVersions> configversions;
    private Long currentVersion;
    public enum Status {
        ACTIVE, INACTIVE, PENDING, REJECTED;
    }
    @Enumerated(EnumType.STRING)
    private Status status;


}
