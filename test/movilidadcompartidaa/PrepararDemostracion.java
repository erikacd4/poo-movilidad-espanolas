package movilidadcompartidaa;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PrepararDemostracion {
    public static void main(String[] args) throws Exception {
        Sistema sistema = new Sistema();
        LocalDate fecha = LocalDate.of(2026, 12, 1);
        Administrador admin = new Administrador("Administración de prueba", 1, "000");
        sistema.registrarPersonal(admin);
        Estacion estacion = new Estacion("E1", "Estación de prueba", 0, 0, 5);
        sistema.registrarEstacion(estacion);
        Vehiculo primero = new MonopatinElectrico("M1", fecha, 0, EstadoVehiculo.DISPONIBLE, 100, 25);
        Vehiculo segundo = new MonopatinElectrico("M2", fecha, 0, EstadoVehiculo.DISPONIBLE, 100, 25);
        sistema.registrarVehiculo(primero, estacion);
        sistema.registrarVehiculo(segundo, estacion);
        sistema.registrarTarifa(new Tarifa(fecha, TipoVehiculo.MONOPATIN_ELECTRICO, 300, 50));
        Usuario ana = new Usuario("Ana de prueba", "DEMO1", "ana@example.com", fecha);
        Usuario sofia = new Usuario("Sofía de prueba", "DEMO2", "sofia@example.com", fecha);
        sistema.registrarUsuario(ana);
        sistema.registrarUsuario(sofia);
        MedioPago tarjetaAna = new MedioPago(TipoMedioPago.TARJETA, "DEMO1");
        MedioPago tarjetaSofia = new MedioPago(TipoMedioPago.TARJETA, "DEMO2");
        ana.getCuenta().asociarMedioPago(tarjetaAna);
        sofia.getCuenta().asociarMedioPago(tarjetaSofia);
        ana.getCuenta().recargar(10000, tarjetaAna);
        sofia.getCuenta().recargar(10000, tarjetaSofia);
        sistema.retirarVehiculo(ana, primero, estacion, LocalDateTime.of(2026, 12, 7, 10, 0));
        sistema.devolverVehiculo(ana, primero, estacion, 2, LocalDateTime.of(2026, 12, 7, 10, 20));
        sistema.retirarVehiculo(sofia, primero, estacion, LocalDateTime.of(2026, 12, 8, 10, 0));
        sistema.cancelarRetiro(sofia, primero, estacion, 0, LocalDateTime.of(2026, 12, 8, 10, 1));
        sistema.retirarVehiculo(ana, segundo, estacion, LocalDateTime.of(2026, 12, 8, 11, 0));
        new ArchivoSistema().guardar(sistema, "movilidad.dat");
        String reporte = admin.reporteViajesVehiculo(primero, sistema.getViajes(), fecha, LocalDate.of(2026, 12, 31));
        new ArchivoReporte().guardar(reporte, "reporte_M1.txt");
        System.out.println(reporte);
    }
}
