
package com.supportiq.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String status;
    private String priority;
    private String category;

    // Required by JPA
    public Ticket() {
    }

    // Constructor for creating tickets
    public Ticket(String title, String description,
                  String status, String priority,String category) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.category=category;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public String getCategory() {
        return category;
    }


    public void setStatus(String status) {
        this.status= status;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }


    public void setCategory(String category) {
        this.category = category;
    }
}
