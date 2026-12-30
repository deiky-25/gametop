package com.gametop.model;

/** Admin — turunan User dengan hak akses pengelolaan aplikasi. */
public class Admin extends User {

    public Admin() {
        super(UserRole.ADMIN);
    }

    @Override
    public String getDashboardPath() {
        return "/admin";
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }
}
