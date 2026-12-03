package pe.edu.senati.citas_cliente_web.dto;

import java.math.BigDecimal;

/** Una fila del reporte: nombre, cantidad y total (el total puede ser null). */
public record ReporteDTO(String nombre, Long cantidad, BigDecimal total) {
}
