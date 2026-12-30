package com.gametop.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gametop.model.DashboardStats;
import com.gametop.model.OrderStatus;
import com.gametop.config.ViewHelper;
import com.gametop.service.DashboardService;
import com.gametop.service.GameService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

/** Dashboard Admin (KF-16). */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController extends BaseController {

    private final DashboardService dashboardService;
    private final GameService gameService;
    private final ObjectMapper objectMapper;
    private final ViewHelper fmt;

    /** Warna tiap status untuk grafik donat (EnumMap via Map.of). */
    private static final Map<OrderStatus, String> STATUS_COLORS = Map.of(
            OrderStatus.PENDING_PAYMENT, "#fbbf24", OrderStatus.PAID, "#60a5fa",
            OrderStatus.PROCESSING, "#8b5cf6", OrderStatus.COMPLETED, "#34d399", OrderStatus.CANCELLED, "#fb7185");

    public AdminDashboardController(DashboardService dashboardService, GameService gameService,
                                    ObjectMapper objectMapper, ViewHelper fmt) {
        this.dashboardService = dashboardService;
        this.gameService = gameService;
        this.objectMapper = objectMapper;
        this.fmt = fmt;
    }

    @GetMapping
    public String dashboard(Model model) throws JsonProcessingException {
        DashboardStats stats = dashboardService.stats();
        List<Map<String, Object>> revenue = stats.dailyRevenue().entrySet().stream()
                .map(e -> Map.<String, Object>of("l", fmt.shortDate(e.getKey()), "v", e.getValue()))
                .toList();
        List<Map<String, Object>> statuses = stats.ordersByStatus().entrySet().stream()
                .map(e -> Map.<String, Object>of("l", e.getKey().getLabel(), "v", e.getValue(), "c", STATUS_COLORS.get(e.getKey())))
                .toList();
        model.addAttribute("stats", stats);
        model.addAttribute("revenueJson", objectMapper.writeValueAsString(revenue));
        model.addAttribute("statusJson", objectMapper.writeValueAsString(statuses));
        model.addAttribute("statusColors", STATUS_COLORS);
        model.addAttribute("perCategory", gameService.countPerCategory());
        return "admin/dashboard";
    }
}
