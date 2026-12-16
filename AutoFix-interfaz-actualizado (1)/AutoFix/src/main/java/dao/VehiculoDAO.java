package dao;
import model.Vehiculo;
import java.util.ArrayList;
public interface VehiculoDAO {
    boolean insertar(Vehiculo vehiculo);
    ArrayList<Vehiculo> listar();
    Vehiculo buscarPorPatente(String patente);
    boolean actualizar(Vehiculo vehiculo);
    boolean eliminar(String patente);
}

