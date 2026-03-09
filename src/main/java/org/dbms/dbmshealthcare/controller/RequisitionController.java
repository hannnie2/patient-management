package org.dbms.dbmshealthcare.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.dbms.dbmshealthcare.constants.RequisitionStatus;
import org.dbms.dbmshealthcare.dto.RequisitionCreateDto;
import org.dbms.dbmshealthcare.dto.RequisitionUpdateDto;
import org.dbms.dbmshealthcare.model.Requisition;
import org.dbms.dbmshealthcare.service.RequisitionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requisitions")
@Tag(name = "Requisition Controller", description = "API endpoints for managing requisitions")
public class RequisitionController {

  private final RequisitionService requisitionService;

  public RequisitionController(RequisitionService requisitionService) {
    this.requisitionService = requisitionService;
  }

  @Operation(summary = "Create a new requisition")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Requisition createRequisition(@RequestBody RequisitionCreateDto dto) {
    return requisitionService.createRequisition(dto);
  }

  @Operation(summary = "Get requisitions with optional filters")
  @GetMapping
  public List<Requisition> getRequisitions(
      @RequestParam(required = false) UUID medicalRecordId,
      @RequestParam(required = false) UUID userId,
      @RequestParam(required = false) RequisitionStatus status) {

    if (userId != null) {
      return requisitionService.getRequisitionsByUserId(userId);
    }
    if (medicalRecordId != null && status != null) {
      return requisitionService.getRequisitionsByMedicalRecordIdAndStatus(medicalRecordId, status);
    }
    if (medicalRecordId != null) {
      return requisitionService.getRequisitionsByMedicalRecordId(medicalRecordId);
    }
    if (status != null) {
      return requisitionService.getRequisitionsByStatus(status);
    }
    return requisitionService.getAllRequisitions();
  }

  @Operation(summary = "Get requisition by ID")
  @GetMapping("/{id}")
  public Requisition getRequisitionById(@PathVariable UUID id) {
    return requisitionService.getRequisitionById(id);
  }

  @Operation(summary = "Update requisition status and result")
  @PutMapping("/{id}")
  public Requisition updateRequisition(@PathVariable UUID id, @RequestBody RequisitionUpdateDto dto) {
    return requisitionService.updateRequisition(id, dto);
  }

  @Operation(summary = "Delete requisition")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteRequisition(@PathVariable UUID id) {
    requisitionService.deleteRequisition(id);
  }
}
