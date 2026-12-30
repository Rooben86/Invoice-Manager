
package ru.a2ps.invoice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceAttachmentRepository
        extends JpaRepository<InvoiceAttachment, Long> {

    List<InvoiceAttachment> findByInvoiceIdOrderByUploadedAtDesc(Long invoiceId);

    Optional<InvoiceAttachment> findByIdAndInvoiceId(Long id, Long invoiceId);
}