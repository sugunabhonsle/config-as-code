package com.suguna.config_as_code.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.suguna.config_as_code.dto.ChangeDTO;
import com.suguna.config_as_code.dto.ConfigActionResponseDTO;
import com.suguna.config_as_code.dto.ConfigDiffResponseDTO;
import com.suguna.config_as_code.model.Config;
import com.suguna.config_as_code.model.ConfigVersions;
import com.suguna.config_as_code.repository.ConfigRepository;
import com.suguna.config_as_code.repository.ConfigVersionsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DiffService {
    private final ConfigVersionsRepository configversionsrepository;
    private final ConfigRepository configrepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DiffService(ConfigVersionsRepository configversionsrepository, ConfigRepository configrepository) {
        this.configversionsrepository = configversionsrepository;
        this.configrepository = configrepository;
    }

    public ConfigDiffResponseDTO diffConfigById(int id) throws JsonProcessingException {
//        List<ConfigDiffResponseDTO> diff = new ArrayList<>();

        ConfigVersions active = configversionsrepository
                .findByConfigIdAndStatus(id, ConfigVersions.Status.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No Active Version for config id" + id));

        ConfigVersions pending = configversionsrepository
                .findByConfigIdAndStatus(id, ConfigVersions.Status.PENDING)
                .orElseThrow(() -> new IllegalStateException("No Pending Version for config id" + id));

        Map<String, List<String>> activeMap = toPermissionMap(active.getValue());
        Map<String, List<String>> pendingMap = toPermissionMap(pending.getValue());


        Config config = configrepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Config not found with Id : " + id));




        List<ChangeDTO> responses = computeDiff(activeMap, pendingMap);
        Map<ChangeDTO.ChangeType, Long> counts = responses.stream()
                                                 .filter(s -> s.getType() != null)
                                                 .collect(Collectors.groupingBy(ChangeDTO::getType, Collectors.counting()));
        Long added = counts.getOrDefault(ChangeDTO.ChangeType.ADDED, 0L);
        Long removed = counts.getOrDefault(ChangeDTO.ChangeType.REMOVED, 0L);
        Long changed = counts.getOrDefault(ChangeDTO.ChangeType.CHANGED, 0L);


        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("Added",added);
        summary.put("Changed",changed);
        summary.put("Removed",removed);


        return new ConfigDiffResponseDTO(id,config.getKey(),config.getEnvironment(),active.getVersion(), pending.getVersion(),!responses.isEmpty(), summary, responses);

                // diff.add(new ConfigDiffResponseDTO(id,config.getKey(),config.getEnvironment(),active.getVersion(), pending.getVersion(),responses.isEmpty(), summary, (ChangeDTO) responses));



    }

    private Map<String, List<String>> toPermissionMap(String json) throws JsonProcessingException {
        Map<String, List<String>> map = new HashMap<>();
        JsonNode root = objectMapper.readTree(json);
        for (JsonNode p : root.get("permissions")) {
            String name = p.get("permission").asText();
            List<String> roles = new ArrayList<>();
            for (JsonNode r : p.get("roles")) {
                roles.add(r.asText());
            }
            Collections.sort(roles);          // so the order doesn't matter
            map.put(name, roles);
        }
        return map;
    }

    private List<ChangeDTO> computeDiff(Map<String, List<String>> activeMap, Map<String, List<String>> pendingMap) {
          List<ChangeDTO> changes = new ArrayList<>();

          Set<String> allKeys = new HashSet<>(activeMap.keySet());
          allKeys.addAll(pendingMap.keySet());

          for(String key : allKeys){
              List<String> oldValue = activeMap.get(key);
              List<String> newValue = pendingMap.get(key);

              if(oldValue != null && newValue == null){

                  changes.add(new ChangeDTO("permissions."+key, ChangeDTO.ChangeType.REMOVED, oldValue, newValue));
              }
              else if(newValue != null && oldValue == null){

                  changes.add(new ChangeDTO("permissions."+key, ChangeDTO.ChangeType.ADDED, oldValue, newValue));
              }
              else if(oldValue != null && !oldValue.equals(newValue)){
                  changes.add(new ChangeDTO("permissions."+key, ChangeDTO.ChangeType.CHANGED, oldValue, newValue));
              }

        }
    return changes;

    }

    public ConfigActionResponseDTO applyConfig(int id, String approvedBy) {

        ConfigVersions pending = configversionsrepository
                .findByConfigIdAndStatus(id, ConfigVersions.Status.PENDING)
                .orElseThrow(() -> new IllegalStateException("No Pending Version for config id" + id));

        ConfigVersions active = configversionsrepository
                .findByConfigIdAndStatus(id, ConfigVersions.Status.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No Active Version for config id" + id));


        pending.setStatus(ConfigVersions.Status.ACTIVE);
        pending.setApprovedBy(approvedBy);
        pending.setAppliedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));

        active.setStatus(ConfigVersions.Status.INACTIVE);

        configversionsrepository.save(pending);
        configversionsrepository.save(active);

        Config config = configrepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Config not found with Id : " + id));
        config.setCurrentVersion(pending.getVersion());
        configrepository.save(config);


        return new ConfigActionResponseDTO(
            config.getId(),
            config.getKey(),
            config.getEnvironment(),
            active.getVersion(),
            pending.getVersion(),
            pending.getStatus(),
            pending.getApprovedBy(),
            pending.getAppliedAt(),
            pending.getRejectionReason()
            );


        }
    public ConfigActionResponseDTO rejectConfig(int id, String rejectedBy, String rejectionReason) {


        ConfigVersions pending = configversionsrepository
                .findByConfigIdAndStatus(id, ConfigVersions.Status.PENDING)
                .orElseThrow(() -> new IllegalStateException("No Pending Version for config id" + id));

        ConfigVersions active = configversionsrepository
                .findByConfigIdAndStatus(id, ConfigVersions.Status.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No Active Version for config id" + id));


        pending.setStatus(ConfigVersions.Status.REJECTED);
        pending.setApprovedBy(rejectedBy);
        pending.setAppliedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        pending.setRejectionReason(rejectionReason);

        configversionsrepository.save(pending);

        Config config = configrepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Config not found with Id : " + id));


        return new ConfigActionResponseDTO(
                config.getId(),
                config.getKey(),
                config.getEnvironment(),
                active.getVersion(),
                pending.getVersion(),
                pending.getStatus(),
                pending.getApprovedBy(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                pending.getRejectionReason()
        );


    }


}


