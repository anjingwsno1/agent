package com.agent.model;

import lombok.Data;

@Data
public class Invoice {
    private String invoiceId;
    private String vendor;
    private int amount;
    private String currency;
    private String status;
    private String poId;
    private String blockReason;
}