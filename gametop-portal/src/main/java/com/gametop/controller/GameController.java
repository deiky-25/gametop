package com.gametop.controller;

import com.gametop.dao.GameAccountDao;
import com.gametop.model.Customer;
import com.gametop.model.Game;
import com.gametop.model.TopUpProduct;
import com.gametop.model.User;
import com.gametop.service.GameService;
import com.gametop.config.SessionKeys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.stream.Collectors;

/** Detail game + pilihan produk top-up (KF-03, KF-04, KF-09, KF-10). */
@Controller
public class GameController extends BaseController {

    private final GameService gameService;
    private final GameAccountDao accountDao;

    public GameController(GameService gameService, GameAccountDao accountDao) {
        this.gameService = gameService;
        this.accountDao = accountDao;
    }

    @GetMapping({"/games/{id}", "/games/{id}/{slug}"})
    public String detail(@PathVariable Long id,
                         @RequestParam(required = false) String playerId, @RequestParam(required = false) String serverId,
                         @RequestParam(required = false) String nickname, @RequestParam(required = false) Long productId,
                         @RequestParam(required = false) String contactPhone,
                         HttpServletRequest request, Model model) {
        Game game = gameService.getAvailable(id);
        List<TopUpProduct> products = game.getProducts();
        // Kelompokkan produk per varian (Diamonds, Weekly Diamond Pass, Starlight, ...).
        // Varian mata uang utama ditaruh paling depan, varian lain mengikuti urutan harga termurahnya.
        Map<String, List<TopUpProduct>> variants = products.stream()
                .sorted(Comparator.comparing((TopUpProduct p) -> !p.isCurrencyVariant()).thenComparing(TopUpProduct::getPrice))
                .collect(Collectors.groupingBy(TopUpProduct::getVariant, LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("game", game);
        model.addAttribute("products", products);
        model.addAttribute("variants", variants);
        model.addAttribute("related", gameService.searchActive(null, game.getCategory()).stream()
                .filter(g -> !g.getId().equals(id)).limit(4).toList());
        model.addAttribute("prices", gameService.startingPrices());

        // ID game yang pernah dipakai customer ini, untuk diisi sekali klik
        Object current = request.getAttribute(SessionKeys.CURRENT_USER);
        if (current instanceof Customer c) {
            model.addAttribute("savedAccounts", accountDao.findSavedByCustomer(c.getId(), id, 5));
        }
        // Nomor WhatsApp diisi otomatis dari profil (bisa diubah)
        if (current instanceof User u && u.getPhoneNumber() != null) {
            model.addAttribute("profilePhone", u.getPhoneNumber());
        }
        // Tombol "Beli lagi" mengirim data pesanan lama lewat query string
        if (!model.containsAttribute("form") && (playerId != null || productId != null || contactPhone != null)) {
            Map<String, Object> form = new LinkedHashMap<>();
            form.put("productId", productId);
            form.put("playerId", playerId);
            form.put("serverId", serverId);
            form.put("nickname", nickname);
            form.put("contactPhone", contactPhone);
            model.addAttribute("form", form);
        }
        return "game";
    }
}
