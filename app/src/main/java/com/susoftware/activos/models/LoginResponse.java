package com.susoftware.activos.models;

public class LoginResponse {

    private boolean success;
    private int id;
    private String nombre;
    private String email;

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
}