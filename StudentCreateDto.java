package org.example.Client.DTO;


public class StudentCreateDto {
    private String username;
    private String password;
    private String name;
    private String email;
    private Long groupId;

    // getters & setters
    public String getUsername() { return username; }
    public void setUsername(String u) { this.username = u; }
    public String getPassword() { return password; }
    public void setPassword(String p) { this.password = p; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long id) { this.groupId = id; }
}

