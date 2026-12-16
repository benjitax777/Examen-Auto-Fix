package model;
import java.util.ArrayList;
public class ListaVehiculos {
    private ArrayList<Vehiculo> vehiculos = new ArrayList<>();
    public void agregarVehiculo(Vehiculo vehiculo){
        vehiculos.add(vehiculo);
    }

    public ArrayList<Vehiculo> obtenerVehiculos(){
        return vehiculos;
    }

    public int cantidadVehiculos(){
    return vehiculos.size();
    }
    public void eliminarVehiculo(Vehiculo vehiculo){
        vehiculos.remove(vehiculo);
    }
    public Vehiculo buscarPorPatente(String patente){
        for(Vehiculo vehiculo : vehiculos){
            if(vehiculo.getPatente().equals(patente)){
                return vehiculo;
            }
        }
        return null;
    }
}
