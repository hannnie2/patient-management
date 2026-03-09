package org.dbms.dbmshealthcare.model.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prescription {

  @Column(name = "medicine_name")
  private String medicineName;

  @Column(name = "dosage")
  private String dosage;

  @Column(name = "frequency")
  private String frequency;
}
