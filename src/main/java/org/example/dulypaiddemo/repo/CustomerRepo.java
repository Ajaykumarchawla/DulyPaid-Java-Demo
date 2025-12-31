package org.example.dulypaiddemo.repo;



import org.example.dulypaiddemo.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepo extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByRealmIdAndQboId(String realmId, String qboId);
}