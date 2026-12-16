package controller;
import dao.SQLiteVehiculoDAO;
import dao.VehiculoDAO;
import model.Vehiculo;
import java.util.ArrayList;
public class VehiculoController {

    private VehiculoDAO dao;

    public VehiculoController() {
        dao = new SQLiteVehiculoDAO();
    }
    public boolean agregarVehiculo(Vehiculo vehiculo){
        return dao.insertar(vehiculo);
    }
    public ArrayList<Vehiculo> listarVehiculos() {
        return dao.listar();
    }
    public Vehiculo buscarVehiculo(String patente) {
        return dao.buscarPorPatente(patente);
    }

    public boolean actualizarVehiculo(Vehiculo vehiculo) {
        return dao.actualizar(vehiculo);
    }
    public boolean eliminarVehiculo(String patente) {
        return dao.eliminar(patente);
    }
}
