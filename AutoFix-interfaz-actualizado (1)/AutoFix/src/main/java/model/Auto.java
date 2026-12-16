package model;

public class Auto extends Vehiculo implements Garantizable{
    private int numeroPuertas;
    public Auto(String marca, String modelo, String patente, int anio, int numeroPuertas){
        super(marca, modelo, patente, anio);
        if (numeroPuertas == 2 || numeroPuertas == 4 ){
            this.numeroPuertas = numeroPuertas;
        } else {
            this.numeroPuertas=0;
            System.out.println("Error: cantidad de puertas invalida");
        }
    }
    public int getNumeroPuertas(){
        return  numeroPuertas;
    }
    public void setNumeroPuertas(int numeroPuertas){
        if(numeroPuertas == 2 || numeroPuertas == 4){
            this.numeroPuertas = numeroPuertas;
        } else {
            System.out.println("Error: cantidad de puertas invalida");
        }
    }
    @Override
    public boolean tieneGarantia(){
        return true;
    }

}

