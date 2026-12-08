package movilidadcompartidaa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

public class PruebasReporteVehiculo {
    private static int aprobadas;
    private static void comprobar(boolean condicion, String nombre) {
        if (!condicion) throw new AssertionError(nombre);
        aprobadas++;
        System.out.println("APROBADA | " + nombre);
    }
    private static int filas(String texto) {
        int cantidad = 0;
        for (String linea : texto.split("\n")) {
            if (linea.startsWith("Usuario: ")) cantidad++;
        }
        return cantidad;
    }
    private static Viaje viaje(Vehiculo vehiculo, Estacion estacion,
            Tarifa tarifa, LocalDateTime inicio, String nombre) throws Exception {
        Usuario u = new Usuario(nombre, nombre, nombre + "@example.com", inicio.toLocalDate());
        return new Viaje(u, vehiculo, estacion, inicio, tarifa);
    }
    public static void main(String[] args) throws Exception {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);
        Vehiculo v = new MonopatinElectrico("M1", desde, 0, EstadoVehiculo.DISPONIBLE, 100, 25);
        Vehiculo otro = new MonopatinElectrico("M2", desde, 0, EstadoVehiculo.DISPONIBLE, 100, 25);
        Estacion e = new Estacion("E1", "Prueba", 0, 0, 10);
        Tarifa t = new Tarifa(LocalDate.of(2026, 1, 1), TipoVehiculo.MONOPATIN_ELECTRICO, 300, 50);
        Administrador a = new Administrador("Administración", 1, "000");
        List<Viaje> viajes = new ArrayList<>();
        Viaje primerDia = viaje(v,e,t,LocalDateTime.of(2026,12,1,0,0),"Ángela");
        Viaje ultimoDia = viaje(v,e,t,LocalDateTime.of(2026,12,31,23,59,59),"Último");
        Viaje cerrado = viaje(v,e,t,LocalDateTime.of(2026,12,10,12,0),"Cerrado");
        cerrado.finalizar(e,2,LocalDateTime.of(2026,12,10,12,20));
        cerrado.calcularImporte();
        cerrado.cerrar();
        Viaje cancelado = viaje(v,e,t,LocalDateTime.of(2026,12,20,12,0),"Cancelado");
        cancelado.cancelar(LocalDateTime.of(2026,12,20,12,1));
        Viaje anterior = viaje(v,e,t,LocalDateTime.of(2026,11,30,23,59),"Anterior");
        anterior.finalizar(e,1,LocalDateTime.of(2026,12,1,0,10));
        anterior.calcularImporte();
        anterior.cerrar();
        Viaje posterior = viaje(v,e,t,LocalDateTime.of(2027,1,1,0,0),"Posterior");
        Viaje ajeno = viaje(otro,e,t,LocalDateTime.of(2026,12,15,12,0),"Ajeno");
        viajes.add(primerDia); viajes.add(ultimoDia); viajes.add(cerrado);
        viajes.add(cancelado); viajes.add(anterior); viajes.add(posterior); viajes.add(ajeno);
        String resultado = a.reporteViajesVehiculo(v,viajes,desde,hasta);
        comprobar(filas(resultado)==4,"Filtra vehículo y rango con cuatro coincidencias");
        comprobar(resultado.contains("Ángela"),"Incluye la fecha inicial a medianoche");
        comprobar(resultado.contains("Último"),"Incluye la fecha final a las 23:59:59");
        comprobar(!resultado.contains("Anterior"),"Excluye inicio anterior aunque termine dentro del rango");
        comprobar(!resultado.contains("Posterior"),"Excluye inicio posterior");
        comprobar(!resultado.contains("Ajeno"),"Excluye viajes de otro vehículo");
        comprobar(resultado.contains("ABIERTO"),"Incluye viajes abiertos");
        comprobar(resultado.contains("CERRADO"),"Incluye viajes cerrados");
        comprobar(resultado.contains("CANCELADO"),"Incluye viajes cancelados");
        comprobar(resultado.contains("Sin devolución"),"Muestra ausencia de fin en viaje abierto");
        comprobar(resultado.contains("2026-12-10T12:20"),"Muestra el fin real del viaje cerrado");
        comprobar(resultado.contains("Documento: Ángela"),"Muestra nombre y documento del usuario");
        comprobar(resultado.contains("M1") && resultado.contains("2026-12-01")
                && resultado.contains("2026-12-31"),"Cabecera con vehículo y fechas");
        comprobar(filas(a.reporteViajesVehiculo(v,viajes,desde,desde))==1,"Permite consultar un solo día");
        comprobar(filas(a.reporteViajesVehiculo(otro,viajes,desde,hasta))==1,"Seleccionar otro vehículo devuelve su propio viaje");
        comprobar(a.reporteViajesVehiculo(v,new ArrayList<Viaje>(),desde,hasta).equals(
                "No hay viajes del vehículo en esas fechas."),"Lista vacía produce mensaje sin resultados");
        comprobar(a.reporteViajesVehiculo(v,viajes,LocalDate.of(2025,1,1),LocalDate.of(2025,12,31))
                .equals("No hay viajes del vehículo en esas fechas."),"Rango sin coincidencias");
        for(int caso=0;caso<5;caso++) {
            boolean rechaza=false;
            try {
                if(caso==0) a.reporteViajesVehiculo(null,viajes,desde,hasta);
                if(caso==1) a.reporteViajesVehiculo(v,null,desde,hasta);
                if(caso==2) a.reporteViajesVehiculo(v,viajes,null,hasta);
                if(caso==3) a.reporteViajesVehiculo(v,viajes,desde,null);
                if(caso==4) a.reporteViajesVehiculo(v,viajes,hasta,desde);
            } catch(IllegalArgumentException ex) { rechaza=true; }
            comprobar(rechaza,"Rechazo de argumento inválido " + (caso+1));
        }
        comprobar(viajes.size()==7 && viajes.get(0)==primerDia,"La consulta conserva la lista y su orden");
        comprobar(cerrado.getEstado()==EstadoViaje.CERRADO && cerrado.getImporte()==1300,
                "La consulta conserva el estado y el precio del viaje");
        comprobar(a.reporteViajesVehiculo(v,viajes,desde,hasta).equals(resultado),"Repetir consulta conserva el resultado");
        Path carpeta = args.length == 0 ? Files.createTempDirectory("pruebas-reporte-") : Path.of(args[0]);
        Files.createDirectories(carpeta);
        ArchivoReporte archivo = new ArchivoReporte();
        Path destino = carpeta.resolve("reporte_unidad.txt");
        archivo.guardar(resultado,destino.toString());
        comprobar(Files.readString(destino).equals(resultado),"Exporta todo el texto con tildes y saltos de línea");
        archivo.guardar("Segunda versión",destino.toString());
        comprobar(Files.readString(destino).equals("Segunda versión"),"Un segundo guardado reemplaza el contenido");
        for(int caso=0;caso<3;caso++) {
            boolean rechaza=false;
            try {
                if(caso==0) archivo.guardar(null,destino.toString());
                if(caso==1) archivo.guardar(resultado,null);
                if(caso==2) archivo.guardar(resultado,"");
            } catch(IllegalArgumentException ex) { rechaza=true; }
            comprobar(rechaza,"Rechazo de contenido o ruta inválidos " + (caso+1));
        }
        boolean errorRuta=false;
        try { archivo.guardar(resultado,carpeta.resolve("carpeta_inexistente/resultado.txt").toString()); }
        catch(IOException ex) { errorRuta=true; }
        comprobar(errorRuta,"Ruta inexistente comunica IOException");
        System.out.println("TOTAL " + aprobadas + " comprobaciones aprobadas");
    }
}
