package com.devsu.customers.infrastructure.web;

import com.devsu.customers.application.service.CustomerService;
import com.devsu.customers.domain.model.Customer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        Customer created = customerService.create(CustomerWebMapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{customerId}")
                .buildAndExpand(created.getCustomerId())
                .toUri();
        return ResponseEntity.created(location).body(CustomerWebMapper.toResponse(created));
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return customerService.findAll().stream().map(CustomerWebMapper::toResponse).toList();
    }

    @GetMapping("/{customerId}")
    public CustomerResponse findById(@PathVariable String customerId) {
        return CustomerWebMapper.toResponse(customerService.findByCustomerId(customerId));
    }

    @PutMapping("/{customerId}")
    public CustomerResponse update(@PathVariable String customerId,
                                   @Valid @RequestBody CustomerRequest request) {
        return CustomerWebMapper.toResponse(
                customerService.update(customerId, CustomerWebMapper.toCommand(request)));
    }

    @PatchMapping("/{customerId}")
    public CustomerResponse patch(@PathVariable String customerId,
                                  @Valid @RequestBody CustomerPatchRequest request) {
        return CustomerWebMapper.toResponse(
                customerService.patch(customerId, CustomerWebMapper.toCommand(request)));
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> delete(@PathVariable String customerId) {
        customerService.delete(customerId);
        return ResponseEntity.noContent().build();
    }
}
