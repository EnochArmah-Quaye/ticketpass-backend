package com.ticketpass.ticketpass_api.entity;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ticket_types")
@Getter
@Setter
@NoArgsConstructor
public class TicketType {

    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "event_id", nullable = false, updatable = false) private UUID eventId;
    @Column(nullable = false) private String name;
    @Column(name = "price_pesewas", nullable = false) private long pricePesewas;
    @Column(name = "quantity_total", nullable = false) private int quantityTotal;
    @Column(name = "quantity_sold", nullable = false, insertable = false, updatable = false)
            private int quantitySold;
    @Column(name = "sales_start", nullable = false) private Instant salesStart;
    @Column(name = "sales_end", nullable = false) private Instant salesEnd;
    @Version private long version;
    public int available() { return quantityTotal - quantitySold; }
}
