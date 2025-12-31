package org.example.dulypaiddemo.entity;


import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter @Setter
@Entity
@Table(name = "invoices",
        uniqueConstraints = @UniqueConstraint(columnNames = {"realm_id","qbo_id"}))
public class InvoiceEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(name="realm_id", nullable=false) private String realmId;
    @Column(name="qbo_id",   nullable=false) private String qboId;

    @Column(name="doc_number") private String docNumber;

    @Column(name="customer_id") private Long customerId; // FK (SET NULL)

    @Column(name="txn_date") private LocalDate txnDate;
    @Column(name="due_date") private LocalDate dueDate;

    @Column(name="total_amt") private BigDecimal totalAmt;
    private BigDecimal balance;
    private String currency;
    private String status;


    @Column(name="qbo_sync_token")   private String qboSyncToken;
    @Column(name="qbo_last_updated") private Instant qboLastUpdated;

    @Column(name="created_at") private Instant createdAt;
    @Column(name="updated_at") private Instant updatedAt;

    @PrePersist void onCreate(){ createdAt = updatedAt = Instant.now(); }
    @PreUpdate  void onUpdate(){ updatedAt = Instant.now(); }
}