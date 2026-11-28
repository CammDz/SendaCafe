package com.sendacafe.dto;

import com.sendacafe.model.CafeOrder;

public record OrderAuditRow(CafeOrder order, String preparationDuration) { }
