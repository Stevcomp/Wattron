package com.wattron.service;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class CsvExportServiceTest {
 @Test void geraBomSeparadorENeutralizaFormula(){var bytes=new CsvExportService().gerar(List.of("Nome","Valor"),List.of(List.of("=cmd()","12,50")));String s=new String(bytes,java.nio.charset.StandardCharsets.UTF_8);assertTrue(s.startsWith("\uFEFF"));assertTrue(s.contains(";"));assertTrue(s.contains("'=cmd()"));}
}
