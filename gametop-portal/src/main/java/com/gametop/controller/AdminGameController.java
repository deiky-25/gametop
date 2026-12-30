package com.gametop.controller;

import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Game;
import com.gametop.service.CatalogImageService;
import com.gametop.service.GameService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CRUD data game (KF-17 s.d. KF-20). */
@Controller
@RequestMapping("/admin/games")
public class AdminGameController extends BaseController {

    private final GameService gameService;
    private final CatalogImageService images;

    public AdminGameController(GameService gameService, CatalogImageService images) {
        this.gameService = gameService;
        this.images = images;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("games", gameService.searchAll(q));
        model.addAttribute("prices", gameService.startingPrices());
        model.addAttribute("q", q);
        return "admin/games";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Game game = new Game();
        game.setImageUrl("/img/games/default.svg");
        model.addAttribute("game", game);
        model.addAttribute("categories", gameService.categories());
        return "admin/game-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("game", gameService.getById(id));
        model.addAttribute("categories", gameService.categories());
        return "admin/game-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id, @RequestParam String name, @RequestParam String publisher,
                       @RequestParam String category, @RequestParam(required = false) String description,
                       @RequestParam(required = false) String imageUrl, @RequestParam(required = false) String currencyName,
                       @RequestParam(required = false) String currencyIcon, @RequestParam(defaultValue = "false") boolean active,
                       @RequestParam(required = false) MultipartFile imageFile,
                       @RequestParam(required = false) MultipartFile currencyIconFile,
                       Model model, RedirectAttributes ra) {
        try {
            imageUrl = images.storeOrKeep(imageFile, imageUrl, "game", "imageFile");
            currencyIcon = images.storeOrKeep(currencyIconFile, currencyIcon, "currency", "currencyIconFile");
            Game saved = gameService.save(id, name, publisher, category, description, imageUrl, currencyName, currencyIcon, active);
            success(ra, "Game '" + saved.getName() + "' berhasil disimpan.");
            return "redirect:/admin/games";
        } catch (ValidationException e) {
            model.addAttribute("errors", e.getFieldErrors());
        } catch (BusinessRuleException e) {
            model.addAttribute("formError", e.getMessage());
        }
        Game draft = new Game();
        draft.setId(id);
        draft.setName(name);
        draft.setPublisher(publisher);
        draft.setCategory(category);
        draft.setDescription(description);
        draft.setImageUrl(imageUrl);
        draft.setCurrencyName(currencyName);
        draft.setCurrencyIcon(currencyIcon);
        draft.setActive(active);
        model.addAttribute("game", draft);
        model.addAttribute("categories", gameService.categories());
        return "admin/game-form";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Game g = gameService.toggle(id);
        success(ra, g.getName() + (g.isActive() ? " diaktifkan." : " dinonaktifkan."));
        return "redirect:/admin/games";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            gameService.delete(id);
            success(ra, "Game berhasil dihapus.");
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/admin/games";
    }
}
