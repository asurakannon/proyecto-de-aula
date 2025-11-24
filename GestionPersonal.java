import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class GestionPersonal {

    static Scanner sc = new Scanner(System.in);
    static final String FILE = "empleados.txt";
    static double SALARIO_MINIMO = 1160000;

    // ================= TITULO ==================
    static void mostrarTitulo() {
        System.out.println("==============================================");
        System.out.println("        INSER Equipos S.A.S - Gestión");
        System.out.println("==============================================\n");
    }

    // ======= ESTRUCTURA DE EMPLEADO ============
    static class Empleado {
        String id;
        String nombre;
        double salario;
        int turnoHoras;      // 8, 12 o 16
        boolean incapacitado;
        LocalDateTime entrada;
        double horasTrabajadas;

        public Empleado(String id, String nombre, double salario, int turnoHoras, boolean incapacitado) {
            this.id = id;
            this.nombre = nombre;
            this.salario = salario;
            this.turnoHoras = turnoHoras;
            this.incapacitado = incapacitado;
            this.entrada = null;
            this.horasTrabajadas = 0;
        }

        @Override
        public String toString() {
            return id + ";" + nombre + ";" + salario + ";" + turnoHoras + ";" + incapacitado + ";" + horasTrabajadas;
        }
    }

    static Map<String, Empleado> empleados = new HashMap<>();

    // ================= CARGAR ARCHIVO =================
    static void cargar() {
        try {
            File f = new File(FILE);
            if (!f.exists()) return;

            BufferedReader br = new BufferedReader(new FileReader(f));
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(";");
                if (p.length >= 6) {
                    Empleado e = new Empleado(
                            p[0], p[1],
                            Double.parseDouble(p[2]),
                            Integer.parseInt(p[3]),
                            Boolean.parseBoolean(p[4]));
                    e.horasTrabajadas = Double.parseDouble(p[5]);
                    empleados.put(e.id, e);
                }
            }
            br.close();
        } catch (Exception e) {
            System.out.println("Error cargando empleados.");
        }
    }

    // ================= GUARDAR ARCHIVO =================
    static void guardar() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE));
            for (Empleado e : empleados.values()) {
                bw.write(e.toString());
                bw.newLine();
            }
            bw.close();
        } catch (Exception e) {
            System.out.println("Error guardando empleados.");
        }
    }

    // ================= AGREGAR EMPLEADO =================
    static void agregar() {
        System.out.print("ID: ");
        String id = sc.nextLine();
        if (empleados.containsKey(id)) {
            System.out.println("Ya existe ese ID.");
            return;
        }

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Salario mensual (o vacío para mínimo): ");
        String s = sc.nextLine();
        double salario = s.isBlank() ? SALARIO_MINIMO : Double.parseDouble(s);

        int turno;
        do {
            System.out.print("Turno (8/12/16 horas): ");
            turno = Integer.parseInt(sc.nextLine());
        } while (turno != 8 && turno != 12 && turno != 16);

        Empleado e = new Empleado(id, nombre, salario, turno, false);
        empleados.put(id, e);
        System.out.println("Empleado agregado.");
    }

    // ================= EDITAR EMPLEADO =================
    static void editar() {
        System.out.print("ID: ");
        String id = sc.nextLine();
        if (!empleados.containsKey(id)) {
            System.out.println("No existe.");
            return;
        }

        Empleado e = empleados.get(id);

        System.out.print("Nuevo nombre (enter = igual): ");
        String n = sc.nextLine();
        if (!n.isBlank()) e.nombre = n;

        System.out.print("Nuevo salario (enter = igual): ");
        String s = sc.nextLine();
        if (!s.isBlank()) e.salario = Double.parseDouble(s);

        System.out.print("Nuevo turno 8/12/16 (enter = igual): ");
        String t = sc.nextLine();
        if (!t.isBlank()) e.turnoHoras = Integer.parseInt(t);

        System.out.println("Editado con éxito.");
    }

    // ================= LISTAR EMPLEADOS =================
    static void listar() {
        System.out.println("\n--- Empleados ---");
        for (Empleado e : empleados.values()) {
            System.out.println(e.id + " | " + e.nombre + 
                    " | Salario: " + e.salario +
                    " | Turno: " + e.turnoHoras +
                    " | Incapacitado: " + (e.incapacitado ? "SI" : "NO") +
                    " | Horas: " + e.horasTrabajadas);
        }
    }

    // ================= REGISTRAR ENTRADA =================
    static void entrada() {
        System.out.print("ID del empleado: ");
        String id = sc.nextLine();

        if (!empleados.containsKey(id)) {
            System.out.println("No existe.");
            return;
        }

        Empleado e = empleados.get(id);

        if (e.incapacitado) {
            System.out.println("No puede entrar, está incapacitado.");
            return;
        }

        if (e.entrada != null) {
            System.out.println("Este empleado ya tiene entrada registrada.");
            return;
        }

        e.entrada = LocalDateTime.now();
        System.out.println("Entrada registrada: " + e.entrada.format(DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy")));
    }

    // ================= REGISTRAR SALIDA =================
    static void salida() {
        System.out.print("ID del empleado: ");
        String id = sc.nextLine();

        if (!empleados.containsKey(id)) {
            System.out.println("No existe.");
            return;
        }

        Empleado e = empleados.get(id);

        if (e.entrada == null) {
            System.out.println("El empleado NO tiene entrada registrada.");
            return;
        }

        LocalDateTime ahora = LocalDateTime.now();
        double horas = Duration.between(e.entrada, ahora).toMinutes() / 60.0;

        e.horasTrabajadas += horas;
        e.entrada = null;

        System.out.printf("Salida registrada. Horas de este turno: %.2f\n", horas);
        System.out.printf("Total acumulado: %.2f\n", e.horasTrabajadas);
    }

    // ================= INCAPACIDAD =================
    static void incapacidad() {
        System.out.print("ID: ");
        String id = sc.nextLine();

        if (!empleados.containsKey(id)) {
            System.out.println("No existe ese ID");
            return;
        }

        Empleado e = empleados.get(id);

        e.incapacitado = !e.incapacitado;

        System.out.println("Estado cambiado: " + (e.incapacitado ? "INCAPACITADO" : "TRABAJANDO"));
    }

    // ================= INFORME QUINCENAL =================
    static void informe() {
        System.out.println("\n--- PAGO QUINCENAL ---");

        for (Empleado e : empleados.values()) {
            double valorHora = e.salario / 240;  // salario mensual / 240h
            double pago = e.horasTrabajadas * valorHora;

            System.out.println("\nEmpleado: " + e.nombre);
            System.out.println("Horas trabajadas: " + e.horasTrabajadas);
            System.out.printf("Pago quincenal: %.2f\n", pago);
        }
    }

    // ================= CAMBIAR SALARIO MINIMO =================
    static void cambiarMinimo() {
        System.out.print("Nuevo salario mínimo: ");
        SALARIO_MINIMO = Double.parseDouble(sc.nextLine());
        System.out.println("Actualizado.");
    }

    // ================= ELIMINAR EMPLEADO =================
    static void eliminar() {
        System.out.print("ID a eliminar: ");
        String id = sc.nextLine();

        if (!empleados.containsKey(id)) {
            System.out.println("No existe.");
            return;
        }

        empleados.remove(id);
        System.out.println("Eliminado.");
    }

    // ================= MENÚ =================
    static void menu() {
        while (true) {
            System.out.println("\n===== MENÚ PRINCIPAL =====");
            System.out.println("1) Agregar empleado");
            System.out.println("2) Editar empleado");
            System.out.println("3) Listar empleados");
            System.out.println("4) Registrar entrada");
            System.out.println("5) Registrar salida");
            System.out.println("6) Marcar incapacidad");
            System.out.println("7) Informe quincenal");
            System.out.println("8) Cambiar salario mínimo");
            System.out.println("9) Eliminar empleado");
            System.out.println("0) Salir");

            System.out.print("Opción: ");
            String op = sc.nextLine();

            switch (op) {
                case "1": agregar(); break;
                case "2": editar(); break;
                case "3": listar(); break;
                case "4": entrada(); break;
                case "5": salida(); break;
                case "6": incapacidad(); break;
                case "7": informe(); break;
                case "8": cambiarMinimo(); break;
                case "9": eliminar(); break;
                case "0": return;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        mostrarTitulo();
        cargar();
        menu();
        guardar();
    }
}

