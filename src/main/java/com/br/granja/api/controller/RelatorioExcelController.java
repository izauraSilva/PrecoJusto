package com.br.granja.api.controller;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.br.granja.repository.PatoRelatorioExcelProjection;
import com.br.granja.service.PatoRelatorioExcelService;

@RestController
public class RelatorioExcelController {
	
	private static final DateTimeFormatter VENDA_FMT =
	        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	
	private final PatoRelatorioExcelService relatorioService;

    public RelatorioExcelController(PatoRelatorioExcelService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/api/v1/relatorio/excel")
    public ResponseEntity<byte[]> gerarExcel(
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) throws Exception {

        LocalDateTime dtInicio = dataInicio != null ? LocalDateTime.parse(dataInicio) : null;
        LocalDateTime dtFim = dataFim != null ? LocalDateTime.parse(dataFim) : null;

        List<PatoRelatorioExcelProjection> dados = relatorioService.getRelatorio(dtInicio, dtFim);

        try (var workbook = new XSSFWorkbook()) {
            var sheet = workbook.createSheet("Relatório Patos");

            String[] colunas = {"ID", "Nome", "Nome Mãe", "Papel", "Tem Filhos", "Status", "Cliente", "Tipo Cliente", "Valor Total", "Data Venda", "Vendedor"};
            var header = sheet.createRow(0);
            for (int i = 0; i < colunas.length; i++) header.createCell(i).setCellValue(colunas[i]);

            int rowIdx = 1;
            for (PatoRelatorioExcelProjection pato : dados) {
                var row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(pato.getPatoId());
                row.createCell(1).setCellValue(pato.getPatoNome());
                row.createCell(2).setCellValue(pato.getPatoMaeNome());
                row.createCell(3).setCellValue(pato.getPapelPato());
                row.createCell(4).setCellValue(pato.getTemFilhos());
                row.createCell(5).setCellValue(pato.getStatusPato());
                row.createCell(6).setCellValue(pato.getCliente());
                row.createCell(7).setCellValue(pato.getTipoCliente());
                row.createCell(8).setCellValue(pato.getValorTotalVenda() != null ? pato.getValorTotalVenda() : 0);
                row.createCell(9).setCellValue(
                	    Optional.ofNullable(pato.getDataHoraVenda())
                	            .map(t -> t.format(VENDA_FMT))
                	            .orElse("")
                	);
                row.createCell(10).setCellValue(pato.getVendedor());
            }

            for (int i = 0; i < colunas.length; i++) sheet.autoSizeColumn(i);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio_patos.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(out.toByteArray());
        }
    }

}
