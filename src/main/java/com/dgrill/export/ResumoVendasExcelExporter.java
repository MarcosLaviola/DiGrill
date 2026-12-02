package com.dgrill.export;

import com.dgrill.dto.ResumoVendas;
import com.dgrill.dto.ResumoVendas.Movimentacao;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class ResumoVendasExcelExporter {

    private static final String FORMATO_MOEDA = "\"R$\" #,##0.00";
    private static final int[] LARGURAS_COLUNAS = {14, 38, 16, 18};

    public byte[] exportar(ResumoVendas resumo) {
        try (XSSFWorkbook planilhaExcel = new XSSFWorkbook(); ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            Estilos estilos = new Estilos(planilhaExcel);
            XSSFSheet aba = planilhaExcel.createSheet("Resumo de vendas");
            aba.setDisplayGridlines(false);
            for (int coluna = 0; coluna < LARGURAS_COLUNAS.length; coluna++) {
                aba.setColumnWidth(coluna, LARGURAS_COLUNAS[coluna] * 256);
            }

            int linha = 0;
            escreverTexto(aba.createRow(linha++), 0, "D'Grill - Resumo de vendas", estilos.titulo);
            escreverTexto(aba.createRow(linha++), 0, "Data de referência: " + resumo.data(), estilos.suave);
            linha++;
            linha = escreverMetricas(aba, linha, resumo, estilos);
            linha++;
            linha = escreverTabela(aba, linha, resumo, estilos);

            planilhaExcel.write(saida);
            return saida.toByteArray();
        } catch (IOException erro) {
            throw new IllegalStateException("Não foi possível gerar o Excel do resumo de vendas.", erro);
        }
    }

    private int escreverMetricas(XSSFSheet aba, int linha, ResumoVendas resumo, Estilos estilos) {
        escreverTexto(aba.createRow(linha), 0, "Total de pedidos", estilos.rotulo);
        escreverNumero(aba.getRow(linha), 1, resumo.totalPedidos(), estilos.inteiro);
        escreverTexto(aba.createRow(++linha), 0, "Itens vendidos", estilos.rotulo);
        escreverNumero(aba.getRow(linha), 1, resumo.itensVendidos(), estilos.inteiro);
        escreverTexto(aba.createRow(++linha), 0, "Faturamento", estilos.rotulo);
        escreverNumero(aba.getRow(linha), 1, resumo.faturamento().doubleValue(), estilos.moeda);
        return linha + 1;
    }

    private int escreverTabela(XSSFSheet aba, int linha, ResumoVendas resumo, Estilos estilos) {
        Row cabecalho = aba.createRow(linha++);
        escreverTexto(cabecalho, 0, "Horário", estilos.cabecalho);
        escreverTexto(cabecalho, 1, "Produto", estilos.cabecalho);
        escreverTexto(cabecalho, 2, "Quantidade", estilos.cabecalhoDireita);
        escreverTexto(cabecalho, 3, "Valor", estilos.cabecalhoDireita);

        for (Movimentacao movimentacao : resumo.movimentacoes()) {
            Row dados = aba.createRow(linha++);
            escreverTexto(dados, 0, movimentacao.horario(), estilos.texto);
            escreverTexto(dados, 1, movimentacao.produto(), estilos.texto);
            escreverNumero(dados, 2, movimentacao.quantidade(), estilos.inteiro);
            escreverNumero(dados, 3, movimentacao.valor().doubleValue(), estilos.moeda);
        }

        Row total = aba.createRow(linha++);
        escreverTexto(total, 0, "Total", estilos.total);
        escreverTexto(total, 1, "", estilos.total);
        escreverNumero(total, 2, resumo.itensVendidos(), estilos.totalInteiro);
        escreverNumero(total, 3, resumo.faturamento().doubleValue(), estilos.totalMoeda);
        return linha;
    }

    private void escreverTexto(Row linha, int coluna, String texto, XSSFCellStyle estilo) {
        Cell celula = linha.createCell(coluna);
        celula.setCellValue(texto);
        celula.setCellStyle(estilo);
    }

    private void escreverNumero(Row linha, int coluna, double valor, XSSFCellStyle estilo) {
        Cell celula = linha.createCell(coluna);
        celula.setCellValue(valor);
        celula.setCellStyle(estilo);
    }

    private static final class Estilos {

        private static final XSSFColor GRAFITE = cor(0x1D, 0x22, 0x2B);
        private static final XSSFColor CINZA = cor(0x6B, 0x72, 0x80);
        private static final XSSFColor LINHA = cor(0xE5, 0xE7, 0xEB);
        private static final XSSFColor LARANJA = cor(0xFF, 0x66, 0x00);
        private static final XSSFColor BRANCO = cor(0xFF, 0xFF, 0xFF);

        final XSSFCellStyle titulo;
        final XSSFCellStyle suave;
        final XSSFCellStyle rotulo;
        final XSSFCellStyle cabecalho;
        final XSSFCellStyle cabecalhoDireita;
        final XSSFCellStyle texto;
        final XSSFCellStyle inteiro;
        final XSSFCellStyle moeda;
        final XSSFCellStyle total;
        final XSSFCellStyle totalInteiro;
        final XSSFCellStyle totalMoeda;

        Estilos(XSSFWorkbook planilhaExcel) {
            XSSFFont fonteTitulo = fonte(planilhaExcel, true, 16, LARANJA);
            XSSFFont fonteSuave = fonte(planilhaExcel, false, 10, CINZA);
            XSSFFont fonteRotulo = fonte(planilhaExcel, true, 10, GRAFITE);
            XSSFFont fonteCabecalho = fonte(planilhaExcel, true, 10, BRANCO);
            XSSFFont fonteTexto = fonte(planilhaExcel, false, 10, GRAFITE);
            XSSFFont fonteTotal = fonte(planilhaExcel, true, 10, GRAFITE);
            short formatoMoeda = planilhaExcel.createDataFormat().getFormat(FORMATO_MOEDA);

            titulo = estilo(planilhaExcel, fonteTitulo, null, false, HorizontalAlignment.LEFT, (short) 0);
            suave = estilo(planilhaExcel, fonteSuave, null, false, HorizontalAlignment.LEFT, (short) 0);
            rotulo = estilo(planilhaExcel, fonteRotulo, null, false, HorizontalAlignment.LEFT, (short) 0);
            cabecalho = estilo(planilhaExcel, fonteCabecalho, GRAFITE, false, HorizontalAlignment.LEFT, (short) 0);
            cabecalhoDireita = estilo(planilhaExcel, fonteCabecalho, GRAFITE, false, HorizontalAlignment.RIGHT, (short) 0);
            texto = estilo(planilhaExcel, fonteTexto, null, true, HorizontalAlignment.LEFT, (short) 0);
            inteiro = estilo(planilhaExcel, fonteTexto, null, true, HorizontalAlignment.RIGHT, (short) 0);
            moeda = estilo(planilhaExcel, fonteTexto, null, true, HorizontalAlignment.RIGHT, formatoMoeda);
            total = estilo(planilhaExcel, fonteTotal, null, true, HorizontalAlignment.LEFT, (short) 0);
            totalInteiro = estilo(planilhaExcel, fonteTotal, null, true, HorizontalAlignment.RIGHT, (short) 0);
            totalMoeda = estilo(planilhaExcel, fonteTotal, null, true, HorizontalAlignment.RIGHT, formatoMoeda);
        }

        private static XSSFColor cor(int vermelho, int verde, int azul) {
            return new XSSFColor(new byte[] {(byte) vermelho, (byte) verde, (byte) azul}, null);
        }

        private static XSSFFont fonte(XSSFWorkbook planilhaExcel, boolean negrito, int tamanho, XSSFColor cor) {
            XSSFFont fonte = planilhaExcel.createFont();
            fonte.setBold(negrito);
            fonte.setFontHeightInPoints((short) tamanho);
            fonte.setColor(cor);
            return fonte;
        }

        private static XSSFCellStyle estilo(XSSFWorkbook planilhaExcel, XSSFFont fonte, XSSFColor fundo,
                                            boolean comBorda, HorizontalAlignment alinhamento, short formato) {
            XSSFCellStyle estilo = planilhaExcel.createCellStyle();
            estilo.setFont(fonte);
            estilo.setAlignment(alinhamento);
            if (fundo != null) {
                estilo.setFillForegroundColor(fundo);
                estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
            if (comBorda) {
                estilo.setBorderBottom(BorderStyle.THIN);
                estilo.setBottomBorderColor(LINHA);
            }
            if (formato != 0) {
                estilo.setDataFormat(formato);
            }
            return estilo;
        }
    }
}
