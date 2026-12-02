package com.vivektenthouse.vivektenthousebackend.invoice.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;

@Component
public class InvoiceNumberGenerator {

    private static final String INCREMENT_SEQUENCE_SQL = """
            INSERT INTO invoice_number_sequences (sequence_year, last_number)
            VALUES (?, LAST_INSERT_ID(1))
            ON DUPLICATE KEY UPDATE last_number = LAST_INSERT_ID(last_number + 1)
            """;

    private static final String LAST_INSERT_ID_SQL = "SELECT LAST_INSERT_ID()";

    private final JdbcTemplate jdbcTemplate;

    public InvoiceNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String generate(LocalDate invoiceDate) {
        int year = (invoiceDate == null ? LocalDate.now() : invoiceDate).getYear();
        jdbcTemplate.update(INCREMENT_SEQUENCE_SQL, year);

        Long sequence = jdbcTemplate.queryForObject(LAST_INSERT_ID_SQL, Long.class);
        if (sequence == null || sequence <= 0) {
            throw new IllegalStateException("Unable to generate an invoice number for year " + year);
        }

        return String.format(Locale.ROOT, "VTH-%d-%06d", year, sequence);
    }
}
