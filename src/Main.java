import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class Main {
    private static final String apiKey = "860c855df2d7e641bde0365c";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String moeda1;
        String moeda2;
        double valor;

        List<String> moedasValidas = getMoedas();

        System.out.println("CONVERSOR DE MOEDAS\n");
        System.out.println("Para digitar uma moeda, digite o seu código de acordo com o padrão ISO 4217\n");

        while (true) {
            System.out.print("Digite a moeda de origem: ");
            moeda1 = scanner.nextLine().trim().toUpperCase();

            if (moedasValidas.contains(moeda1)) {
                break;
            }

            System.out.println("Moeda inválida");
        }

        while (true) {
            System.out.print("Digite a moeda de destino: ");
            moeda2 = scanner.nextLine().trim().toUpperCase();

            if (moedasValidas.contains(moeda2)) {
                break;
            }

            System.out.println("Moeda inválida");
        }

        while (true) {
            try {
                System.out.print("Digite o valor que quer converter: ");
                valor = scanner.nextDouble();
                break;
            } catch (Exception e) {
                System.out.println("Valor inválido");

            }
        }

        URI uri = URI.create(String.format("https://v6.exchangerate-api.com/v6/%s/pair/%s/%s", apiKey, moeda1, moeda2));
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(uri).build();

        try {
            String json = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
            Gson gson = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
            ResultadoConversaoAPI resultado = gson.fromJson(json, ResultadoConversaoAPI.class);
            Conversao conversao = new Conversao(resultado);
            System.out.printf("%s %.2f vale %s %.2f", conversao.getMoedaBase(), valor, conversao.getMoedaAlvo(), valor * conversao.getTaxaConversao());
        } catch (Exception e) {
            System.out.println("Erro ao buscar os dados de câmbio.");
        }
    }

    private static List<String> getMoedas() {
        URI uri = URI.create(String.format("https://v6.exchangerate-api.com/v6/%s/codes", apiKey));
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(uri).build();
        String json;

        try {
            json = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Gson gson = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
        Moedas moedasObj = gson.fromJson(json, Moedas.class);
        List<String> moedas = new ArrayList<>();

        for (List<String> codigoMoeda : moedasObj.supportedCodes()) {
            moedas.add(codigoMoeda.get(0));
        }

        return moedas;
    }
}