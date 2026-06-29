package ru.hogwarts.school123.model;

import jakarta.validation.constraints.NotBlank;   // <--- ВАЖНО: импорт из jakarta.validation

public class User {

    private Long id;

    @NotBlank(message = "Имя не может быть пустым")
    private String name;

    public User() {}

    public User(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
