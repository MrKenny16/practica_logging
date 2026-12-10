package mx.unison;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.XMLFormatter;

public class ProcesadorCalificaciones {

    private static final Logger LOG =
            Logger.getLogger(ProcesadorCalificaciones.class.getName());

    public static void main(String[] args) {
        configurarLogger();

        try {
            LOG.info("Inicio de la aplicación");

            if (args.length == 0) {
                LOG.severe("No se especificó archivo de entrada");
                return;
            }

            String nombreArchivo = args[0];
            LOG.config("Archivo configurado: " + nombreArchivo);

            procesarArchivo(nombreArchivo);

            LOG.info("Fin de la aplicación");
        } finally {
            cerrarHandlers();
        }
    }

    private static void procesarArchivo(String nombreArchivo) {
        int registros = 0;
        int validos = 0;
        int invalidos = 0;
        double suma = 0;

        try (BufferedReader lector = new BufferedReader(new FileReader(nombreArchivo))) {
            LOG.fine("Archivo abierto correctamente: " + nombreArchivo);

            String linea;
            while ((linea = lector.readLine()) != null) {
                registros++;
                LOG.finer("Procesando línea " + registros + ": " + linea);

                try {
                    int calificacion = Integer.parseInt(linea.trim());

                    if (calificacion < 0 || calificacion > 100) {
                        invalidos++;
                        LOG.warning("Valor fuera de rango en línea " + registros + ": " + calificacion);
                        continue;
                    }

                    validos++;
                    suma += calificacion;
                    LOG.fine("Calificación válida en línea " + registros + ": " + calificacion);
                    LOG.finest("Estado acumulado -> suma=" + suma + ", válidos=" + validos + ", inválidos=" + invalidos);

                } catch (NumberFormatException e) {
                    invalidos++;
                    LOG.warning("Dato no numérico en línea " + registros + ": " + linea);
                }
            }

            LOG.info("Número total de registros procesados: " + registros);
            LOG.info("Número de registros válidos: " + validos);
            LOG.info("Número de registros inválidos: " + invalidos);

            if (validos > 0) {
                double promedio = suma / validos;
                LOG.info("Promedio calculado: " + promedio);
            } else {
                LOG.warning("No se encontraron calificaciones válidas para calcular el promedio");
            }

            LOG.info("Fin del procesamiento del archivo: " + nombreArchivo);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error al procesar archivo: " + nombreArchivo, e);
        }
    }

    private static void configurarLogger() {
        try {
            LOG.setUseParentHandlers(false);
            LOG.setLevel(Level.ALL);

            ConsoleHandler consola = new ConsoleHandler();
            consola.setLevel(Level.INFO);
            LOG.addHandler(consola);

            FileHandler archivoTexto = new FileHandler("procesador.log");
            archivoTexto.setEncoding("UTF-8");
            archivoTexto.setLevel(Level.ALL);
            archivoTexto.setFormatter(new SimpleFormatter());
            LOG.addHandler(archivoTexto);

            FileHandler archivoXml = new FileHandler("Logging.xml");
            archivoXml.setEncoding("UTF-8");
            archivoXml.setLevel(Level.FINE);
            archivoXml.setFormatter(new XMLFormatter());
            LOG.addHandler(archivoXml);

            LOG.config("Handlers configurados -> Consola: INFO, procesador.log: ALL (texto), Logging.xml: FINE (XML)");

        } catch (IOException e) {
            System.err.println("No fue posible configurar el sistema de logging: " + e.getMessage());
        }
    }

    private static void cerrarHandlers() {
        for (Handler handler : LOG.getHandlers()) {
            handler.flush();
            handler.close();
            LOG.removeHandler(handler);
        }
    }
}
