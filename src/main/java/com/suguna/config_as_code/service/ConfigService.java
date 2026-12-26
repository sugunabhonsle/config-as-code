package com.suguna.config_as_code.service;

import com.suguna.config_as_code.dto.*;
import com.suguna.config_as_code.model.Config;
import com.suguna.config_as_code.model.ConfigVersions;
import com.suguna.config_as_code.repository.ConfigRepository;
import com.suguna.config_as_code.repository.ConfigVersionsRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static java.time.LocalDateTime.*;


@Service

public class ConfigService {


    private final ConfigVersionsRepository configversionsrepository;
    private final ConfigRepository configrepository;
//    private final ConfigVersions configVersions;

    public ConfigService(ConfigVersionsRepository configversionsrepository, ConfigRepository configrepository, ConfigVersions configVersions) {
        this.configversionsrepository = configversionsrepository;
        this.configrepository = configrepository;
//        this.configVersions = configVersions;
    }

    public ConfigResponseDTO createConfig(ConfigRequestDTO config) {
        Config configs = new Config();
        configs.setKey(config.getKey());
        configs.setEnvironment(config.getEnvironment());
        configs.setCurrentVersion(1L);

        configs.setStatus(Config.Status.ACTIVE);
        Config createdConfig = configrepository.save(configs);


        ConfigVersions v1 = new ConfigVersions();
        v1.setConfig(configs);
        v1.setValue(config.getValue());
        v1.setVersion(1L);
        v1.setApprovedBy("System");
        v1.setStatus(ConfigVersions.Status.ACTIVE);
        v1.setAppliedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        ConfigVersions createdConfigVersions = configversionsrepository.save(v1);

        System.out.println(createdConfigVersions.getAppliedAt());
        return new ConfigResponseDTO(
                createdConfig.getId(),
                createdConfig.getKey(),
                createdConfig.getEnvironment(),
                createdConfig.getCurrentVersion(),
                ConfigVersions.Status.ACTIVE

        );


    }

    public UploadResponseDTO uploadConfig(ConfigRequestDTO request) {

        Config config = configrepository.findByKeyAndEnvironment(request.getKey(), request.getEnvironment()).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Config not found"));
        if(configversionsrepository.existsByConfigIdAndStatus(config.getId(),ConfigVersions.Status.PENDING)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A change is already pending");

        }
          Long nextVersion = configversionsrepository.findTopByConfigIdOrderByVersionDesc(config.getId())
                  .map(v->v.getVersion()+1).orElse(1L);

        ConfigVersions v2 = new ConfigVersions();
        v2.setConfig(config);
        v2.setVersion(nextVersion);
        v2.setStatus(ConfigVersions.Status.PENDING);
        v2.setValue(request.getValue());

        ConfigVersions uploadConfigVersions = configversionsrepository.save(v2);

        return new UploadResponseDTO(
                uploadConfigVersions.getId(),
                uploadConfigVersions.getConfig().getKey(),
                uploadConfigVersions.getConfig().getEnvironment(),
                uploadConfigVersions.getConfig().getCurrentVersion(),
                nextVersion,
                uploadConfigVersions.getStatus()

        );

    }

    public ConfigDetailDTO getConfigById(int id) {
        Config config = configrepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Config not found with Id : " + id));
        return toDetail(config);
    }

    public List<ConfigDetailDTO> getAllConfigs() {
        return configrepository.findAll().stream().map(this::toDetail).toList();
    }

    private ConfigDetailDTO toDetail(Config config) {
        ConfigVersions result = configversionsrepository
                .findByConfigIdAndStatus(config.getId(), ConfigVersions.Status.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No Active Version for config id" + config.getId()));

        return new ConfigDetailDTO(
                config.getId(),
                config.getKey(),
                config.getEnvironment(),
                config.getCurrentVersion(),
                result.getValue()


        );
    }

    public ConfigHistoryResponseDTO getAllHistory(int id) {
        List<ConfigVersions> results = configversionsrepository.findByConfigIdOrderByVersionDesc(id);
        List<VersionSummaryDTO> versionsummary = new ArrayList<>();

        Config config = new Config();
        Config configs = configrepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Config not found with Id : " + id));
        config.setId(configs.getId());
        config.setKey(configs.getKey());
        config.setEnvironment(configs.getEnvironment());
        config.setCurrentVersion(configs.getCurrentVersion());

        for(ConfigVersions res : results){
            versionsummary.add(new VersionSummaryDTO(
                    res.getVersion(),
                    res.getStatus(),
                    res.getApprovedBy(),
                    res.getAppliedAt(),
                    res.getRejectionReason()
            ));

        }

    return new ConfigHistoryResponseDTO(
            config.getId(),
            config.getKey(),
            config.getEnvironment(),
            config.getCurrentVersion(),
            versionsummary
          );
    }
}
