package com.peps.mattress.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_records")
public class Production {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MattressType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MattressSize size;

    @Column(name = "production_time")
    private LocalDateTime productionTime;

    private Double efficiency;

    // Constructors
    public Production() {}

    public Production(MattressType type, MattressSize size, Double efficiency) {
        this.type = type;
        this.size = size;
        this.productionTime = LocalDateTime.now();
        this.efficiency = efficiency;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MattressType getType() { return type; }
    public void setType(MattressType type) { this.type = type; }

    public MattressSize getSize() { return size; }
    public void setSize(MattressSize size) { this.size = size; }

    public LocalDateTime getProductionTime() { return productionTime; }
    public void setProductionTime(LocalDateTime productionTime) { this.productionTime = productionTime; }

    public Double getEfficiency() { return efficiency; }
    public void setEfficiency(Double efficiency) { this.efficiency = efficiency; }
}



