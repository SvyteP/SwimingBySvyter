package com.svyter.spring.swimingbysvyter.repo;

import com.svyter.spring.swimingbysvyter.entity.Customers;
import com.svyter.spring.swimingbysvyter.entity.GenerationRequest;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface GenerationRequestRepo extends CrudRepository<GenerationRequest, Long> {
    Optional<GenerationRequest> findByCustomers(Customers customers);

    GenerationRequest findByIdAndCustomers_Id(Long id, Long customers_id);
}
