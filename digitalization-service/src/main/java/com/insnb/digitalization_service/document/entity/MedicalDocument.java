package com.insnb.digitalization_service.document.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "documento_clinico",
        indexes = {
                @Index(name = "idx_documento_hash", columnList = "hash_sha256")
        }
)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre_original", nullable = false, length = 255)
    private String originalName;

    @Column(name = "nombre_almacenado", nullable = false, unique = true, length = 255)
    private String storageName;

    @Column(name = "tipo_mime", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "tamano_bytes", nullable = false)
    private Long bytesSize;

    @Column(name = "cantidad_paginas", nullable = false)
    private Integer quantityPage;

    @Column(name = "hash_sha256", nullable = false, length = 64, columnDefinition = "char(64)")
    private String hashSha256;

    @Column(name = "ruta_origen", nullable = false, columnDefinition = "text")
    private String sourcePath;

    @Column(name = "ruta_procesado", columnDefinition = "text")
    private String processPath;

    @Column(name = "fecha_registro", nullable = false)
    private Instant registerDate;

    @Column(name = "usuario_registro_id")
    private UUID userRegister;

    @PrePersist
    protected void onCreate() {
        if (registerDate == null) {
            registerDate = Instant.now();
        }
    }

}
