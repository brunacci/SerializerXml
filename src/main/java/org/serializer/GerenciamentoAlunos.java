package org.serializer;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GerenciamentoAlunos {

    private static final String ARQUIVO = "alunos.xml";

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        criarArquivoSeNaoExistir();

        int opcao;
        do {
            exibirMenu();
            opcao = entrada.nextInt();
            entrada.nextLine();

            switch (opcao) {
                case 1:
                    cadastrarAluno(entrada);
                    break;
                case 2:
                    exibirLista();
                    break;
                case 3:
                    exibirMedia();
                    break;
                case 4:
                    exibirMaiorNota();
                    break;
                case 5:
                    exibirAprovados();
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
        System.out.println("=== Gerenciamento de Alunos ===");
        System.out.println("1 - Cadastrar aluno");
        System.out.println("2 - Exibir lista de alunos");
        System.out.println("3 - Calcular media da turma");
        System.out.println("4 - Exibir aluno com maior nota");
        System.out.println("5 - Quantidade de alunos com nota >= 7");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opcao: ");
    }

    private static void criarArquivoSeNaoExistir() {
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) {
            try {
                DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
                DocumentBuilder construtor = fabrica.newDocumentBuilder();
                Document documento = construtor.newDocument();

                Element raiz = documento.createElement("alunos");
                documento.appendChild(raiz);

                salvarDocumento(documento);
                System.out.println("Arquivo criado com sucesso.");
            } catch (Exception e) {
                System.out.println("Erro ao criar o arquivo.");
            }
        }
    }

    private static Document carregarDocumento() throws Exception {
        DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
        DocumentBuilder construtor = fabrica.newDocumentBuilder();
        Document documento = construtor.parse(new File(ARQUIVO));
        documento.getDocumentElement().normalize();
        return documento;
    }

    private static void salvarDocumento(Document documento) throws Exception {
        TransformerFactory fabricaTransformacao = TransformerFactory.newInstance();
        Transformer transformador = fabricaTransformacao.newTransformer();
        DOMSource origem = new DOMSource(documento);
        StreamResult destino = new StreamResult(new File(ARQUIVO));
        transformador.transform(origem, destino);
    }

    private static void cadastrarAluno(Scanner entrada) {
        System.out.print("Nome do aluno: ");
        String nome = entrada.nextLine();
        System.out.print("Nota do aluno: ");
        double nota = entrada.nextDouble();
        entrada.nextLine();

        try {
            Document documento = carregarDocumento();
            Element raiz = documento.getDocumentElement();

            Element elementoAluno = documento.createElement("aluno");

            Element elementoNome = documento.createElement("nome");
            elementoNome.setTextContent(nome);
            elementoAluno.appendChild(elementoNome);

            Element elementoNota = documento.createElement("nota");
            elementoNota.setTextContent(String.valueOf(nota));
            elementoAluno.appendChild(elementoNota);

            raiz.appendChild(elementoAluno);

            salvarDocumento(documento);
            System.out.println("Aluno cadastrado com sucesso.");
        } catch (Exception e) {
            System.out.println("Erro ao salvar o aluno.");
        }
    }

    private static List<Aluno> lerAlunos() throws Exception {
        List<Aluno> lista = new ArrayList<>();
        Document documento = carregarDocumento();
        NodeList listaAlunos = documento.getElementsByTagName("aluno");

        for (int i = 0; i < listaAlunos.getLength(); i++) {
            Element elementoAluno = (Element) listaAlunos.item(i);
            String nome = elementoAluno.getElementsByTagName("nome").item(0).getTextContent();
            double nota = Double.parseDouble(elementoAluno.getElementsByTagName("nota").item(0).getTextContent());
            lista.add(new Aluno(nome, nota));
        }

        return lista;
    }

    private static void exibirLista() {
        try {
            List<Aluno> alunos = lerAlunos();
            if (alunos.isEmpty()) {
                System.out.println("Nenhum aluno cadastrado.");
                return;
            }
            System.out.println("\n--- Lista de Alunos ---");
            for (Aluno aluno : alunos) {
                System.out.println("Nome: " + aluno.getNome() + " | Nota: " + aluno.getNota());
            }
        } catch (Exception e) {
            System.out.println("Erro ao ler o arquivo.");
        }
    }

    private static void exibirMedia() {
        try {
            List<Aluno> alunos = lerAlunos();
            if (alunos.isEmpty()) {
                System.out.println("Nenhum aluno cadastrado para calcular a media.");
                return;
            }
            double soma = 0;
            for (Aluno aluno : alunos) {
                soma += aluno.getNota();
            }
            double media = soma / alunos.size();
            System.out.println("Media da turma: " + media);
        } catch (Exception e) {
            System.out.println("Erro ao ler o arquivo.");
        }
    }

    private static void exibirMaiorNota() {
        try {
            List<Aluno> alunos = lerAlunos();
            if (alunos.isEmpty()) {
                System.out.println("Nenhum aluno cadastrado.");
                return;
            }
            Aluno destaque = alunos.get(0);
            for (Aluno aluno : alunos) {
                if (aluno.getNota() > destaque.getNota()) {
                    destaque = aluno;
                }
            }
            System.out.println("Aluno com maior nota: " + destaque.getNome() + " (" + destaque.getNota() + ")");
        } catch (Exception e) {
            System.out.println("Erro ao ler o arquivo.");
        }
    }

    private static void exibirAprovados() {
        try {
            List<Aluno> alunos = lerAlunos();
            int quantidade = 0;
            for (Aluno aluno : alunos) {
                if (aluno.getNota() >= 7) {
                    quantidade++;
                }
            }
            System.out.println("Alunos com nota maior ou igual a 7: " + quantidade);
        } catch (Exception e) {
            System.out.println("Erro ao ler o arquivo.");
        }
    }
}
