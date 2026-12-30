package com.gametop.service;

import com.gametop.dao.BannerDao;
import com.gametop.exception.ResourceNotFoundException;
import com.gametop.model.Banner;
import com.gametop.model.BannerTheme;
import org.springframework.stereotype.Service;

import java.util.List;

/** Mengelola slide banner promo/event di halaman utama. */
@Service
public class BannerService {

    private final BannerDao bannerDao;

    public BannerService(BannerDao bannerDao) {
        this.bannerDao = bannerDao;
    }

    public List<Banner> active() {
        return bannerDao.findActive();
    }

    public List<Banner> all() {
        return bannerDao.findAll();
    }

    public Banner get(Long id) {
        return bannerDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Banner", id));
    }

    public Banner save(Long id, String tag, String title, String highlight, String description, String buttonText,
                       String linkUrl, String imageUrl, BannerTheme theme, int sortOrder, boolean active) {
        Banner banner = id == null ? new Banner() : get(id);
        banner.update(tag, title, highlight, description, buttonText, linkUrl, imageUrl, theme, sortOrder, active);
        return bannerDao.save(banner);
    }

    public Banner toggle(Long id) {
        Banner banner = get(id);
        banner.toggleActive();
        return bannerDao.save(banner);
    }

    public void delete(Long id) {
        get(id);
        bannerDao.deleteById(id);
    }

    /** Nomor urut berikutnya untuk banner baru. */
    public int nextSortOrder() {
        return all().stream().mapToInt(Banner::getSortOrder).max().orElse(0) + 1;
    }
}
