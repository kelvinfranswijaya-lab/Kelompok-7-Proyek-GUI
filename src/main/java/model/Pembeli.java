package model;

public class Pembeli extends User {
    public Pembeli(String nama) { super(nama); }
    public Pembeli() { this(""); }
    @Override public String getPeran() { return "Pembeli"; }
}
