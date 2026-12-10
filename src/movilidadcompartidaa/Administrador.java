package movilidadcompartidaa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Administrador extends Personal {

    public Administrador(String nombre, int legajo, String telefono) {
        super(nombre, legajo, telefono);
    }

    public String reporteViajesUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Debe seleccionar un usuario.");
        }
        List<Viaje> viajes = usuario.getViajes();
        if (viajes.isEmpty()) {
            return "El usuario no tiene viajes registrados.";
        }
        String texto = "Viajes de " + usuario.getNombre() + " (" + usuario.getDocumento() + ")\n";
        for (Viaje viaje : viajes) {
            String destino = "Sin devolución";
            if (viaje.getDestino() != null) {
                destino = viaje.getDestino().getCodigo();
            }
            texto = texto + "Vehículo: " + viaje.getVehiculo().getCodigo()
                    + " | Origen: " + viaje.getOrigen().getCodigo()
                    + " | Destino: " + destino
                    + " | Inicio: " + viaje.getInicio()
                    + " | Fin: " + viaje.getFin()
                    + " | Distancia: " + viaje.getDistanciaRecorrida()
                    + " | Estado: " + viaje.getEstado() + "\n";
        }
        return texto;
    }

    public String reporteUsoEstacion(List<Estacion> estaciones, List<Viaje> viajes) {
        if (estaciones == null || viajes == null) {
            throw new IllegalArgumentException("Las estaciones y los viajes son obligatorios.");
        }
        if (estaciones.isEmpty()) {
            return "No hay estaciones registradas.";
        }
        String texto = "Uso por estación\n";
        for (Estacion estacion : estaciones) {
            int retiros = 0;
            int devoluciones = 0;
            for (Viaje viaje : viajes) {
                if (viaje.getOrigen() == estacion) {
                    retiros = retiros + 1;
                }
                if (viaje.getDestino() == estacion
                        && viaje.getEstado() != EstadoViaje.ABIERTO) {
                    devoluciones = devoluciones + 1;
                }
            }
            texto = texto + estacion.getCodigo() + " | " + estacion.getDireccion()
                    + " | Retiros: " + retiros + " | Devoluciones: " + devoluciones + "\n";
        }
        return texto;
    }

    public String reporteVehiculosFallas(List<Vehiculo> vehiculos,
            List<ReporteFalla> reportes) {
        if (vehiculos == null || reportes == null) {
            throw new IllegalArgumentException("Los vehículos y los reportes son obligatorios.");
        }
        if (reportes.isEmpty()) {
            return "No hay fallas registradas.";
        }
        List<Vehiculo> ordenados = new ArrayList<>();
        for (Vehiculo vehiculo : vehiculos) {
            ordenados.add(vehiculo);
        }
        ComparadorVehiculosPorFallas comparador = new ComparadorVehiculosPorFallas(reportes);
        ordenados.sort(comparador);
        String texto = "Vehículos con más fallas\n";
        for (Vehiculo vehiculo : ordenados) {
            texto = texto + vehiculo.getCodigo() + " | " + vehiculo.obtenerTipo()
                    + " | Fallas: " + comparador.contarFallas(vehiculo) + "\n";
        }
        return texto;
    }
    
    public String reporteViajesVehiculo(Vehiculo vehiculo, List<Viaje> viajes, LocalDate desde, LocalDate hasta){
        
        // Comprobamos que se hayan recibido todos los datos necesarios.
        if (vehiculo == null || viajes == null || desde == null || hasta == null){
            throw new IllegalArgumentException("Debe indicar el vehículo, los viajes y ambas fechas.");
        }
        
        // La fecha final no puede ser anterior a la fecha inicial.
        if(hasta.isBefore(desde)){
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
        }
        
        // Creamos la cabecera del reporte con el vehículo y las fechas.
        String texto = "Viajes del vehículo: " + vehiculo.getCodigo() + "\nDesde: " + desde + " | Hasta: " + hasta + "\n";
        
        // Contamos cuantos viajes cumplen las condiciones. 
        int cantidad = 0;
        
        // Recorremos uno a uno los viajes recibidos.
        for (Viaje viaje: viajes){
            
            // Obtenemos la fecha de inicio sin la hora.
            LocalDate fechaViaje = viaje.getInicio().toLocalDate();
            
            //Seleccionamos los viajes del vehículo elegido. La fecha debe estar entre desde y hasta, incluyendo ambos días. Descartamos las fechas anteriores o posteriores. 
            if(viaje.getVehiculo() == vehiculo && !fechaViaje.isBefore(desde) && !hasta.isBefore(fechaViaje)){
               
                //Si el viaje sigue abierto, todavía no tiene fecha de fin.
                String fin = "Sin devolución";
                
                
                // Si tiene fecha de fin, la convertimos en texto para mostrarla
                if(viaje.getFin() != null){
                    fin = viaje.getFin().toString();
                }
                
                // Añadimos al reporte los datos de este viaje y su usuario. 
                texto = texto + "Usuario: " + viaje.getUsuario().getNombre() + " | Documento: " + viaje.getUsuario().getDocumento() + " | inicio: " + viaje.getInicio() + " | Fin: " + fin + " | Estado: " + viaje.getEstado() + "\n";
                
                //Encontramos un viaje que cumple las condiciones y lo añadimos
                cantidad ++;
            }
        }
        
        // Si no encontramos ninguno, lo devolvemos con un mensaje.
        if(cantidad == 0){
            return "No hay viajes del vehículo en esas fechas.";
        }
        
        // Devolvemos el reporte completo para mostrarlo o guardarlo después.
        return texto;
    }
}
