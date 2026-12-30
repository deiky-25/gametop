package com.gametop.controller;

import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.PaymentFailedException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Customer;
import com.gametop.model.Order;
import com.gametop.model.OrderStatus;
import com.gametop.model.Payment;
import com.gametop.model.PaymentType;
import com.gametop.model.QrisPayment;
import com.gametop.model.User;
import com.gametop.service.OrderService;
import com.gametop.service.PaymentService;
import com.gametop.service.ProofStorageService;
import com.gametop.service.QrCodeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Checkout, pesanan, pembayaran, & riwayat transaksi (KF-11 s.d. KF-15). */
@Controller
public class OrderController extends BaseController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final QrCodeService qrCodeService;
    private final ProofStorageService proofStorage;

    public OrderController(OrderService orderService, PaymentService paymentService, QrCodeService qrCodeService,
                           ProofStorageService proofStorage) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.qrCodeService = qrCodeService;
        this.proofStorage = proofStorage;
    }

    /** Ringkasan pesanan sebelum disimpan (KF-11). */
    @GetMapping("/checkout")
    public String checkout(@RequestParam Long gameId, @RequestParam(required = false) Long productId,
                           @RequestParam(required = false) String playerId, @RequestParam(required = false) String serverId,
                           @RequestParam(required = false) String nickname, @RequestParam(required = false) String contactPhone,
                           HttpServletRequest request, Model model, RedirectAttributes ra) {
        try {
            Order preview = orderService.preview(currentCustomer(request), gameId, productId, playerId, serverId, nickname, contactPhone);
            model.addAttribute("order", preview);
            return "checkout";
        } catch (ValidationException e) {
            validationError(ra, e);
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return backToGame(ra, gameId, productId, playerId, serverId, nickname, contactPhone);
    }

    /** Menyimpan pesanan ke database (KF-12). */
    @PostMapping("/orders")
    public String create(@RequestParam Long gameId, @RequestParam Long productId, @RequestParam String playerId,
                         @RequestParam(required = false) String serverId, @RequestParam(required = false) String nickname,
                         @RequestParam(required = false) String contactPhone,
                         HttpServletRequest request, RedirectAttributes ra) {
        try {
            Customer customer = currentCustomer(request);
            Order order = orderService.create(customer, gameId, productId, playerId, serverId, nickname, contactPhone);
            success(ra, "Pesanan " + order.getOrderCode() + " dibuat. Pilih metode pembayaran.");
            return "redirect:/orders/" + order.getOrderCode() + "/pay";
        } catch (ValidationException e) {
            validationError(ra, e);
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return backToGame(ra, gameId, productId, playerId, serverId, nickname, contactPhone);
    }

    private String backToGame(RedirectAttributes ra, Long gameId, Long productId, String playerId, String serverId,
                              String nickname, String contactPhone) {
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("productId", productId);
        form.put("playerId", playerId);
        form.put("serverId", serverId);
        form.put("nickname", nickname);
        form.put("contactPhone", contactPhone);
        ra.addFlashAttribute("form", form);
        return "redirect:/games/" + gameId;
    }

    /**
     * Halaman pembayaran: jika instruksi bayar masih aktif tampilkan instruksinya (nomor VA, QRIS, dsb.),
     * jika belum ada / kedaluwarsa / ?ganti=1 tampilkan pilihan metode.
     */
    @GetMapping("/orders/{code}/pay")
    public String paymentPage(@PathVariable String code, @RequestParam(defaultValue = "false") boolean ganti,
                              HttpServletRequest request, Model model) {
        Order order = orderService.getForUser(code, currentUser(request));
        if (!order.isAwaitingPayment()) return "redirect:/orders/" + order.getOrderCode();
        Payment payment = order.getPayment();
        if (payment != null && payment.isWaitingVerification()) return "redirect:/orders/" + order.getOrderCode();
        boolean showInstruction = payment != null && payment.isActive() && !ganti;
        model.addAttribute("order", order);
        model.addAttribute("payment", payment);
        model.addAttribute("showInstruction", showInstruction);
        model.addAttribute("paymentTypes", PaymentType.values());
        model.addAttribute("defaultPhone", order.getContactPhone());
        return "payment";
    }

    /** Langkah 1: pilih metode -> sistem membuat instruksi pembayaran. */
    @PostMapping("/orders/{code}/pay")
    public String pay(@PathVariable String code, @RequestParam(required = false) PaymentType method,
                      @RequestParam(required = false) String channel, @RequestParam(required = false) String phoneNumber,
                      HttpServletRequest request, RedirectAttributes ra) {
        try {
            Payment p = paymentService.createPayment(code, currentUser(request), method, channel, phoneNumber);
            success(ra, "Instruksi pembayaran " + p.getChannelLabel() + " dibuat. Selesaikan sebelum batas waktu.");
            return "redirect:/orders/" + code + "/pay";
        } catch (ValidationException e) {
            validationError(ra, e);
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/orders/" + code + "/pay?ganti=true";
    }

    /** Langkah 2: pembeli sudah membayar -> unggah bukti, lalu menunggu verifikasi Admin. */
    @PostMapping("/orders/{code}/pay/confirm")
    public String confirm(@PathVariable String code, @RequestParam(required = false) MultipartFile proof,
                          HttpServletRequest request, RedirectAttributes ra) {
        try {
            paymentService.submitProof(code, currentUser(request), proof);
            success(ra, "Bukti pembayaran terkirim. Admin akan memeriksanya, status pesanan berubah setelah diverifikasi.");
            return "redirect:/orders/" + code;
        } catch (PaymentFailedException e) {
            error(ra, e.getMessage());
            return "redirect:/orders/" + code + "/pay?ganti=true";
        } catch (ValidationException e) {
            validationError(ra, e);
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/orders/" + code + "/pay";
    }

    /** Foto bukti pembayaran milik pesanan ini (hanya pemilik pesanan). */
    @GetMapping("/orders/{code}/proof")
    public ResponseEntity<Resource> proof(@PathVariable String code, HttpServletRequest request) {
        Order order = orderService.getForUser(code, currentUser(request));
        return proofResponse(order, proofStorage);
    }

    static ResponseEntity<Resource> proofResponse(Order order, ProofStorageService storage) {
        Payment p = order.getPayment();
        Path file = p == null ? null : storage.resolve(p.getProofImage());
        if (file == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(storage.mediaType(p.getProofImage())))
                .cacheControl(CacheControl.noStore()).body(new FileSystemResource(file));
    }

    /** Gambar QR untuk pembayaran QRIS (SVG dibuat dari isi QRIS). */
    @GetMapping(value = "/orders/{code}/qris.svg")
    public ResponseEntity<String> qris(@PathVariable String code, HttpServletRequest request) {
        Order order = orderService.getForUser(code, currentUser(request));
        if (!(order.getPayment() instanceof QrisPayment qris) || qris.getQrPayload() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.valueOf("image/svg+xml"))
                .cacheControl(CacheControl.noStore()).body(qrCodeService.toSvg(qris.getQrPayload()));
    }

    /** Detail transaksi (KF-15). */
    @GetMapping("/orders/{code}")
    public String detail(@PathVariable String code, HttpServletRequest request, Model model) {
        Order order = orderService.getForUser(code, currentUser(request));
        model.addAttribute("order", order);
        model.addAttribute("steps", List.of(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID, OrderStatus.PROCESSING, OrderStatus.COMPLETED));
        return "order-detail";
    }

    @PostMapping("/orders/{code}/cancel")
    public String cancel(@PathVariable String code, HttpServletRequest request, RedirectAttributes ra) {
        try {
            orderService.cancelByCustomer(code, currentUser(request));
            success(ra, "Pesanan dibatalkan.");
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/orders/" + code;
    }

    /** Riwayat transaksi milik customer yang login (KF-14). */
    @GetMapping("/transactions")
    public String history(HttpServletRequest request, Model model) {
        User user = currentUser(request);
        if (user.isAdmin()) return "redirect:/admin/orders";
        List<Order> orders = orderService.history(user);
        model.addAttribute("orders", orders);
        model.addAttribute("summary", orderService.historySummary(orders));
        model.addAttribute("statuses", OrderStatus.values());
        return "transactions";
    }
}
