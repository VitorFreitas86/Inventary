import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Login {

    public static void main(String[] args) {
        // Criar o scanner para ler dados do utilizador
        Scanner scanner = new Scanner(System.in);

        // Pedir o nome do utilizador
        System.out.print("Digite o nome de utilizador: ");
        String nomeUtilizador = scanner.nextLine();

        // Obter a data e hora atual
        String dataHoraAtual = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Preparar a mensagem que será guardada no arquivo
        String logMensagem = "Nome de utilizador: " + nomeUtilizador + " | Hora de acesso: " + dataHoraAtual;

        // Gravar a mensagem no arquivo "logs.txt"
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("logs.txt", true))) {
            writer.write(logMensagem);
            writer.newLine();
            System.out.println("Acesso registado com sucesso!");
            new Inventario().setVisible(true);
        } catch (IOException e) {
            System.out.println("Erro ao gravar o log: " + e.getMessage());
        }

        // Fechar o scanner
        scanner.close();
    }
}
