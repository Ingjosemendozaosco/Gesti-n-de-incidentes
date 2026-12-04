package com.example.demo.search.dto;

import java.util.ArrayList;
import java.util.List;

public class SearchResultView {

    private List<SearchItemView> tickets = new ArrayList<>();
    private List<SearchItemView> articles = new ArrayList<>();
    private int total;

    public List<SearchItemView> getTickets() {
        return tickets;
    }

    public void setTickets(List<SearchItemView> tickets) {
        this.tickets = tickets;
    }

    public List<SearchItemView> getArticles() {
        return articles;
    }

    public void setArticles(List<SearchItemView> articles) {
        this.articles = articles;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
