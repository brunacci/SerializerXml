package org.serializer;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CatalogoLivros {

    private static final String ARQUIVO = "livros.xml";

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);

        int opcao;
        do {
            exibirMenu();
            opcao = entrada.nextInt();
            entrada.nextLine();

            switch (opcao) {
                case 1:
                    listarLivrosPorAutor(entrada);
                    break;
                case 2:
                    calcularTotalCatalogo();
                    break;
                case 3:
                    exibirLivroMaisCaro();
                    break;
                case 0:
                    System.out.println("Encerrando o programa.");
                    break;
                default:
                    System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);

        entrada.close();
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("=== Catalogo de Livros ===");
        System.out.println("1 - Listar livros por autor");
        System.out.println("2 - Calcular total do catalogo");
        System.out.println("3 - Exibir livro mais caro");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opcao: ");
    }

    private static NodeList carregarListaLivros() throws Exception {
        DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
        DocumentBuilder construtor = fabrica.newDocumentBuilder();
        Document documento = construtor.parse(new File(ARQUIVO));
        documento.getDocumentElement().normalize();
        return documento.getElementsByTagName("livro");
    }

    private static void listarLivrosPorAutor(Scanner entrada) {
        try {
            NodeList listaLivros = carregarListaLivros();
            List<String> autores = obterAutores(listaLivros);

            if (autores.isEmpty()) {
                System.out.println("Nenhum autor encontrado no catalogo.");
                return;
            }

            System.out.println("\n--- Autores disponiveis ---");
            for (int i = 0; i < autores.size(); i++) {
                System.out.println(i + " - " + autores.get(i));
            }

            System.out.print("Digite o indice do autor desejado: ");
            int indice = entrada.nextInt();
            entrada.nextLine();

            if (indice < 0 || indice >= autores.size()) {
                System.out.println("Indice invalido.");
                return;
            }

            String autorSelecionado = autores.get(indice);
            System.out.println("\nLivros do autor " + autorSelecionado + ":");

            boolean encontrou = false;
            for (int i = 0; i < listaLivros.getLength(); i++) {
                Element livro = (Element) listaLivros.item(i);
                String autor = livro.getElementsByTagName("autor").item(0).getTextContent();
                if (autor.equals(autorSelecionado)) {
                    String titulo = livro.getElementsByTagName("titulo").item(0).getTextContent();
                    double preco = obterPreco(livro);
                    System.out.println("- " + titulo + " | R$ " + preco);
                    encontrou = true;
                }
            }

            if (!encontrou) {
                System.out.println("Nenhum livro encontrado para este autor.");
            }
        } catch (Exception e) {
            System.out.println("Erro ao processar o arquivo XML.");
        }
    }

    private static void calcularTotalCatalogo() {
        try {
            NodeList listaLivros = carregarListaLivros();
            double soma = 0;

            for (int i = 0; i < listaLivros.getLength(); i++) {
                Element livro = (Element) listaLivros.item(i);
                soma += obterPreco(livro);
            }

            System.out.printf("Soma total dos precos: R$ %.2f%n", soma);
        } catch (Exception e) {
            System.out.println("Erro ao processar o arquivo XML.");
        }
    }

    private static void exibirLivroMaisCaro() {
        try {
            NodeList listaLivros = carregarListaLivros();

            if (listaLivros.getLength() == 0) {
                System.out.println("Nenhum livro cadastrado.");
                return;
            }

            Element livroMaisCaro = (Element) listaLivros.item(0);
            double maiorPreco = obterPreco(livroMaisCaro);

            for (int i = 1; i < listaLivros.getLength(); i++) {
                Element livro = (Element) listaLivros.item(i);
                double preco = obterPreco(livro);
                if (preco > maiorPreco) {
                    maiorPreco = preco;
                    livroMaisCaro = livro;
                }
            }

            String titulo = livroMaisCaro.getElementsByTagName("titulo").item(0).getTextContent();
            System.out.println("Titulo: " + titulo);
            System.out.println("Valor: R$ " + maiorPreco);
        } catch (Exception e) {
            System.out.println("Erro ao processar o arquivo XML.");
        }
    }

    private static List<String> obterAutores(NodeList listaLivros) {
        List<String> autores = new ArrayList<>();

        for (int i = 0; i < listaLivros.getLength(); i++) {
            Element livro = (Element) listaLivros.item(i);
            String autor = livro.getElementsByTagName("autor").item(0).getTextContent();
            if (!autores.contains(autor)) {
                autores.add(autor);
            }
        }

        return autores;
    }

    private static double obterPreco(Element livro) {
        return Double.parseDouble(livro.getElementsByTagName("preco").item(0).getTextContent());
    }
}
