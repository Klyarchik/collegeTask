package vv.pugachev.ilovemaria;

import java.time.LocalDate;

public class Project {
    private int id;
    private String title;
    private String description;
    private String status;
    private LocalDate startDate;
    private Double budget;

    public Project(int id, String title, String description, String status,
                   LocalDate startDate, Double budget) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.startDate = startDate;
        this.budget = budget;
    }

    public Project(String title, String description, String status, Double budget) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.budget = budget;
        this.startDate = LocalDate.now();
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public Double getBudget() { return budget; }
    public void setBudget(Double budget) { this.budget = budget; }
}