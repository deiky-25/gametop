package com.gametop.controller;

import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Game;
import com.gametop.model.TopUpProduct;
import com.gametop.service.CatalogImageService;
import com.gametop.service.GameService;
import com.gametop.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/** CRUD produk top-up (KF-21 s.d. KF-24). */
@Controller
@RequestMapping("/admin/products")
public class AdminProductController extends BaseController {

    private final ProductService productService;
    private final GameService gameService;
    private final CatalogImageService images;

    public AdminProductController(ProductService productService, GameService gameService, CatalogImageService images) {
        this.productService = productService;
        this.gameService = gameService;
        this.images = images;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long gameId, Model model) {
        List<TopUpProduct> products = gameId == null ? productService.findAll() : productService.findByGame(gameId);
        model.addAttribute("products", products);
        model.addAttribute("games", gameService.findAll());
        model.addAttribute("gameId", gameId);
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long gameId, Model model) {
        TopUpProduct p = new TopUpProduct();
        if (gameId != null) p.setGame(gameService.getById(gameId));
        p.setActive(true);
        return form(model, p, null);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        TopUpProduct p = productService.getById(id);
        return form(model, p, p.getPrice().toBigInteger().toString());
    }

    private String form(Model model, TopUpProduct product, String priceText) {
        model.addAttribute("product", product);
        model.addAttribute("priceText", priceText);
        model.addAttribute("games", gameService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id, @RequestParam(required = false) Long gameId,
                       @RequestParam(required = false) String variant, @RequestParam String productName,
                       @RequestParam String nominal, @RequestParam String price,
                       @RequestParam(required = false) String description, @RequestParam(required = false) String iconUrl,
                       @RequestParam(defaultValue = "false") boolean active,
                       @RequestParam(required = false) MultipartFile iconFile,
                       @RequestParam(defaultValue = "false") boolean removeIcon,
                       Model model, RedirectAttributes ra) {
        if (removeIcon) iconUrl = null;
        try {
            iconUrl = images.storeOrKeep(iconFile, iconUrl, "product", "iconFile");
            TopUpProduct saved = productService.save(id, gameId, variant, productName, nominal, price, description, iconUrl, active);
            success(ra, "Produk '" + saved.getProductName() + "' berhasil disimpan.");
            return "redirect:/admin/products?gameId=" + saved.getGame().getId();
        } catch (ValidationException e) {
            model.addAttribute("errors", e.getFieldErrors());
        } catch (BusinessRuleException e) {
            model.addAttribute("formError", e.getMessage());
        }
        TopUpProduct draft = new TopUpProduct();
        draft.setId(id);
        if (gameId != null) {
            Game g = new Game();
            g.setId(gameId);
            draft.setGame(g);
        }
        draft.setVariant(variant);
        draft.setIconUrl(iconUrl);
        draft.setProductName(productName);
        draft.setNominal(nominal);
        draft.setDescription(description);
        draft.setActive(active);
        draft.setPrice(BigDecimal.ZERO);
        return form(model, draft, price);
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        TopUpProduct p = productService.toggle(id);
        success(ra, p.getProductName() + (p.isActive() ? " diaktifkan." : " dinonaktifkan."));
        return "redirect:/admin/products?gameId=" + p.getGame().getId();
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        TopUpProduct p = productService.getById(id);
        try {
            productService.delete(id);
            success(ra, "Produk dihapus.");
        } catch (BusinessRuleException e) {
            error(ra, e.getMessage());
        }
        return "redirect:/admin/products?gameId=" + p.getGame().getId();
    }
}
