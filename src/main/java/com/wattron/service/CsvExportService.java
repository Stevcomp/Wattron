package com.wattron.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service public class CsvExportService {
 public byte[] gerar(List<String> cabecalho,List<? extends List<?>> linhas){
  StringBuilder csv=new StringBuilder("\uFEFF"); linha(csv,cabecalho);
  linhas.forEach(l->linha(csv,l)); return csv.toString().getBytes(StandardCharsets.UTF_8);
 }
 public String nome(String assunto){return assunto+"-"+LocalDate.now()+".csv";}
 private void linha(StringBuilder out,List<?> valores){
  for(int i=0;i<valores.size();i++){if(i>0)out.append(';');Object v=valores.get(i);String s=v==null?"":v instanceof BigDecimal b?b.toPlainString().replace('.',','):v instanceof java.time.LocalDate d?d.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")):v instanceof java.time.LocalDateTime d?d.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")):v.toString();
   boolean numeric=v instanceof Number;
   if(!numeric && s.matches("^[\\s]*[=+@-].*"))s="'"+s; s=s.replace("\"","\"\"");out.append('"').append(s).append('"');}
  out.append("\r\n");
 }
}
