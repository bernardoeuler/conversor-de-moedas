public class Conversao {
    private String moedaBase;
    private String moedaAlvo;
    private double taxaConversao;

    public Conversao(ResultadoConversaoAPI resultadoConversao) throws Exception {
        if (resultadoConversao.result().equals("error")) {
            throw new Exception("O resultado da consulta deve ser válido");
        }

        moedaBase = resultadoConversao.baseCode();
        moedaAlvo = resultadoConversao.targetCode();
        taxaConversao = resultadoConversao.conversionRate();
    }

    public String getMoedaBase() {
        return moedaBase;
    }

    public String getMoedaAlvo() {
        return moedaAlvo;
    }

    public double getTaxaConversao() {
        return taxaConversao;
    }
}