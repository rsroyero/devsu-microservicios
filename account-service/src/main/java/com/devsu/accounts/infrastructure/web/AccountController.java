package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.application.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody AccountRequest request) {
        return WebMapper.toResponse(accountService.create(WebMapper.toCommand(request)));
    }

    @GetMapping
    public List<AccountResponse> findAll() {
        return accountService.findAll().stream().map(WebMapper::toResponse).toList();
    }

    @PutMapping("/{accountNumber}")
    public AccountResponse update(@PathVariable String accountNumber,
                                  @Valid @RequestBody AccountUpdateRequest request) {
        return WebMapper.toResponse(accountService.update(accountNumber, request.type(), request.active()));
    }
}
