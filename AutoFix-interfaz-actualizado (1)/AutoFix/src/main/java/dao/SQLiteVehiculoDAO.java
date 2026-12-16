package dao;

import model.Vehiculo;
import java.sql.ResultSet;
import java.util.ArrayList;
import conexion.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.Auto;
import model.Furgon;

public class SQLiteVehiculoDAO implements VehiculoDAO {

    @Override
    public boolean insertar(Vehiculo vehiculo) {
        String sql = "INSERT INTO vehiculos (marca, modelo, patente, anio, tipo, numero_puertas, capacidad_carga, cantidad_asientos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try(Connection conexion = ConexionDB.conectar();
            PreparedStatement statement= conexion.prepareStatement(sql)) {
            statement.setString(1, vehiculo.getMarca());
            statement.setString(2, vehiculo.getModelo());
            statement.setString(3, vehiculo.getPatente());
            statement.setInt(4, vehiculo.getAnio());
            if (vehiculo instanceof Auto) {
                Auto auto = (Auto) vehiculo;

                statement.setString(5, "Auto");
                statement.setInt(6, auto.getNumeroPuertas());
                statement.setNull(7, java.sql.Types.REAL);
                statement.setNull(8, java.sql.Types.INTEGER);

            } else if (vehiculo instanceof Furgon) {
                Furgon furgon = (Furgon) vehiculo;

                statement.setString(5, "Furgon");
                statement.setNull(6, java.sql.Types.INTEGER);
                statement.setDouble(7, furgon.getCapacidadCarga());
                statement.setInt(8, furgon.getCantidadAsientos());
            } else {
                System.out.println("Tipo de vehiculo no valido");
                return false;
            }

            int filasAfectadas = statement.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e){
            System.out.println("Error al insertar vehiculo: " + e.getMessage() );
            return  false;
        }

    }

    @Override
    public ArrayList<Vehiculo> listar() {

        ArrayList<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM vehiculos";
        try(Connection conexion = ConexionDB.conectar();
         PreparedStatement statement = conexion.prepareStatement(sql);
         ResultSet resultado = statement.executeQuery()){
        while (resultado.next()){
            String marca =resultado.getString("marca");
            String modelo = resultado.getString("modelo");
            String patente = resultado.getString("patente");
            int anio = resultado.getInt("anio");
            String tipo = resultado.getString("tipo");

            Vehiculo vehiculo;
            if(tipo.equals("Auto")) {
                int numeroPuertas = resultado.getInt("numero_puertas");

                vehiculo = new Auto(marca, modelo, patente, anio, numeroPuertas);
            } else if (tipo.equals("Furgon")) {
                double capacidadCarga = resultado.getDouble("capacidad_carga");
                int cantidadAsientos = resultado.getInt("cantidad_asientos");

                vehiculo = new Furgon(marca, modelo, patente, anio,
                        capacidadCarga, cantidadAsientos);

            } else {
                continue;
            }

            lista.add(vehiculo);
            }
        }catch (SQLException e){
            System.out.println("Error al listar vehiculos: " + e.getMessage());
        }
        return  lista;
    }

    @Override
    public Vehiculo buscarPorPatente(String patente) {
        String sql = "SELECT * FROM vehiculos WHERE patente = ?";
        try (Connection conexion = ConexionDB.conectar();
        PreparedStatement statement = conexion.prepareStatement(sql)){
            statement.setString(1, patente);
            ResultSet resultado = statement.executeQuery();

            if(resultado.next()){
                String marca = resultado.getString("marca");
                String modelo = resultado.getString("modelo");
                String patenteEncontrada = resultado.getString("patente");
                int anio = resultado.getInt("anio");
                String tipo = resultado.getString("tipo");

                if (tipo.equals("Auto")) {
                    int numeroPuertas = resultado.getInt("numero_puertas");

                    return new Auto(marca, modelo, patenteEncontrada, anio, numeroPuertas);

                } else if (tipo.equals("Furgon")) {
                    double capacidadCarga = resultado.getDouble("capacidad_carga");
                    int cantidadAsientos = resultado.getInt("cantidad_asientos");

                    return new Furgon(marca, modelo, patenteEncontrada, anio,
                            capacidadCarga, cantidadAsientos);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar vehiculo: " + e.getMessage());
        }
        return null;

    }

    @Override
    public boolean actualizar(Vehiculo vehiculo) {
        String sql = "UPDATE vehiculos SET marca = ?, modelo = ?, anio = ?, tipo = ?, numero_puertas = ?, capacidad_carga = ?, cantidad_asientos = ? WHERE patente = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, vehiculo.getMarca());
            statement.setString(2, vehiculo.getModelo());
            statement.setInt(3, vehiculo.getAnio());
            if(vehiculo instanceof Auto){
                Auto auto = (Auto) vehiculo;

                statement.setString(4, "Auto");
                statement.setInt(5, auto.getNumeroPuertas());
                statement.setNull(6, java.sql.Types.REAL);
                statement.setNull(7, java.sql.Types.INTEGER);
            }else if (vehiculo instanceof Furgon) {
                Furgon furgon = (Furgon) vehiculo;

                statement.setString(4, "Furgon");
                statement.setNull(5, java.sql.Types.INTEGER);
                statement.setDouble(6, furgon.getCapacidadCarga());
                statement.setInt(7, furgon.getCantidadAsientos());

            } else {
                return false;
            }
            statement.setString(8, vehiculo.getPatente());
            int filasAfectadas = statement.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar vehículo: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String patente) {
        String sql = "DELETE FROM vehiculos WHERE patente = ?";
        try (Connection conexion = ConexionDB.conectar();
        PreparedStatement statement = conexion.prepareStatement(sql)){
            statement.setString(1, patente);
            int filasAfectadas = statement.executeUpdate();
            return filasAfectadas > 0;
        }catch (SQLException e) {
            System.out.println("Error al eliminar vehiculo: " + e.getMessage());
            return  false;
        }


    }
}
