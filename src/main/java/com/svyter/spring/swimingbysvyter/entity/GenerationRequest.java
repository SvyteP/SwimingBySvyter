package com.svyter.spring.swimingbysvyter.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "generation_requests")
public class GenerationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "state")
    private String state;

   @ManyToOne
   @JoinColumn(name = "customer_id")
   private Customers customers;

    public GenerationRequest() {

    }
    public GenerationRequest(String state, Customers customers) {
        this.state = state;
        this.customers = customers;
    }
}
