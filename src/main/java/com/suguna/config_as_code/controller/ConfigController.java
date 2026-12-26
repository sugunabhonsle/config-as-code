package com.suguna.config_as_code.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.suguna.config_as_code.dto.*;
import com.suguna.config_as_code.service.ConfigService;
import com.suguna.config_as_code.service.DiffService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ConfigController {

    private final ConfigService configservice;
    private final DiffService diffservice;

    public ConfigController(ConfigService configservice, DiffService diffservice) {
        this.configservice = configservice;
        this.diffservice = diffservice;
    }

    @GetMapping("/")
    public String greet() {
        return "Hello Sugu, Yes girlieee you're gonna do it!!!";
    }

    @PostMapping("/configs")
    public ResponseEntity<ConfigResponseDTO> createConfig(@RequestBody ConfigRequestDTO config) {

        ConfigResponseDTO response = configservice.createConfig(config);
        System.out.println("Yayyy");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/configs/upload")
    public ResponseEntity<UploadResponseDTO> uploadConfig(@RequestBody ConfigRequestDTO config) {
        UploadResponseDTO response = configservice.uploadConfig(config);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/configs/{id}")
    public ResponseEntity<ConfigDetailDTO> getConfigById(@PathVariable int id) {
        ConfigDetailDTO response = configservice.getConfigById(id);
        return ResponseEntity.status(HttpStatus.FOUND)
                .body(response);
    }

    @GetMapping("/configs")
    public ResponseEntity<List<ConfigDetailDTO>> getAllConfigs() {
        List<ConfigDetailDTO> response = configservice.getAllConfigs();
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/configs/{id}/diff")
    public ResponseEntity<ConfigDiffResponseDTO> diffConfigById(@PathVariable int id) throws JsonProcessingException {
        ConfigDiffResponseDTO response = diffservice.diffConfigById(id);
        return ResponseEntity.status(HttpStatus.FOUND)
                .body(response);
    }

    @PostMapping("/configs/{id}/approve")
    public ResponseEntity<ConfigActionResponseDTO> applyConfig(@PathVariable int id, @Valid @RequestBody ApplyRequestDTO request) {
        ConfigActionResponseDTO response = diffservice.applyConfig(id, request.getApprovedBy());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(response);
    }
    @PostMapping("/configs/{id}/reject")
    public ResponseEntity<ConfigActionResponseDTO> rejectConfig(@PathVariable int id, @Valid @RequestBody RejectRequestDTO request) {
        ConfigActionResponseDTO response = diffservice.rejectConfig(id, request.getApprovedBy(), request.getRejectionReason());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(response);
    }
    @GetMapping("/configs/{id}/history")
    public ResponseEntity<ConfigHistoryResponseDTO> getConfigHistory(@PathVariable int id){
        ConfigHistoryResponseDTO response = configservice.getAllHistory(id);
        return ResponseEntity.status(HttpStatus.OK)
                             .body(response);


    }
}
