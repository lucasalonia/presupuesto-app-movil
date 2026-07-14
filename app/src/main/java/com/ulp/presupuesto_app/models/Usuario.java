package com.ulp.presupuesto_app.models;

public class Usuario {
    private int id;
    private String nickname;
    private String correo;
    private String contrasenia;

    public Usuario(String nickname, String correo, String contrasenia) {

        this.nickname = nickname;
        this.correo = correo;
        this.contrasenia = contrasenia;
    }
    public Usuario(){

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }
}
