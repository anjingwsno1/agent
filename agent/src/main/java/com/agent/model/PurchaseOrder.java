package com.agent.model;

import lombok.Data;

@Data
public class PurchaseOrder {
    private String poId;
    private int amount;
    private String currency;
    private String owner;
    private String status;
}