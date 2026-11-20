package com.insnb.digitalization_service.processing.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "ejecucion_procesamiento",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_ejecucion_lote_intento",
                        columnNames = {"lote_id", "numero_intento"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_ejecucion_lote",
                        columnList = "lote_id"
                ),
                @Index(
                        name = "idx_ejecucion_estado",
                        columnList = "estado"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lote_id", nullable = false)
    private BatchProcess batch;

    @Column(name = "numero_intento", nullable = false)
    @Min(1)
    private Integer tryNumber;

    @Column(name = "request_id_externo", unique = true, length = 100)
    private String requestIdExtern;

    @Column(name = "estado", nullable = false, length = 30)
    private String status = "PENDING";

    @Column(name = "worker_id", length = 100)
    private String workerId;

    @Column(name = "fecha_inicio")
    private Instant beginDate;

    @Column(name = "fecha_fin")
    private Instant endDate;

    @Column(name = "duracion_ms")
    private Long durationMs;

    @Column(name = "mensaje_error", columnDefinition = "text")
    private String errorMessage;

}
