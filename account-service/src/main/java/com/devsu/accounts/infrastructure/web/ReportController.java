package com.devsu.accounts.infrastructure.web;

import com.devsu.accounts.application.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Account statement (F4): {@code GET /api/reportes?fecha=2022-02-01,2022-02-10&cliente={customerId}}.
 * {@code fecha} is the date range, both days included, as two ISO dates separated by a comma.
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public List<StatementLineResponse> accountStatement(@RequestParam("fecha") String dateRange,
                                                        @RequestParam("cliente") String customerId) {
        String[] dates = dateRange.split(",");
        if (dates.length != 2) {
            throw invalidDateRange();
        }
        try {
            LocalDate from = LocalDate.parse(dates[0].trim());
            LocalDate to = LocalDate.parse(dates[1].trim());
            return reportService.accountStatement(customerId, from, to).stream()
                    .map(WebMapper::toResponse)
                    .toList();
        } catch (DateTimeParseException ex) {
            throw invalidDateRange();
        }
    }

    private static ResponseStatusException invalidDateRange() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "fecha must be two dates separated by a comma: yyyy-MM-dd,yyyy-MM-dd");
    }
}
