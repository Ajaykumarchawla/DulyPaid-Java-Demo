package org.example.dulypaiddemo.entity;


import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Getter @Setter
@Entity
@Table(name = "items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"realm_id","qbo_id"}))
public class ItemEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(name="realm_id", nullable=false) private String realmId;
    @Column(name="qbo_id",   nullable=false) private String qboId;

    private String name; private String sku;
    @Column(name="item_type")  private String itemType;
    @Column(name="unit_price") private java.math.BigDecimal unitPrice;
    private Boolean active;

    @Column(name="qbo_sync_token")   private String qboSyncToken;
    @Column(name="qbo_last_updated") private Instant qboLastUpdated;


    @Column(name="created_at") private Instant createdAt;
    @Column(name="updated_at") private Instant updatedAt;

    @PrePersist void onCreate(){ createdAt = updatedAt = Instant.now(); }
    @PreUpdate  void onUpdate(){ updatedAt = Instant.now(); }
}
