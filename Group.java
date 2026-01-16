package org.example.Client.model;

public class Group {
    private Long id;
    private String name;
    private Faculty faculty;
    // геттеры/сеттеры

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }

}
