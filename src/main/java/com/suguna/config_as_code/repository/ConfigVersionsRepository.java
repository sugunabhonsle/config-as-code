package com.suguna.config_as_code.repository;

import com.suguna.config_as_code.model.ConfigVersions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConfigVersionsRepository extends JpaRepository<ConfigVersions, Integer> {

   Optional<ConfigVersions> findByConfigIdAndStatus(Integer id, ConfigVersions.Status status);

   Optional<ConfigVersions> findTopByConfigIdOrderByVersionDesc(Integer configId);

   boolean existsByConfigIdAndStatus(Integer configId, ConfigVersions.Status status);

   List<ConfigVersions> findByConfigIdOrderByVersionDesc(Integer id);
}
