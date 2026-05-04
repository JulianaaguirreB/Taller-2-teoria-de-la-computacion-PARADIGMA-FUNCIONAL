//Juliana Aguirre Ballesteros , Valentina Carrillo Peñuela , Brandon García Rodríguez, Carol Alexa Robayo Fuentes
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;

class Main {
    static Function<Integer, String> especiales = n -> List.of(
            "cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez",
            "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve", "veinte",
            "veintiuno", "veintidós", "veintitrés", "veinticuatro", "veinticinco", "veintiséis", "veintisiete", "veintiocho", "veintinueve"
    ).get(n);
    static Function<Integer, String> decenas = n -> List.of(
            "", "", "", "treinta", "cuarenta", "cincuenta",
            "sesenta", "setenta", "ochenta", "noventa").get(n);

    private static final Function<Integer, String> montoEscrito = n ->
            Optional.of(n)
                    .filter(num -> num >= 30)
                    .map(num -> {
                        final int dec = num / 10;
                        final int uni = num % 10;
                        return (uni > 0)
                                ? decenas.apply(dec) + " y " + especiales.apply(uni)
                                : decenas.apply(dec);
                    })
                    .orElseGet(() -> especiales.apply(n));

        //  ACTIVIDAD 1: 
        // Lista de prefijos de centenas: indice = digito de centenas
    static Function<Integer, String> centenas = n -> List.of(
            "", "cien", "doscientos", "trescientos", "cuatrocientos", "quinientos",
            "seiscientos", "setecientos", "ochocientos", "novecientos"
    ).get(n);
    // Convierte numeros del 0 al 999 a palabras
    // Si n >= 100 va a extrae centena y el resto  del 0..99 y en el caso especial: 100 es "cien" pero 101..199 es "ciento"
    private static final Function<Integer, String> cientosEscritos = n ->
            Optional.of(n)
                    .filter(num -> num >= 100)
                    .map(num -> {
                        final int cen = num / 100;
                        final int resto = num % 100;
                        final String prefijoCen = (cen == 1 && resto > 0) ? "ciento" : centenas.apply(cen);
                        return (resto > 0)
                                ? prefijoCen + " " + montoEscrito.apply(resto)
                                : prefijoCen;
                    })
                    .orElseGet(() -> montoEscrito.apply(n));
        
    // ACTIVIDAD 2: 
    // Convierte numeros del 0 al 999.999 a palabras y si n >= 1000: extrae los miles y el resto del 0 al 999.
    // Caso especial: 1000 es "mil" y no un "un mil"

    private static final Function<Integer, String> milesEscritos = n ->
            Optional.of(n)
                .filter(num -> num >= 1000)
                .map(num -> {
                    final int miles = num / 1000;
                    final int resto = num % 1000;
                    final String prefijoMil = (miles == 1) ? "mil" : cientosEscritos.apply(miles) + " mil";
                    return (resto > 0)
                    ? prefijoMil + " " + cientosEscritos.apply(resto)
                    : prefijoMil;
                })
                    .orElseGet(() -> cientosEscritos.apply(n)); 
    
    // --- ACTIVIDAD 3: 
    // Convierte numeros del 0 al 999.999.999 a palabras y si n >= 1.000.000 va a extraer los millones y el resto 0..999.999
    //"un millon" para 1 millon, "X millones" para X > 1
    private static final Function<Integer, String> millonesEscritos = n ->
            Optional.of(n)
            .filter(num -> num >= 1_000_000)
            .map(num -> {
                final int millones = num / 1_000_000;
                final int resto = num % 1_000_000;
                final String prefijoMillon = (millones == 1)
                    ? "un millón"
                    : cientosEscritos.apply(millones) + " millones";
                return (resto > 0)
                    ? prefijoMillon + " " + milesEscritos.apply(resto)
                    : prefijoMillon;
            })
    .orElseGet(() -> milesEscritos.apply(n));
                
    // --- ACTIVIDAD 4: 
    // Si el número es negativo, antepone "menos" y convierte el valor absoluto
    // Usa millonesEscritos como función principal de conversion

    private static final Function<Integer, String> numeroALetras = n ->
        Optional.of(n)
        .filter(num -> num < 0)
        .map(num -> "menos " + millonesEscritos.apply(-num))
        .orElseGet(() -> millonesEscritos.apply(n));
 
                    
    // --- ACTIVIDAD 5: 
    public static void main(String[] args) {
        // Pruebas con los casos representativos del enunciado
        IntStream.of(
                0, 1, 15, -21, 100, 101, 500,
                1000, 1001, -10500, 100000,
                1000000, -5250300, 100000000,
                1523405, 123456789
        )
        .mapToObj(n -> String.format("%12d : %s", n, numeroALetras.apply(n)))
        .forEach(System.out::println);
    }
}