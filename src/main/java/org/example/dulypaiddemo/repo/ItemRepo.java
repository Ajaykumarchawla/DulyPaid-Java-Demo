package org.example.dulypaiddemo.repo;

import org.example.dulypaiddemo.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ItemRepo extends JpaRepository<ItemEntity, Long> {
    Optional<ItemEntity> findByRealmIdAndQboId(String realmId, String qboId);
}