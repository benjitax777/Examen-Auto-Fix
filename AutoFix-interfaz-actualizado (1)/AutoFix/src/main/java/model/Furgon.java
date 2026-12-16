package model;

public class Furgon extends Vehiculo implements Garantizable{
    private double capacidadCarga;
    private int cantidadAsientos;
    public Furgon(String marca, String modelo, String patente, int anio, double capacidadCarga, int cantidadAsientos){
        super(marca, modelo, patente, anio);
        this.capacidadCarga = capacidadCarga;
        this.cantidadAsientos = cantidadAsientos;
    }
    public double getCapacidadCarga(){
        return  capacidadCarga;
    }
    public  int getCantidadAsientos() {
        return cantidadAsientos;
    }
    public void setCapacidadCarga(double capacidadCarga){
        this.capacidadCarga = capacidadCarga;

    }
    public void setCantidadAsientos(int cantidadAsientos){
        this.cantidadAsientos = cantidadAsientos;
    }
    @Override
    public boolean tieneGarantia(){
        return true;
    }


}
