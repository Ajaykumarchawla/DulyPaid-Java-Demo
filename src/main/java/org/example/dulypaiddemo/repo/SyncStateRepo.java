package org.example.dulypaiddemo.repo;

import org.example.dulypaiddemo.entity.SyncStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyncStateRepo extends JpaRepository<SyncStateEntity, String> {}
