package com.suguna.config_as_code.repository;

import com.suguna.config_as_code.model.Config;
import com.suguna.config_as_code.model.ConfigVersions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigRepository extends JpaRepository<Config, Integer> {

    Optional<Config> findByKeyAndEnvironment(String key, String environment);
}
