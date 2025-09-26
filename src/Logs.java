import javax.swing.*;
import java.awt.*;
import java.io.*;

public class Logs extends JFrame {

	private static final long serialVersionUID = 1L;

	//Definir layout e textarea e carrega a informação
    public Logs() {
        setTitle("Visualizar Logs");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Criar o JTextArea para exibir os logs
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false); // Desabilitar edição do texto
        textArea.setLineWrap(true); // Quebra automática de linha
        textArea.setWrapStyleWord(true); 

        // Adicionar padding no JTextArea 
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        // Chamar o método para carregar os logs do arquivo
        carregarLogs(textArea);

        // Centralizar a janela
        setLocationRelativeTo(null);
    }

    //Carregar Logs do txt
    private void carregarLogs(JTextArea textArea) {
        try (BufferedReader reader = new BufferedReader(new FileReader("logs.txt"))) {
            String linha;
            StringBuilder sb = new StringBuilder();
            while ((linha = reader.readLine()) != null) {
                sb.append(linha).append("\n"); // Adicionar linha ao StringBuilder
            }
            // Definir o conteúdo do JTextArea com as linhas lidas do arquivo
            textArea.setText(sb.toString());
        } catch (IOException e) {
            textArea.setText("Erro ao ler o arquivo de logs: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Abrir a janela de logs
        SwingUtilities.invokeLater(() -> new Logs().setVisible(true));
    }
}
