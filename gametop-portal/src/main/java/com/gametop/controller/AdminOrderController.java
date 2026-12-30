package com.gametop.controller;

import com.gametop.exception.BusinessRuleException;
import com.gametop.model.Order;
import com.gametop.model.OrderStatus;
import com.gametop.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gametop.exception.ValidationException;
import com.gametop.service.PaymentService;
import com.gametop.service.ProofStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.List;

/** Data pesanan, detail & perubahan status (KF-25 s.d. KF-27). */
@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController extends BaseController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final ProofStorageService proofStorage;

    public AdminOrderController(OrderService orderService, PaymentService paymentService, ProofStorageService proofStorage) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.proofStorage = proofStorage;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) OrderStatus status,
                       @RequestParam(defaultValue = "false") boolean verify, Model model) {
        List<Order> orders = verify ? paymentService.awaitingVerification() : orderService.search(q, status);
        model.addAttribute("verify", verify);
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("q", q);
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getById(id));
        model.addAttribute("steps", List.of(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID, OrderStatus.PROCESSING, OrderStatus.COMPLETED));
        return "admin/order-detail";
    }

    /** Foto bukti pembayaran yang diunggah pembeli. */
    @GetMapping("/{id}/proof")
    public ResponseEntity<Resource> proof(@PathVariable Long id) {
        return OrderController.proofResponse(orderService.getById(id), proofStorage);
    }

    /** Admin sudah mengecek mutasi rekening / saldo: pembayaran diterima, pesanan jadi Dibayar. */
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Order o = paymentService.approve(id);
            success(ra, "Pembayaran " + o.getOrderCode() + " diterima. Pesanan siap diproses.");
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    /** Bukti tidak sesuai: pembeli diberi alasan dan bisa mengunggah ulang. */
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String reason, RedirectAttributes ra) {
        try {
            Order o = paymentService.reject(id, reason);
            success(ra, "Bukti pembayaran " + o.getOrderCode() + " ditolak. Pembeli akan melihat alasannya.");
        } catch (ValidationException e) {
            validationError(ra, e);
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status,
                               @RequestParam(required = false) String back, RedirectAttributes ra) {
        try {
            Order o = orderService.updateStatus(id, status);
            success(ra, "Pesanan " + o.getOrderCode() + " -> " + o.getStatus().getLabel());
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:" + safeNext(back, "/admin/orders/" + id);
    }
}
