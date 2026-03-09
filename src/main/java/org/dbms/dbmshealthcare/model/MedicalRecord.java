package org.dbms.dbmshealthcare.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.dbms.dbmshealthcare.model.pojo.Prescription;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "medical_records")
@SQLRestriction("deleted_at IS NULL")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
public class MedicalRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "patient_id", nullable = false)
  private UUID patientId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "patient_id", insertable = false, updatable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Patient patient;

  @Column(name = "provider_id", nullable = false)
  private UUID providerId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "provider_id", insertable = false, updatable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Provider provider;

  @NotBlank
  @Column(name = "visit_reason", nullable = false)
  private String visitReason;

  @NotBlank
  @Column(name = "patient_description", nullable = false)
  private String patientDescription;

  @Column
  private String notes;

  @Column(name = "final_diagnosis")
  private String finalDiagnosis;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "prescriptions", joinColumns = @JoinColumn(name = "medical_record_id"))
  private List<Prescription> prescriptions = new ArrayList<>();

  @Column(name = "billing_amount")
  private BigDecimal billingAmount;

  @CreationTimestamp
  @Column(name = "created_at", updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private Instant updatedAt;

  @Column(name = "deleted_at")
  private Instant deletedAt;

  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  @OneToMany(mappedBy = "medicalRecord", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<Payment> payments = new ArrayList<>();

  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  @OneToMany(mappedBy = "medicalRecord", fetch = FetchType.LAZY,  cascade = CascadeType.ALL)
  private List<Requisition> requisitions = new ArrayList<>();
}
