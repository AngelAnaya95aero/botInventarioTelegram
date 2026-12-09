package bot;

// ============================================================
//  LogicaBot.java  ->  LA LOGICA DE TU BOT (ESTE SI ES TUYO)
//
//  Por ahora es un ECO: responde exactamente lo mismo que le
//  escribas. Sirve para comprobar que tu bot ya quedo conectado
//  y respondiendo en Telegram.
//
//  Mas adelante, este metodo responder() es donde va la logica
//  de tu integradora: pedirle los datos a tu API con ClienteApi
//  y armar la respuesta.
// ============================================================

public class LogicaBot {

    private final int LIMITE = 30;
    private String[] nombres = new String[LIMITE];
    private double[] precios = new double[LIMITE];
    private int[] existencias = new int[LIMITE];
    private int contador = 0;


    private int estado = 0;
    private String nombreTemp = "";
    private double precioTemp = 0;
    private int posVenta = -1;

    public String responder(String mensajeUsuario) {
        if (mensajeUsuario == null) {
            return "";
        }
        String msg = mensajeUsuario.trim();

        if (estado == 7) {
            if (msg.equalsIgnoreCase("hola")) {
                estado = 0;
                return menu();
            }
            return "";
        }

        if (msg.equalsIgnoreCase("cancelar") && estado != 0) {
            estado = 0;
            nombreTemp = "";
            precioTemp = 0;
            posVenta = -1;
            return "Cancelado. Volvimos al menu.\n\n" + menu();
        }

        if (estado == 0) {
            if (msg.equalsIgnoreCase("hola") || msg.equalsIgnoreCase("menu")) {
                return menu();
            }

            switch (msg) {
                case "1":
                    if (contador >= LIMITE) {
                        return "Ya no caben mas productos (maximo 30).";
                    }
                    estado = 1;
                    return "Como se llama el producto?";
                case "2":
                    return mostrarLista();
                case "3":
                    if (contador == 0) {
                        return "Aun no hay productos registrados.";
                    }
                    estado = 4;
                    return "Que producto quieres buscar?";
                case "4":
                    if (contador == 0) {
                        return "No hay productos para vender.";
                    }
                    estado = 5;
                    return "Que producto vas a vender?";
                case "5":
                    return reporte();
                case "6":
                    estado = 7;
                    return "Nos vemos. Escribe 'hola' cuando quieras activar el bot otra vez.";
                default:
                    return "No entendi esa opcion. Escribe 'hola' o 'menu'.";
            }
        }

        if (estado == 1) {
            if (msg.isEmpty()) {
                return "Escribe un nombre valido:";
            }
            nombreTemp = msg;
            estado = 2;
            return "Cuanto cuesta? (mayor a 0):";
        }

        if (estado == 2) {
            try {
                double p = Double.parseDouble(msg);
                if (p <= 0) {
                    return "El precio tiene que ser mayor a 0. Pon otro valor:";
                }
                precioTemp = p;
                estado = 3;
                return "Cuantas piezas hay en existencia?";
            } catch (NumberFormatException e) {
                return "Eso no es un numero valido para el precio, intenta de nuevo:";
            }
        }

        if (estado == 3) {
            try {
                int cant = Integer.parseInt(msg);
                if (cant < 0) {
                    return "La existencia no puede ser negativa. Intenta otra vez:";
                }
                nombres[contador] = nombreTemp;
                precios[contador] = precioTemp;
                existencias[contador] = cant;
                contador++;

                estado = 0;
                nombreTemp = "";
                precioTemp = 0;
                return "Listo, producto guardado.\n\n" + menu();
            } catch (NumberFormatException e) {
                return "Pon un numero entero para la existencia:";
            }
        }

        if (estado == 4) {
            int idx = buscar(msg);
            estado = 0;
            if (idx == -1) {
                return "No encontre ese producto.\n\n" + menu();
            }
            return nombres[idx] + " -> Precio: $" + precios[idx] + " | Existencia: " + existencias[idx] + "\n\n" + menu();
        }

        if (estado == 5) {
            int idx = buscar(msg);
            if (idx == -1) {
                estado = 0;
                return "Ese producto no existe.\n\n" + menu();
            }
            posVenta = idx;
            estado = 6;
            return "Cuantas piezas de " + nombres[idx] + " se van a vender?";
        }

        if (estado == 6) {
            try {
                int vender = Integer.parseInt(msg);
                if (vender <= 0) {
                    return "Ingresa una cantidad mayor a 0:";
                }
                if (vender > existencias[posVenta]) {
                    int actual = existencias[posVenta];
                    String nom = nombres[posVenta];
                    estado = 0;
                    posVenta = -1;
                    return "No alcanza, solo quedan " + actual + " de " + nom + ".\n\n" + menu();
                }

                existencias[posVenta] -= vender;
                int quedan = existencias[posVenta];
                String nom = nombres[posVenta];
                estado = 0;
                posVenta = -1;
                return "Venta hecha. Quedan " + quedan + " de " + nom + ".\n\n" + menu();
            } catch (NumberFormatException e) {
                return "Escribe un numero entero:";
            }
        }

        return menu();
    }

    private String menu() {
        return "1. Agregar producto\n" +
                "2. Mostrar inventario\n" +
                "3. Buscar producto\n" +
                "4. Vender\n" +
                "5. Reporte\n" +
                "6. Salir\n" +
                "(Escribe 'cancelar' para volver al menu)";
    }

    private String mostrarLista() {
        if (contador == 0) {
            return "El inventario esta vacio.\n\n" + menu();
        }
        String salida = "";
        for (int i = 0; i < contador; i++) {
            salida += (i + 1) + ". " + nombres[i] + " - $" + precios[i] + " - " + existencias[i] + " pzas\n";
        }
        return salida + "\n" + menu();
    }

    private int buscar(String nombre) {
        for (int i = 0; i < contador; i++) {
            if (nombres[i].equalsIgnoreCase(nombre)) {
                return i;
            }
        }
        return -1;
    }

    private String reporte() {
        if (contador == 0) {
            return "No hay datos para el reporte.\n\n" + menu();
        }
        double total = 0;
        int masCaro = 0;
        for (int i = 0; i < contador; i++) {
            total += precios[i] * existencias[i];
            if (precios[i] > precios[masCaro]) {
                masCaro = i;
            }
        }
        return "Valor total del inventario: $" + String.format("%.2f", total) + "\n" +
                "Producto mas caro: " + nombres[masCaro] + " ($" + precios[masCaro] + ")\n\n" +
                menu();
    }
}


