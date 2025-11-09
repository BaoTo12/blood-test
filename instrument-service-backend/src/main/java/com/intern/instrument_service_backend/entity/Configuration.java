package com.intern.instrument_service_backend.entity;

import com.intern.instrument_service_backend.entity.status.ConfigScope;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "configurations")
@IdClass(Configuration.ConfigurationId.class)
public class Configuration {
    @Id
    @Column(nullable = false)
    private String key;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfigScope scope;

    @Id
    @Column(name = "instrument_model")
    private String instrumentModel;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String value; // Storing JSONB as String

    private Long version = 1L;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    // Composite primary key class
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class ConfigurationId implements Serializable {
        private String key;
        private ConfigScope scope;
        private String instrumentModel; // Must match the field name in Configuration

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ConfigurationId that = (ConfigurationId) o;
            return Objects.equals(key, that.key) &&
                    scope == that.scope &&
                    Objects.equals(instrumentModel, that.instrumentModel);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key, scope, instrumentModel);
        }
    }

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
