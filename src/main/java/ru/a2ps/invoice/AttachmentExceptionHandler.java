package ru.a2ps.invoice;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class AttachmentExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSizeExceeded(
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        String invoiceId = request.getParameter("invoiceId");

        redirectAttributes.addFlashAttribute(
                "attachmentError",
                "The file is too large. Maximum allowed size is 20 MB."
        );

        if (invoiceId != null && invoiceId.matches("\\d+")) {
            return "redirect:/invoice/edit/" + invoiceId;
        }

        return "redirect:/";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleInvalidAttachment(
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        String invoiceId = request.getParameter("invoiceId");

        redirectAttributes.addFlashAttribute(
                "attachmentError",
                "The file content does not match its extension. Please select a valid file."
        );

        if (invoiceId != null && invoiceId.matches("\\d+")) {
            return "redirect:/invoice/edit/" + invoiceId;
        }

        return "redirect:/";
    }
}