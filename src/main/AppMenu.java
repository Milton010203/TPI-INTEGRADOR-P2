package main;

import entities.DomicilioFiscal;
import entities.Empresa;
import service.DomicilioFiscalService;
import service.EmpresaService;

import java.util.List;
import java.util.Scanner;

public class AppMenu {

    private static final Scanner scanner = new Scanner(System.in);
    private static final EmpresaService empresaService = new EmpresaService();
    private static final DomicilioFiscalService domicilioService = new DomicilioFiscalService();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1" -> crearEmpresaConDomicilio();
                    case "2" -> verEmpresaPorId();
                    case "3" -> listarEmpresas();
                    case "4" -> actualizarEmpresa();
                    case "5" -> eliminarEmpresa();
                    case "6" -> buscarPorCuit();
                    case "7" -> listarDomicilios();
                    case "8" -> crearDomicilioSeparado();
                    case "0" -> {
                        running = false;
                        System.out.println("Saliendo...");
                    }
                    default -> System.out.println("Opción inválida, intentá de nuevo.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("===== APP EMPRESA =====");
        System.out.println("1) Crear empresa + domicilio (nuevo o existente)");
        System.out.println("2) Ver empresa por ID");
        System.out.println("3) Listar todas las empresas");
        System.out.println("4) Actualizar empresa");
        System.out.println("5) Eliminar empresa");
        System.out.println("6) Buscar empresa por CUIT");
        System.out.println("7) Listar domicilios");
        System.out.println("8) Crear domicilio");
        System.out.println("0) Salir");
        System.out.print("Elegi una opcion: ");
    }

    // --------------------------------------------------------------------
    //  NUEVA VERSIÓN COMPLETA: Crear Empresa usando domicilio EXISTENTE o NUEVO
    // --------------------------------------------------------------------
    private static void crearEmpresaConDomicilio() throws Exception {
        System.out.println("== CREAR EMPRESA ==");

        Empresa e = new Empresa();

        System.out.print("Razon social: ");
        e.setRazonSocial(scanner.nextLine().trim());

        System.out.print("CUIT: ");
        e.setCuit(scanner.nextLine().trim());

        System.out.print("Actividad principal (opcional): ");
        e.setActividadPrincipal(scanner.nextLine().trim());

        System.out.print("Email (opcional): ");
        e.setEmail(scanner.nextLine().trim());

        System.out.print("¿Desea usar un domicilio existente? (s/n): ");
        String opcion = scanner.nextLine().trim().toLowerCase();

        DomicilioFiscal d;

        if (opcion.equals("s")) {
            // ----- USAR DOMICILIO YA EXISTENTE -----
            System.out.print("Ingrese ID del domicilio fiscal: ");
            long idDom = Long.parseLong(scanner.nextLine().trim());

            d = domicilioService.getById(idDom);

            if (d == null) {
                System.out.println("ERROR: No existe domicilio con ese ID.");
                return;
            }

            if (d.getEliminado()) {
                System.out.println("ERROR: Ese domicilio esta eliminado.");
                return;
            }

        } else {
            // ----- CREAR NUEVO DOMICILIO -----
            d = new DomicilioFiscal();
            System.out.println("-- Datos del domicilio --");

            System.out.print("Calle: ");
            d.setCalle(scanner.nextLine().trim());

            System.out.print("Numero (enter para omitir): ");
            String numStr = scanner.nextLine().trim();
            if (!numStr.isEmpty()) {
                try {
                    d.setNumero(Integer.parseInt(numStr));
                } catch (NumberFormatException ex) {
                    System.out.println("Numero invalido, se deja null.");
                }
            }

            System.out.print("Ciudad: ");
            d.setCiudad(scanner.nextLine().trim());

            System.out.print("Provincia: ");
            d.setProvincia(scanner.nextLine().trim());

            System.out.print("Codigo postal (opcional): ");
            d.setCodigoPostal(scanner.nextLine().trim());

            System.out.print("Pais: ");
            d.setPais(scanner.nextLine().trim());
        }

        // Asignar el domicilio a la empresa
        e.setDomicilioFiscal(d);

        // Guardar empresa
        empresaService.insertar(e);

        System.out.println("Empresa creada correctamente. ID: " + e.getId());
    }

