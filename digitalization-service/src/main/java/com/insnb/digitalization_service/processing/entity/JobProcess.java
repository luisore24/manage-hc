package com.insnb.digitalization_service.processing.entity;

import com.insnb.digitalization_service.document.entity.MedicalDocument;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "trabajo_procesamiento",
        indexes = {
                @Index(name = "idx_trabajo_documento", columnList = "documento_id"),
                @Index(name = "idx_trabajo_estado", columnList = "estado"),
                @Index(
                        name = "idx_trabajo_estado_fecha",
                        columnList = "estado, fecha_solicitud"
                )
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "documento_id", nullable = false)
    private MedicalDocument medicalDocument;

    @Column(name = "origen", nullable = false, length = 20)
    private String source;

    @Column(name = "estado", nullable = false, length = 30)
    private String status = "PENDING";

    @Column(name = "paginas_a_procesar", nullable = false)
    private Integer pagesToProcess;

    @Column(name = "paginas_por_lote", nullable = false)
    private Integer pagesByBatch;

    @Column(
            name = "umbral_confianza",
            nullable = false,
            precision = 5,
            scale = 4
    )
    private BigDecimal rangeConfidence;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configuracion_snapshot", nullable = false, columnDefinition = "jsonb")
    private JsonNode snapshotConfiguration;

    @Column(name = "prioridad", nullable = false)
    private Short priority = 5;

    @Column(name = "fecha_solicitud", nullable = false)
    private Instant requestDate;

    @Column(name = "fecha_inicio")
    private Instant beginDate;

    @Column(name = "fecha_fin")
    private Instant endDate;

    @Column(name = "usuario_solicitud_id")
    private UUID requestUser;

    @PrePersist
    protected void onCreate() {
        if (requestDate == null) {
            requestDate = Instant.now();
        }
    }

}
