package com.svyter.spring.swimingbysvyter.entity;

import com.svyter.spring.swimingbysvyter.dto.CustomersGetDTO;
import com.svyter.spring.swimingbysvyter.helpers.RequestStatuses;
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
    private RequestStatuses state;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customers customers;

    public GenerationRequest() {

    }

    public GenerationRequest(RequestStatuses state, Customers customers) {
        this.state = state;
        this.customers = customers;
    }

    @Override
    public String toString() {
        return "GenerationRequest{" +
                "id=" + id +
                ", state=" + state +
                ", customers=" + CustomersGetDTO.convertCustomersToModel(customers) +
                '}';
    }
}
