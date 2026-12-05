package com.proyojon.shop;

public class Main {
    public static void main(String[] args) {
        com.proyojon.shop.data.Db.init();
        System.out.println(com.proyojon.shop.data.Repo.Stats.kpis());
    }
}
