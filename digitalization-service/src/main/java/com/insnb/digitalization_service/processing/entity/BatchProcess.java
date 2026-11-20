package com.insnb.digitalization_service.processing.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "lote_procesamiento",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_lote_trabajo_numero",
                        columnNames = {"trabajo_id", "numero_lote"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_lote_trabajo",
                        columnList = "trabajo_id"
                ),
                @Index(
                        name = "idx_lote_estado",
                        columnList = "estado"
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BatchProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajo_id", nullable = false)
    private JobProcess job;

    @Column(name = "numero_lote", nullable = false)
    @Min(1)
    private Integer numberBactch;

    @Column(name = "pagina_inicial", nullable = false)
    @Min(1)
    private Integer initialPage;

    @Column(name = "pagina_final", nullable = false)
    @Min(1)
    private Integer finalPage;

    @Column(name = "cantidad_paginas", nullable = false)
    @Min(1)
    private Integer countPage;

    @Column(name = "estado", nullable = false, length = 30)
    private String status = "PENDING";

    @Column(name = "fecha_creacion", nullable = false)
    private Instant creationDate;

    @Column(name = "fecha_inicio")
    private Instant beginDate;

    @Column(name = "fecha_fin")
    private Instant endDate;

    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = Instant.now();
        }
    }

}
