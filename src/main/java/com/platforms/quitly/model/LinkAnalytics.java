package com.platforms.quitly.model;


import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.List;
import java.util.UUID;

@Table
public class LinkAnalytics {
    @Id
    private UUID id;

    private List<String> countries;

    private int clicks;
}
