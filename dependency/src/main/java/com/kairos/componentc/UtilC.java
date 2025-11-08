package com.kairos.componentc;

import com.kairos.componentc.model.Producto;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Component C: utilidades reutilizables sin Spring.
 */
public final class UtilC {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private UtilC() {}

    /**
     * Suma total = Σ (precioUnitario * cantidad) de los productos.
     */
    public static BigDecimal calcularTotal(List<Producto> productos) {
        if (productos == null || productos.isEmpty()) return BigDecimal.ZERO;
        return productos.stream()
                .map(p -> p == null ? BigDecimal.ZERO : safe(p.getPrecioUnitario()).multiply(BigDecimal.valueOf(p.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal safe(BigDecimal n) { return n == null ? BigDecimal.ZERO : n; }

    /**
     * Genera un código único con prefijo del tipo de entidad, fecha y UUID corto.
     * Ej: PED-20251107-ABC123
     */
    public static String generarCodigoUnico(String tipoEntidad) {
        String prefix = tipoEntidad == null ? "GEN" : tipoEntidad.trim().toUpperCase(Locale.ROOT);
        String fecha = java.time.LocalDate.now().toString().replace("-", "");
        String shortUuid = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        return prefix + '-' + fecha + '-' + shortUuid;
    }

    /**
     * Invoca un endpoint GET y devuelve el cuerpo como String.
     * Puede usarse para llamar Component A (8080) o B (8081).
     */
    public static String invocarEndpointGet(String url) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            Instant t0 = Instant.now();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            Duration d = Duration.between(t0, Instant.now());
            // Devolver sólo el cuerpo si es 200 y Content-Type JSON para evitar contaminar la respuesta consumida por el frontend
            String contentType = res.headers().firstValue("Content-Type").orElse("");
            if (res.statusCode() >= 200 && res.statusCode() < 300 && contentType.contains("application/json")) {
                return res.body();
            }
            // Para otros casos devolver objeto mínimo JSON describiendo el estado
            return "{\"status\":" + res.statusCode() + ",\"elapsedMs\":" + d.toMillis() + ",\"body\":\"" + escapeJson(res.body()) + "\"}";
        } catch (Exception ex) {
            return "{\"error\":\"" + escapeJson(ex.getClass().getSimpleName() + ": " + ex.getMessage()) + "\"}";
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
