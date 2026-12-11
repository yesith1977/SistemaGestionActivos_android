package com.susoftware.activos.models;

public class LoginResponse {

    private boolean success;
    private int id;
    private String nombre;
    private String email;
    private String token;
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getToken() {
        return token;
    }

    public String getMessage() {
        return message;
    }
}