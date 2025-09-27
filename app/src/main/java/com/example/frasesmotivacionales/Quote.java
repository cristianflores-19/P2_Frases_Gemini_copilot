package com.example.frasesmotivacionales;

public class Quote {
    private String q;  // text de la frase
    private String a;  // author de la frase
    private String h;  // html version (opcional)

    public Quote() {
    }

    public Quote(String q, String a) {
        this.q = q;
        this.a = a;
    }

    public String getQ() {
        return q;
    }

    public void setQ(String q) {
        this.q = q;
    }

    public String getA() {
        return a;
    }

    public void setA(String a) {
        this.a = a;
    }

    public String getH() {
        return h;
    }

    public void setH(String h) {
        this.h = h;
    }

    public String getText() {
        return q != null ? q : "";
    }

    public String getAuthor() {
        return a != null ? a : "Autor desconocido";
    }
}
