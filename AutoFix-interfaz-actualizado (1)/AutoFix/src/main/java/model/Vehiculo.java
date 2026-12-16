package model;

public class Vehiculo {
    private String marca;
    private String modelo;
    private String patente;
    private int anio;

    public Vehiculo(String marca, String modelo, String patente, int anio){
        this.marca = marca;
        this.modelo = modelo;
        this.patente = patente;
        this.anio = anio;
    }
    public String getMarca(){
        return marca;
    }
    public String getModelo(){
        return modelo;
    }
    public String getPatente(){
        return patente;
    }
    public int getAnio(){
        return  anio;
    }
    public void setMarca(String marca){
        this.marca = marca;
    }
    public void setModelo(String modelo){
        this.modelo = modelo;

    }
    public void setPatente(String patente){
        this.patente= patente;
    }
    public void setAnio(int anio){
        this.anio = anio;
    }
}

