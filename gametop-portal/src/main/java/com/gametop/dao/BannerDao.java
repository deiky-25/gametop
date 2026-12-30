package com.gametop.dao;

import com.gametop.model.Banner;

import java.util.List;

public interface BannerDao extends CrudDao<Banner, Long> {
    /** Banner aktif, urut sesuai nomor urutan, untuk carousel halaman utama. */
    List<Banner> findActive();
}
