package com.wattron.service;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class CsvExportServiceTest {
 @Test void geraBomSeparadorENeutralizaFormulaEFormataNumeroNegativo(){var bytes=new CsvExportService().gerar(List.of("Nome","Valor"),List.of(List.of("=cmd()",new java.math.BigDecimal("-12.50"))));String s=new String(bytes,java.nio.charset.StandardCharsets.UTF_8);assertTrue(s.startsWith("\uFEFF"));assertTrue(s.contains(";"));assertTrue(s.contains("'=cmd()"));assertTrue(s.contains("-12,50"));assertFalse(s.contains("'-12,50"));}
 @Test void formataDatasNoPadraoBrasileiro(){var linhas=List.of(List.of(java.time.LocalDate.of(2026,12,18),java.time.LocalDateTime.of(2026,12,18,14,5)));String csv=new String(new CsvExportService().gerar(List.of("Data","Confirmado em"),linhas),java.nio.charset.StandardCharsets.UTF_8);assertTrue(csv.contains("18/12/2026"));assertTrue(csv.contains("18/12/2026 14:05"));}
}
