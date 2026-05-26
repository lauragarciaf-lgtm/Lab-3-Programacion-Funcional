import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) throws IOException {

        // leer el csv y convertir cada linea en un objeto Temperatura
        // filter -> quitar el encabezado
        // map    -> convertir cada linea en objeto
        // collect -> guardar todo en una lista
        List<Temperatura> lista = Files.lines(Paths.get("Temperaturas.csv"))
                .filter(linea -> !linea.startsWith("Ciudad"))
                .map(linea -> {
                    String[] partes = linea.split(",");
                    return new Temperatura(partes[0], partes[1], Double.parseDouble(partes[2]));
                })
                .collect(Collectors.toList());

        System.out.println("Registros cargados: " + lista.size());

        Scanner sc = new Scanner(System.in);
        int opcion = -1;

        while (opcion != 0) {

            System.out.println("\n---- Menu ----");
            System.out.println("1. Grafica de promedios por rango de fechas");
            System.out.println("2. Ciudad mas calurosa y menos calurosa en una fecha");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");
            opcion = sc.nextInt();
            sc.nextLine();

            if (opcion == 1) {

                System.out.print("Fecha inicio (dd/MM/yyyy): ");
                String inicio = sc.nextLine();

                System.out.print("Fecha fin (dd/MM/yyyy): ");
                String fin = sc.nextLine();

                // filter -> solo registros en el rango de fechas
                // collect -> agrupar por ciudad y sacar el promedio
                Map<String, Double> promedios = lista.stream()
                        .filter(t -> t.getFecha().compareTo(inicio) >= 0
                                  && t.getFecha().compareTo(fin) <= 0)
                        .collect(Collectors.groupingBy(
                                Temperatura::getCiudad,
                                Collectors.averagingDouble(Temperatura::getGrados)
                        ));

                // sorted -> ordenar de mayor a menor promedio
                // collect -> volver a lista para recorrer
                List<Map.Entry<String, Double>> ordenado = promedios.entrySet().stream()
                        .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                        .collect(Collectors.toList());

                System.out.println("\nPromedio de temperatura por ciudad:");
                double max = ordenado.get(0).getValue();
                for (Map.Entry<String, Double> entry : ordenado) {
                    int barras = (int) ((entry.getValue() / max) * 30);
                    String barra = "#".repeat(barras);
                    System.out.printf("%-15s | %-30s %.2f C%n",
                            entry.getKey(), barra, entry.getValue());
                }

            } else if (opcion == 2) {

                System.out.print("Ingrese la fecha (dd/MM/yyyy): ");
                String fecha = sc.nextLine();

                // filter -> solo registros de esa fecha
                // collect -> guardar en lista
                List<Temperatura> delDia = lista.stream()
                        .filter(t -> t.getFecha().equals(fecha))
                        .collect(Collectors.toList());

                if (delDia.isEmpty()) {
                    System.out.println("No hay datos para esa fecha.");
                } else {
                    // sorted -> ordenar de mayor a menor
                    List<Temperatura> ordenados = delDia.stream()
                            .sorted((a, b) -> Double.compare(b.getGrados(), a.getGrados()))
                            .collect(Collectors.toList());

                    Temperatura masCalurosa   = ordenados.get(0);
                    Temperatura menosCalurosa = ordenados.get(ordenados.size() - 1);

                    System.out.println("Ciudad mas calurosa:   " + masCalurosa.getCiudad()
                            + " -> " + masCalurosa.getGrados() + " C");
                    System.out.println("Ciudad menos calurosa: " + menosCalurosa.getCiudad()
                            + " -> " + menosCalurosa.getGrados() + " C");
                }

            } else if (opcion != 0) {
                System.out.println("Opcion invalida");
            }
        }

        System.out.println("Hasta luego!");
        sc.close();
    }
}
