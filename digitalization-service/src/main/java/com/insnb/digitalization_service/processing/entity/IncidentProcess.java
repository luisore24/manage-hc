package com.insnb.digitalization_service.processing.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "incidencia_procesamiento",
        indexes = {
                @Index(
                        name = "idx_incidencia_trabajo",
                        columnList = "trabajo_id"
                ),
                @Index(
                        name = "idx_incidencia_lote",
                        columnList = "lote_id"
                ),
                @Index(
                        name = "idx_incidencia_ejecucion",
                        columnList = "ejecucion_id"
                ),
                @Index(
                        name = "idx_incidencia_resuelta",
                        columnList = "resuelta"
                )
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajo_id", nullable = false)
    private JobProcess jobProcess;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lote_id")
    private BatchProcess batchProcess;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ejecucion_id")
    private ExecutionProcess executionProcess;

    @Column(name = "codigo_error", nullable = false, length = 100)
    private String errorCode;

    @Column(name = "tipo", nullable = false, length = 50)
    private String type;

    @Column(name = "severidad", nullable = false, length = 20)
    private String severity;

    @Column(name = "mensaje", nullable = false, columnDefinition = "text")
    private String message;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "detalle", columnDefinition = "jsonb")
    private JsonNode detail;

    @Column(name = "reintentable", nullable = false)
    private Boolean retryable = false;

    @Column(name = "resuelta", nullable = false)
    private Boolean solved = false;

    @Column(name = "fecha_ocurrencia", nullable = false)
    private Instant ocurrenceDate;

    @Column(name = "fecha_resolucion")
    private Instant resolutionDate;

    @Column(name = "detalle_resolucion", columnDefinition = "text")
    private String detailResolution;

    @PrePersist
    protected void onCreate() {
        if (ocurrenceDate == null) {
            ocurrenceDate = Instant.now();
        }
    }

}
