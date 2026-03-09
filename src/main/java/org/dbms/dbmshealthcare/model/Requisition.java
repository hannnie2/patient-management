package org.dbms.dbmshealthcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.dbms.dbmshealthcare.constants.RequisitionStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "requisitions")
@SQLRestriction("deleted_at IS NULL")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
public class Requisition {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "medical_record_id", nullable = false)
  private UUID medicalRecordId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "medical_record_id", insertable = false, updatable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private MedicalRecord medicalRecord;

  @Column(name = "test_name", nullable = false)
  private String testName;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private RequisitionStatus status = RequisitionStatus.PENDING;

  @Column(name = "result_description")
  private String resultDescription;

  @Column(name = "result_conclusion")
  private String resultConclusion;

  @Column(name = "result_reported_at")
  private Instant resultReportedAt;

  @CreationTimestamp
  @Column(name = "requested_at", updatable = false)
  private Instant requestedAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private Instant updatedAt;

  @Column(name = "deleted_at")
  private Instant deletedAt;
}
