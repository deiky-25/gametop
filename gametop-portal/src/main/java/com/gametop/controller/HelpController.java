package com.gametop.controller;

import com.gametop.config.SessionKeys;
import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.ValidationException;
import com.gametop.model.PaymentType;
import com.gametop.model.TicketTopic;
import com.gametop.model.User;
import com.gametop.service.SupportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/** Pusat Bantuan: FAQ, panduan pembayaran, dan tiket pertanyaan ke Admin. */
@Controller
public class HelpController extends BaseController {

    private final SupportService supportService;

    public HelpController(SupportService supportService) {
        this.supportService = supportService;
    }

    @GetMapping("/bantuan")
    public String help(@RequestParam(required = false) String order, HttpServletRequest request, Model model) {
        model.addAttribute("topics", TicketTopic.values());
        model.addAttribute("paymentTypes", PaymentType.values());
        if (request.getAttribute(SessionKeys.CURRENT_USER) instanceof User user) {
            model.addAttribute("tickets", supportService.forUser(user));
        }
        if (!model.containsAttribute("form") && order != null) {
            model.addAttribute("form", Map.of("orderCode", order, "topic", "ORDER"));
        }
        return "bantuan";
    }

    @PostMapping("/bantuan/tiket")
    public String submit(@RequestParam(required = false) TicketTopic topic, @RequestParam(required = false) String orderCode,
                         @RequestParam(required = false) String message, HttpServletRequest request, RedirectAttributes ra) {
        try {
            var t = supportService.create(currentUser(request), topic, orderCode, message);
            success(ra, "Pertanyaan terkirim dengan nomor tiket " + t.getTicketCode() + ". Balasan Admin muncul di halaman ini.");
            return "redirect:/bantuan#tiket-saya";
        } catch (ValidationException e) {
            validationError(ra, e);
            Map<String, Object> form = new LinkedHashMap<>();
            form.put("topic", topic == null ? "" : topic.name());
            form.put("orderCode", orderCode);
            form.put("message", message);
            ra.addFlashAttribute("form", form);
        }
        return "redirect:/bantuan#kirim";
    }

    @PostMapping("/bantuan/tiket/{id}/close")
    public String close(@PathVariable Long id, HttpServletRequest request, RedirectAttributes ra) {
        try {
            supportService.close(id, currentUser(request));
            success(ra, "Tiket ditandai selesai. Terima kasih!");
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/bantuan#tiket-saya";
    }
}
