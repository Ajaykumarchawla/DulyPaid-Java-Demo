package org.example.dulypaiddemo.entity;


import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "sync_state")
public class SyncStateEntity {
    @Id
    @Column(name="realm_id") private String realmId;  // PK

    @Column(name="last_success_utc") private Instant lastSuccessUtc;
}