    private static void crearDomicilioSeparado() throws Exception {
        System.out.println("== CREAR DOMICILIO ==");
        DomicilioFiscal d = new DomicilioFiscal();
        System.out.print("Calle: ");
        d.setCalle(scanner.nextLine().trim());
        System.out.print("Numero (enter para omitir): ");
        String numStr = scanner.nextLine().trim();
        if (!numStr.isEmpty()) {
            try { d.setNumero(Integer.parseInt(numStr)); } catch (NumberFormatException ex) { System.out.println("Numero inválido, se deja null."); }
        }
        System.out.print("Ciudad: ");
        d.setCiudad(scanner.nextLine().trim());
        System.out.print("Provincia: ");
        d.setProvincia(scanner.nextLine().trim());
        System.out.print("Codigo postal (opcional): ");
        d.setCodigoPostal(scanner.nextLine().trim());
        System.out.print("Pais: ");
        d.setPais(scanner.nextLine().trim());

        domicilioService.insertar(d);
        System.out.println("Domicilio creado con id: " + d.getId());
    }

    private static void verEmpresaPorId() throws Exception {
        System.out.print("ID empresa: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        Empresa e = empresaService.getById(id);
        if (e == null) System.out.println("No se encontro empresa con id " + id);
        else System.out.println(e);
    }

    private static void listarEmpresas() throws Exception {
        List<Empresa> list = empresaService.getAll();
        if (list.isEmpty()) System.out.println("No hay empresas.");
        else list.forEach(System.out::println);
    }

    private static void listarDomicilios() throws Exception {
        List<DomicilioFiscal> list = domicilioService.getAll();
        if (list.isEmpty()) System.out.println("No hay domicilios.");
        else list.forEach(System.out::println);
    }

    private static void actualizarEmpresa() throws Exception {
        System.out.print("ID empresa a actualizar: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        Empresa e = empresaService.getById(id);
        if (e == null) {
            System.out.println("No existe empresa con id " + id);
            return;
        }
        System.out.println("Dejar vacio para mantener valor actual.");
        System.out.print("Razón social (" + e.getRazonSocial() + "): ");
        String s = scanner.nextLine().trim();
        if (!s.isEmpty()) e.setRazonSocial(s);
        System.out.print("CUIT (" + e.getCuit() + "): ");
        s = scanner.nextLine().trim();
        if (!s.isEmpty()) e.setCuit(s);
        System.out.print("Actividad (" + (e.getActividadPrincipal()==null?"":e.getActividadPrincipal()) + "): ");
        s = scanner.nextLine().trim();
        if (!s.isEmpty()) e.setActividadPrincipal(s);
        System.out.print("Email (" + (e.getEmail()==null?"":e.getEmail()) + "): ");
        s = scanner.nextLine().trim();
        if (!s.isEmpty()) e.setEmail(s);

        System.out.print("Actualizar domicilio asociado? (S/N): ");
        String ans = scanner.nextLine().trim().toUpperCase();
        if ("S".equals(ans)) {
            DomicilioFiscal d = e.getDomicilioFiscal();
            if (d == null) d = new DomicilioFiscal();
            System.out.print("Calle (" + (d.getCalle()==null?"":d.getCalle()) + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) d.setCalle(s);
            System.out.print("Numero (" + (d.getNumero()==null?"":d.getNumero()) + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                try { d.setNumero(Integer.parseInt(s)); } catch (NumberFormatException ex) { System.out.println("Numero inválido, se deja actual."); }
            }
            System.out.print("Ciudad (" + (d.getCiudad()==null?"":d.getCiudad()) + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) d.setCiudad(s);
            System.out.print("Provincia (" + (d.getProvincia()==null?"":d.getProvincia()) + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) d.setProvincia(s);
            System.out.print("Codigo postal (" + (d.getCodigoPostal()==null?"":d.getCodigoPostal()) + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) d.setCodigoPostal(s);
            System.out.print("Pais (" + (d.getPais()==null?"":d.getPais()) + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) d.setPais(s);

            e.setDomicilioFiscal(d);
        }

        empresaService.actualizar(e);
        System.out.println("Empresa actualizada.");
    }

    private static void eliminarEmpresa() throws Exception {
        System.out.print("ID empresa a eliminar (baja lógica): ");
        long id = Long.parseLong(scanner.nextLine().trim());
        empresaService.eliminar(id);
        System.out.println("Empresa marcada como eliminada.");
    }

    private static void buscarPorCuit() throws Exception {
        System.out.print("CUIT a buscar: ");
        String cuit = scanner.nextLine().trim();
        Empresa e = empresaService.buscarPorCuit(cuit);
        if (e == null) System.out.println("No se encontro empresa con CUIT " + cuit);
        else System.out.println(e);
    }
}
