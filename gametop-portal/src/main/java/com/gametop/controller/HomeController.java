package com.gametop.controller;

import com.gametop.exception.ResourceNotFoundException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Game;
import com.gametop.model.Order;
import com.gametop.service.BannerService;
import com.gametop.service.DashboardService;
import com.gametop.service.GameService;
import com.gametop.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Halaman utama, katalog, cek transaksi, leaderboard, kalkulator (KF-01, KF-02). */
@Controller
public class HomeController extends BaseController {

    private final GameService gameService;
    private final OrderService orderService;
    private final DashboardService dashboardService;
    private final BannerService bannerService;

    public HomeController(GameService gameService, OrderService orderService, DashboardService dashboardService,
                          BannerService bannerService) {
        this.gameService = gameService;
        this.orderService = orderService;
        this.dashboardService = dashboardService;
        this.bannerService = bannerService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Game> games = gameService.searchActive(null, null);
        model.addAttribute("popular", gameService.popular(8));
        model.addAttribute("banners", bannerService.active());
        model.addAttribute("games", games);
        model.addAttribute("categories", gameService.categories());
        model.addAttribute("prices", gameService.startingPrices());
        model.addAttribute("stats", dashboardService.publicStats());
        return "index";
    }

    @GetMapping("/games")
    public String catalog(@RequestParam(required = false) String q,
                          @RequestParam(required = false) String category, Model model) {
        model.addAttribute("games", gameService.searchActive(q, category));
        model.addAttribute("categories", gameService.categories());
        model.addAttribute("prices", gameService.startingPrices());
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        return "catalog";
    }

    @GetMapping("/track")
    public String track(@RequestParam(required = false) String code, Model model) {
        model.addAttribute("code", code);
        if (code != null && !code.isBlank()) {
            try {
                Order order = orderService.getByCode(code);
                model.addAttribute("order", order);
            } catch (ResourceNotFoundException | ValidationException e) {
                model.addAttribute("notFound", e.getMessage());
            }
        }
        return "track";
    }

    @GetMapping("/leaderboard")
    public String leaderboard(@RequestParam(defaultValue = "30") int period, Model model) {
        int days = List.of(1, 7, 30, 0).contains(period) ? period : 30;
        model.addAttribute("period", days);
        model.addAttribute("entries", orderService.leaderboard(10, days));
        model.addAttribute("topGames", dashboardService.topGames(5));
        return "leaderboard";
    }

    @GetMapping("/calculator")
    public String calculator() {
        return "calculator";
    }
}
