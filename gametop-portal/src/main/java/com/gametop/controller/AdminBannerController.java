package com.gametop.controller;

import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Banner;
import com.gametop.model.BannerTheme;
import com.gametop.model.Game;
import com.gametop.service.BannerService;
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

/** Kelola slide banner promo/event yang tampil bergeser di halaman utama. */
@Controller
@RequestMapping("/admin/banners")
public class AdminBannerController extends BaseController {

    private final BannerService bannerService;
    private final GameService gameService;
    private final CatalogImageService images;

    public AdminBannerController(BannerService bannerService, GameService gameService, CatalogImageService images) {
        this.bannerService = bannerService;
        this.gameService = gameService;
        this.images = images;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("banners", bannerService.all());
        return "admin/banners";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Banner b = new Banner();
        b.setSortOrder(bannerService.nextSortOrder());
        b.setButtonText("Top Up Sekarang");
        return form(model, b);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return form(model, bannerService.get(id));
    }

    private String form(Model model, Banner banner) {
        model.addAttribute("banner", banner);
        model.addAttribute("games", gameService.findAll());
        model.addAttribute("themes", BannerTheme.values());
        return "admin/banner-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id, @RequestParam(required = false) String tag,
                       @RequestParam String title, @RequestParam(required = false) String highlight,
                       @RequestParam(required = false) String description, @RequestParam(required = false) String buttonText,
                       @RequestParam(required = false) Long gameId, @RequestParam(required = false) String linkUrl,
                       @RequestParam(required = false) String imageUrl, @RequestParam(required = false) MultipartFile imageFile,
                       @RequestParam(defaultValue = "false") boolean showcase,
                       @RequestParam(defaultValue = "UNGU") BannerTheme theme, @RequestParam(defaultValue = "0") int sortOrder,
                       @RequestParam(defaultValue = "false") boolean active, Model model, RedirectAttributes ra) {
        try {
            Game game = gameId == null ? null : gameService.getById(gameId);
            String image = showcase ? null : images.storeOrKeep(imageFile, imageUrl, "banner", "imageFile");
            if (!showcase && (image == null || image.isBlank()) && game != null) image = game.getImageUrl();
            String link = (linkUrl == null || linkUrl.isBlank()) && game != null ? "/games/" + game.getId() : linkUrl;
            Banner saved = bannerService.save(id, tag, title, highlight, description, buttonText, link, image, theme, sortOrder, active);
            success(ra, "Banner '" + saved.getTitle() + "' berhasil disimpan.");
            return "redirect:/admin/banners";
        } catch (ValidationException e) {
            model.addAttribute("errors", e.getFieldErrors());
        } catch (BusinessRuleException e) {
            model.addAttribute("formError", e.getMessage());
        }
        Banner draft = new Banner();
        draft.setId(id);
        draft.setTag(tag);
        draft.setTitle(title);
        draft.setHighlight(highlight);
        draft.setDescription(description);
        draft.setButtonText(buttonText);
        draft.setLinkUrl(linkUrl);
        draft.setImageUrl(showcase ? null : imageUrl);
        draft.setTheme(theme);
        draft.setSortOrder(sortOrder);
        draft.setActive(active);
        return form(model, draft);
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Banner b = bannerService.toggle(id);
        success(ra, "Banner '" + b.getTitle() + "' " + (b.isActive() ? "ditampilkan." : "disembunyikan."));
        return "redirect:/admin/banners";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        bannerService.delete(id);
        success(ra, "Banner dihapus.");
        return "redirect:/admin/banners";
    }
}
