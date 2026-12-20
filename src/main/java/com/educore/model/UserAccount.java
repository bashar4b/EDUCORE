package com.educore.model;

public class UserAccount {
    private int id;
    private String username;
    private String passwordHash;   // نخزن الـ hash فقط، ولا نخزن كلمة المرور الأصلية أبداً
    private String role;           // ADMIN / TEACHER / STUDENT / PARENT
    private String personId;       // adminId أو teacherId أو studentId أو parentId

    public UserAccount(String username, String passwordHash, String role, String personId) {
        this(0, username, passwordHash, role, personId);
    }

    public UserAccount(int id, String username, String passwordHash,
                       String role, String personId) {
        setId(id);
        setUsername(username);
        setPasswordHash(passwordHash);
        setRole(role);
        setPersonId(personId);
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getPersonId() {
        return personId;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }
        this.id = id;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters");
        }
        this.username = username.trim();
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty");
        }
        this.passwordHash = passwordHash;
    }

    public void setRole(String role) {
        if (!"ADMIN".equals(role) && !"TEACHER".equals(role)
                && !"STUDENT".equals(role) && !"PARENT".equals(role)) {
            throw new IllegalArgumentException("Invalid role");
        }
        this.role = role;
    }

    public void setPersonId(String personId) {
        if (personId == null || personId.trim().isEmpty()) {
            throw new IllegalArgumentException("Person ID cannot be empty");
        }
        this.personId = personId;
    }
}