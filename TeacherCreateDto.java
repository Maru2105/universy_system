package org.example.Client.DTO;




public class TeacherCreateDto {
    private String username;
    private String password;
    private String name;
    private Long subjectId;  // <-- новое поле

    // getters & setters

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
}


