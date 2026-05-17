package com.dbw.spring_boot.model;

public class Mitarbeiter {

    private Integer personalNr;
    private String passwort;
    private String email;
    private String vorname;
    private String nachname;

    public Mitarbeiter() {}

    public Integer getPersonalNr() {
        return personalNr;
    }

    public void setPersonalNr(Integer personalNr) {
        this.personalNr = personalNr;
    }

    public String getPasswort() {
        return passwort;
    }

    public void setPasswort(String passwort) {
        this.passwort = passwort;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }
}
