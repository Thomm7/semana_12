import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Paciente {
    private String nombre;
    private String sintomas;
    private int prioridad; // 1: Rojo (emergencia), 2: Amarillo (urgente), 3: Verde (no urgente)
    private LocalDateTime horaLlegada;

    public Paciente(String nombre, String sintomas, int prioridad) {
        this.nombre = nombre;
        this.sintomas = sintomas;
        this.prioridad = prioridad;
        this.horaLlegada = LocalDateTime.now();
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getSintomas() { return sintomas; }
    public int getPrioridad() { return prioridad; }
    public LocalDateTime getHoraLlegada() { return horaLlegada; }

    @Override
    public String toString() {
        String nivelPrioridad = "";
        switch (prioridad) {
            case 1: nivelPrioridad = "ROJO"; break;
            case 2: nivelPrioridad = "AMARILLO"; break;
            case 3: nivelPrioridad = "VERDE"; break;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return String.format("Paciente: %s | Sintomas: %s | Prioridad: %s | Llegada: %s",
                nombre, sintomas, nivelPrioridad, horaLlegada.format(formatter));
    }
}

class SistemaTriage {
    private Queue<Paciente> colaAlta;    // Prioridad 1 - Rojo
    private Queue<Paciente> colaMedia;   // Prioridad 2 - Amarillo
    private Queue<Paciente> colaBaja;    // Prioridad 3 - Verde
    private Stack<Paciente> historialAtenciones;
    private LinkedList<Paciente> pacientesAtendidos;
    private Map<Integer, Integer> contadores;

    public SistemaTriage() {
        colaAlta = new LinkedList<>();
        colaMedia = new LinkedList<>();
        colaBaja = new LinkedList<>();
        historialAtenciones = new Stack<>();
        pacientesAtendidos = new LinkedList<>();
        contadores = new HashMap<>();
        contadores.put(1, 0); // Rojo
        contadores.put(2, 0); // Amarillo
        contadores.put(3, 0); // Verde
    }

    // Registrar paciente segun prioridad
    public void registrarPaciente(String nombre, String sintomas, int prioridad) {
        if (prioridad < 1 || prioridad > 3) {
            throw new IllegalArgumentException("La prioridad debe ser 1, 2 o 3");
        }

        Paciente paciente = new Paciente(nombre, sintomas, prioridad);

        // Ofrecer a la cola correspondiente segun prioridad
        if (prioridad == 1) {
            colaAlta.offer(paciente);
        } else if (prioridad == 2) {
            colaMedia.offer(paciente);
        } else {
            colaBaja.offer(paciente);
        }

        contadores.put(prioridad, contadores.get(prioridad) + 1);
        System.out.println("Paciente registrado: " + paciente);
    }

    // Ver siguiente paciente sin atender
    public Paciente verSiguiente() {
        if (!colaAlta.isEmpty()) {
            Paciente siguiente = colaAlta.peek();
            System.out.println("Siguiente paciente (ROJO): " + siguiente);
            return siguiente;
        } else if (!colaMedia.isEmpty()) {
            Paciente siguiente = colaMedia.peek();
            System.out.println("Siguiente paciente (AMARILLO): " + siguiente);
            return siguiente;
        } else if (!colaBaja.isEmpty()) {
            Paciente siguiente = colaBaja.peek();
            System.out.println("Siguiente paciente (VERDE): " + siguiente);
            return siguiente;
        } else {
            System.out.println("No hay pacientes en espera");
            return null;
        }
    }

    // Atender paciente segun reglas de triage
    public Paciente atender() {
        Paciente atendido = null;

        // Poll segun prioridad: primero alta, luego media, luego baja
        if (!colaAlta.isEmpty()) {
            atendido = colaAlta.poll();
            System.out.println("Atendiendo ROJO: " + atendido);
        } else if (!colaMedia.isEmpty()) {
            atendido = colaMedia.poll();
            System.out.println("Atendiendo AMARILLO: " + atendido);
        } else if (!colaBaja.isEmpty()) {
            atendido = colaBaja.poll();
            System.out.println("Atendiendo VERDE: " + atendido);
        } else {
            System.out.println("No hay pacientes para atender");
            return null;
        }

        // Actualizar contadores y historial
        contadores.put(atendido.getPrioridad(), contadores.get(atendido.getPrioridad()) - 1);
        historialAtenciones.push(atendido);
        pacientesAtendidos.add(atendido);

        return atendido;
    }

    // Mostrar contadores por prioridad
    public void mostrarContadores() {
        System.out.println("\nCONTADORES POR PRIORIDAD:");
        System.out.println("Rojo (Emergencia): " + contadores.get(1));
        System.out.println("Amarillo (Urgente): " + contadores.get(2));
        System.out.println("Verde (No urgente): " + contadores.get(3));
        System.out.println("Total en espera: " + (colaAlta.size() + colaMedia.size() + colaBaja.size()));
    }

    // Deshacer ultima atencion
    public boolean deshacerAtencion() {
        if (historialAtenciones.isEmpty()) {
            System.out.println("No hay atenciones para deshacer");
            return false;
        }

        Paciente ultimoAtendido = historialAtenciones.pop();
        pacientesAtendidos.removeLast();

        // Reinsertar en la cola correspondiente segun prioridad
        if (ultimoAtendido.getPrioridad() == 1) {
            colaAlta.offer(ultimoAtendido);
        } else if (ultimoAtendido.getPrioridad() == 2) {
            colaMedia.offer(ultimoAtendido);
        } else {
            colaBaja.offer(ultimoAtendido);
        }

        contadores.put(ultimoAtendido.getPrioridad(), contadores.get(ultimoAtendido.getPrioridad()) + 1);
        System.out.println("Deshecha atencion de: " + ultimoAtendido);
        return true;
    }

    // Generar reporte detallado
    public void generarReporte() {
        System.out.println("\nREPORTE DEL SISTEMA DE TRIAGE");
        System.out.println("==============================");

        System.out.println("\nPACIENTES ROJO - EMERGENCIA (" + colaAlta.size() + "):");
        mostrarCola(colaAlta);

        System.out.println("\nPACIENTES AMARILLO - URGENTE (" + colaMedia.size() + "):");
        mostrarCola(colaMedia);

        System.out.println("\nPACIENTES VERDE - NO URGENTE (" + colaBaja.size() + "):");
        mostrarCola(colaBaja);

        System.out.println("\nPACIENTES ATENDIDOS (" + pacientesAtendidos.size() + "):");
        if (pacientesAtendidos.isEmpty()) {
            System.out.println("No hay pacientes atendidos");
        } else {
            int posicion = 1;
            for (Paciente p : pacientesAtendidos) {
                System.out.println(posicion + ". " + p);
                posicion++;
            }
        }

        mostrarContadores();
    }

    // Metodo auxiliar para mostrar una cola
    private void mostrarCola(Queue<Paciente> cola) {
        if (cola.isEmpty()) {
            System.out.println("No hay pacientes en esta categoria");
        } else {
            int posicion = 1;
            for (Paciente p : cola) {
                System.out.println(posicion + ". " + p);
                posicion++;
            }
        }
    }

    // Metodo para mostrar estado actual
    public void mostrarEstado() {
        System.out.println("\nESTADO ACTUAL DEL TRIAGE:");
        System.out.println("Rojo en espera: " + colaAlta.size());
        System.out.println("Amarillo en espera: " + colaMedia.size());
        System.out.println("Verde en espera: " + colaBaja.size());
        System.out.println("Total atendidos: " + pacientesAtendidos.size());
        verSiguiente();
    }
}

public class Main {
    public static void main(String[] args) {
        SistemaTriage triage = new SistemaTriage();
        Scanner scanner = new Scanner(System.in);

        System.out.println("SISTEMA DE TRIAGE - HOSPITAL URGENCIAS");
        System.out.println("=======================================");

        while (true) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Registrar paciente");
            System.out.println("2. Ver siguiente paciente");
            System.out.println("3. Atender paciente");
            System.out.println("4. Mostrar contadores");
            System.out.println("5. Generar reporte completo");
            System.out.println("6. Deshacer ultima atencion");
            System.out.println("7. Mostrar estado actual");
            System.out.println("8. Salir");
            System.out.print("Seleccione una opcion: ");

            int opcion = scanner.nextInt();
            scanner.nextLine(); // limpiar buffer

            switch (opcion) {
                case 1:
                    System.out.print("Nombre del paciente: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Sintomas: ");
                    String sintomas = scanner.nextLine();
                    System.out.print("Prioridad (1=Rojo, 2=Amarillo, 3=Verde): ");
                    int prioridad = scanner.nextInt();
                    scanner.nextLine(); // limpiar buffer
                    triage.registrarPaciente(nombre, sintomas, prioridad);
                    break;

                case 2:
                    triage.verSiguiente();
                    break;

                case 3:
                    triage.atender();
                    break;

                case 4:
                    triage.mostrarContadores();
                    break;

                case 5:
                    triage.generarReporte();
                    break;

                case 6:
                    triage.deshacerAtencion();
                    break;

                case 7:
                    triage.mostrarEstado();
                    break;

                case 8:
                    System.out.println("Saliendo del sistema...");
                    scanner.close();
                    return;

                default:
                    System.out.println("Opcion no valida. Intente nuevamente.");
            }
        }
    }
}