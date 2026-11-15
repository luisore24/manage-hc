package com.insnb.digitalization_service.configuration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "configuracion_digitalizacion",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_configuracion_nombre_version",
                        columnNames = {"nombre", "version"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_configuracion_nombre",
                        columnList = "nombre"
                ),
                @Index(
                        name = "idx_configuracion_activa",
                        columnList = "activa"
                )
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigDigitalization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String name;

    @Column(name = "descripcion", columnDefinition = "text")
    private String description;

    @Column(name = "version", nullable = false)
    private Integer version;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configuracion", nullable = false, columnDefinition = "jsonb")
    private JsonNode configuration;

    @Column(name = "activa", nullable = false)
    private Boolean active = true;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant creationDate;

    @Column(name = "fecha_actualizacion")
    private Instant updateDate;

    @Column(name = "usuario_actualizacion_id")
    private UUID updateUser;

    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = Instant.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateDate = Instant.now();
    }

}
