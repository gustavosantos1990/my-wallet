package com.ebanx.mywallet.model.entity;

import com.ebanx.mywallet.model.ennumeration.EventEntityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventEntityType type;

    @Column(name = "correlation_id", nullable = false)
    private UUID correlationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;

    @Column(nullable = false)
    @NotNull
    private long amount;

    public static EventEntity from(
            final UUID correlationId,
            final EventEntityType eventEntityType,
            final AccountEntity account,
            final Long amount) {
        final EventEntity entity = new EventEntity();
        entity.setCorrelationId(correlationId);
        entity.setType(eventEntityType);
        entity.setAccount(account);
        entity.setAmount(amount);
        return entity;
    }

}
