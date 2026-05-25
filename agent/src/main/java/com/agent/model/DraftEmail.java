package com.agent.model;

import lombok.Data;

@Data
public class DraftEmail {
    private String to;
    private String subject;
    private String body;
}