package com.dgrill.export;

import com.dgrill.dto.ResumoVendas;
import com.dgrill.dto.ResumoVendas.Movimentacao;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ResumoVendasPdfExporter {

    private static final Color LARANJA = new Color(0xFF, 0x66, 0x00);
    private static final Color GRAFITE = new Color(0x1D, 0x22, 0x2B);
    private static final Color CINZA = new Color(0x6B, 0x72, 0x80);
    private static final Color LINHA = new Color(0xE5, 0xE7, 0xEB);
    private static final Color FUNDO_SUAVE = new Color(0xF3, 0xF4, 0xF6);

    private static final Font FONTE_MARCA = new Font(Font.HELVETICA, 22, Font.BOLD, LARANJA);
    private static final Font FONTE_TITULO = new Font(Font.HELVETICA, 14, Font.BOLD, GRAFITE);
    private static final Font FONTE_SUAVE = new Font(Font.HELVETICA, 9, Font.NORMAL, CINZA);
    private static final Font FONTE_ROTULO = new Font(Font.HELVETICA, 8, Font.BOLD, CINZA);
    private static final Font FONTE_METRICA = new Font(Font.HELVETICA, 16, Font.BOLD, GRAFITE);
    private static final Font FONTE_CABECALHO = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font FONTE_TEXTO = new Font(Font.HELVETICA, 10, Font.NORMAL, GRAFITE);
    private static final Font FONTE_TOTAL = new Font(Font.HELVETICA, 10, Font.BOLD, GRAFITE);

    private static final DateTimeFormatter FORMATO_GERACAO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] exportar(ResumoVendas resumo) {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, 40, 40, 48, 40);
        try {
            PdfWriter.getInstance(documento, saida);
            documento.open();
            documento.add(criarCabecalho(resumo));
            documento.add(criarMetricas(resumo));
            documento.add(criarTabelaMovimentacoes(resumo));
            documento.add(criarRodape());
            documento.close();
        } catch (DocumentException erro) {
            throw new IllegalStateException("Não foi possível gerar o PDF do resumo de vendas.", erro);
        }
        return saida.toByteArray();
    }

    private Paragraph criarCabecalho(ResumoVendas resumo) {
        Paragraph cabecalho = new Paragraph();
        cabecalho.add(new Paragraph("D'Grill", FONTE_MARCA));
        cabecalho.add(new Paragraph("Resumo de vendas", FONTE_TITULO));
        Paragraph data = new Paragraph("Data de referência: " + resumo.data(), FONTE_SUAVE);
        data.setSpacingAfter(18);
        cabecalho.add(data);
        return cabecalho;
    }

    private PdfPTable criarMetricas(ResumoVendas resumo) {
        PdfPTable tabela = new PdfPTable(3);
        tabela.setWidthPercentage(100);
        tabela.setSpacingAfter(22);
        tabela.addCell(criarCartaoMetrica("TOTAL DE PEDIDOS", String.valueOf(resumo.totalPedidos())));
        tabela.addCell(criarCartaoMetrica("ITENS VENDIDOS", String.valueOf(resumo.itensVendidos())));
        tabela.addCell(criarCartaoMetrica("FATURAMENTO", formatarMoeda(resumo.faturamento())));
        return tabela;
    }

    private PdfPCell criarCartaoMetrica(String rotulo, String valor) {
        PdfPCell celula = new PdfPCell();
        celula.setBackgroundColor(FUNDO_SUAVE);
        celula.setBorderColor(Color.WHITE);
        celula.setBorderWidth(4);
        celula.setPadding(12);
        celula.addElement(new Paragraph(rotulo, FONTE_ROTULO));
        celula.addElement(new Paragraph(valor, FONTE_METRICA));
        return celula;
    }

    private PdfPTable criarTabelaMovimentacoes(ResumoVendas resumo) throws DocumentException {
        PdfPTable tabela = new PdfPTable(new float[] {1.2f, 4.5f, 1.5f, 2f});
        tabela.setWidthPercentage(100);

        tabela.addCell(criarCelulaCabecalho("HORÁRIO", Element.ALIGN_LEFT));
        tabela.addCell(criarCelulaCabecalho("PRODUTO", Element.ALIGN_LEFT));
        tabela.addCell(criarCelulaCabecalho("QUANTIDADE", Element.ALIGN_RIGHT));
        tabela.addCell(criarCelulaCabecalho("VALOR", Element.ALIGN_RIGHT));

        if (resumo.movimentacoes().isEmpty()) {
            PdfPCell vazio = criarCelula("Nenhuma venda registrada nesta data.", FONTE_SUAVE, Element.ALIGN_CENTER);
            vazio.setColspan(4);
            vazio.setPadding(18);
            tabela.addCell(vazio);
        }
        for (Movimentacao movimentacao : resumo.movimentacoes()) {
            tabela.addCell(criarCelula(movimentacao.horario(), FONTE_TEXTO, Element.ALIGN_LEFT));
            tabela.addCell(criarCelula(movimentacao.produto(), FONTE_TEXTO, Element.ALIGN_LEFT));
            tabela.addCell(criarCelula(String.valueOf(movimentacao.quantidade()), FONTE_TEXTO, Element.ALIGN_RIGHT));
            tabela.addCell(criarCelula(formatarMoeda(movimentacao.valor()), FONTE_TEXTO, Element.ALIGN_RIGHT));
        }

        PdfPCell rotuloTotal = criarCelula("Total", FONTE_TOTAL, Element.ALIGN_LEFT);
        rotuloTotal.setColspan(2);
        tabela.addCell(rotuloTotal);
        tabela.addCell(criarCelula(String.valueOf(resumo.itensVendidos()), FONTE_TOTAL, Element.ALIGN_RIGHT));
        tabela.addCell(criarCelula(formatarMoeda(resumo.faturamento()), FONTE_TOTAL, Element.ALIGN_RIGHT));
        return tabela;
    }

    private PdfPCell criarCelulaCabecalho(String texto, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto, FONTE_CABECALHO));
        celula.setBackgroundColor(GRAFITE);
        celula.setBorder(Rectangle.NO_BORDER);
        celula.setPadding(9);
        celula.setHorizontalAlignment(alinhamento);
        return celula;
    }

    private PdfPCell criarCelula(String texto, Font fonte, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto, fonte));
        celula.setBorder(Rectangle.BOTTOM);
        celula.setBorderColor(LINHA);
        celula.setPadding(9);
        celula.setHorizontalAlignment(alinhamento);
        return celula;
    }

    private Paragraph criarRodape() {
        Paragraph rodape = new Paragraph("Gerado em " + LocalDateTime.now().format(FORMATO_GERACAO), FONTE_SUAVE);
        rodape.setSpacingBefore(16);
        return rodape;
    }

    private String formatarMoeda(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("pt-BR")));
        return "R$ " + formato.format(valor);
    }
}
