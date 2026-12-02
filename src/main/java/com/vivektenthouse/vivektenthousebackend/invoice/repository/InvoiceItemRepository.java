package com.vivektenthouse.vivektenthousebackend.invoice.repository;

import com.vivektenthouse.vivektenthousebackend.invoice.entity.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {

    List<InvoiceItem> findByInvoiceIdOrderByIdAsc(Long invoiceId);

    long countByInvoiceId(Long invoiceId);

    void deleteByInvoiceId(Long invoiceId);

    @Query("select sum(i.lineTotal) from InvoiceItem i where i.invoice.id = :invoiceId")
    BigDecimal sumLineTotalByInvoiceId(@Param("invoiceId") Long invoiceId);
}
