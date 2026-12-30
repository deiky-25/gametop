package com.gametop.controller;

import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.ValidationException;
import com.gametop.model.TicketStatus;
import com.gametop.service.SupportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin: membaca dan membalas tiket Bantuan dari pengguna. */
@Controller
@RequestMapping("/admin/support")
public class AdminSupportController extends BaseController {

    private final SupportService supportService;

    public AdminSupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) TicketStatus status, Model model) {
        model.addAttribute("tickets", supportService.list(status));
        model.addAttribute("counts", supportService.countByStatus());
        model.addAttribute("status", status);
        model.addAttribute("statuses", TicketStatus.values());
        return "admin/support";
    }

    @PostMapping("/{id}/reply")
    public String reply(@PathVariable Long id, @RequestParam(required = false) String reply, RedirectAttributes ra) {
        try {
            var t = supportService.reply(id, reply);
            success(ra, "Balasan untuk tiket " + t.getTicketCode() + " terkirim.");
        } catch (ValidationException e) {
            validationError(ra, e);
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/admin/support#t" + id;
    }

    @PostMapping("/{id}/close")
    public String close(@PathVariable Long id, HttpServletRequest request, RedirectAttributes ra) {
        var t = supportService.close(id, currentUser(request));
        success(ra, "Tiket " + t.getTicketCode() + " ditandai selesai.");
        return "redirect:/admin/support";
    }
}
