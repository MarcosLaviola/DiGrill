package com.dgrill.controller;

import com.dgrill.dto.ResumoVendas;
import com.dgrill.export.ResumoVendasExcelExporter;
import com.dgrill.export.ResumoVendasPdfExporter;
import com.dgrill.service.ResumoVendasService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ResumoVendasController {

    private static final MediaType TIPO_EXCEL =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ResumoVendasService resumoVendasService;
    private final ResumoVendasPdfExporter pdfExporter;
    private final ResumoVendasExcelExporter excelExporter;

    public ResumoVendasController(ResumoVendasService resumoVendasService,
                                  ResumoVendasPdfExporter pdfExporter,
                                  ResumoVendasExcelExporter excelExporter) {
        this.resumoVendasService = resumoVendasService;
        this.pdfExporter = pdfExporter;
        this.excelExporter = excelExporter;
    }

    @GetMapping("/vendas/resumo")
    public String exibirResumoDoDia(Model model) {
        model.addAttribute("resumo", resumoVendasService.resumirDoDia());
        return "resumo-vendas";
    }

    @GetMapping("/vendas/resumo/exportar/pdf")
    public ResponseEntity<byte[]> exportarPdf() {
        ResumoVendas resumo = resumoVendasService.resumirDoDia();
        return criarDownload(pdfExporter.exportar(resumo), nomeDoArquivo(resumo, "pdf"), MediaType.APPLICATION_PDF);
    }

    @GetMapping("/vendas/resumo/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel() {
        ResumoVendas resumo = resumoVendasService.resumirDoDia();
        return criarDownload(excelExporter.exportar(resumo), nomeDoArquivo(resumo, "xlsx"), TIPO_EXCEL);
    }

    private String nomeDoArquivo(ResumoVendas resumo, String extensao) {
        return "resumo-vendas-" + resumo.data().replace('/', '-') + "." + extensao;
    }

    private ResponseEntity<byte[]> criarDownload(byte[] conteudo, String nomeDoArquivo, MediaType tipo) {
        ContentDisposition anexo = ContentDisposition.attachment().filename(nomeDoArquivo).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, anexo.toString())
                .contentType(tipo)
                .body(conteudo);
    }
}
