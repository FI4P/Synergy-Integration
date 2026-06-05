package com.fiap.ods9.synergy_integration.dto;

public record ReadingPayloadDTO(String sampleCode, String equipmentModel, String rawData, Long medicalProcedureId) {}