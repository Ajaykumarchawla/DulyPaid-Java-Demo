package org.example.dulypaiddemo.entity;


import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
@Entity
@Table(name = "invoice_lines")
public class InvoiceLineEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(name="invoice_id", nullable=false) private Long invoiceId; // FK → invoices.id
    @Column(name="line_num") private Integer lineNum;
    @Column(name="line_type") private String lineType;

    @Column(name="item_id") private Long itemId; // FK → items.id (nullable)

    private String description;
    private BigDecimal qty;
    @Column(name="unit_price") private BigDecimal unitPrice;
    private BigDecimal amount;
    @Column(name="tax_code") private String taxCode;

}
