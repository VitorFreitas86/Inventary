import java.awt.*;
import java.awt.Dialog.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class Utilizadores extends JFrame {

    private static final long serialVersionUID = 1L;
 
    private JTable table;
    private DefaultTableModel tableModel;
      
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Utilizadores frame = new Utilizadores();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public Utilizadores() {
        configurarJanela();
        configurarTabela();
        carregarDadosCSV(Constants.UTILIZADORES_CSV);
        MenuSistema.adicionarMenu(this);
    }
    
    //recarergar tabela apos insercao de novo utilizador em NewUSer
    public void recarregarTabela() {
        carregarDadosCSV(Constants.UTILIZADORES_CSV);
    }
    
    //Configura janela e adicionar botoes
    private void configurarJanela() {
    	setTitle("Listagem de Utilizadores");
    	setModalExclusionType(ModalExclusionType.APPLICATION_EXCLUDE);
    	setAlwaysOnTop(true);

    	setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    	setBounds(0, 0, 1024, 768);
    	setLocationRelativeTo(null); 

    	getContentPane().setLayout(null);     
    	
    	JButton btnAddUser = new JButton("Adicionar Utilizador");
        btnAddUser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	new NewUser(Utilizadores.this).setVisible(true);
            }
        });
        btnAddUser.setBounds(30, 11, 152, 23);
        getContentPane().add(btnAddUser); 
        
        JButton btnEditUser = new JButton("Editar");
        btnEditUser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
           	 editarCelulaTabela();
           
            }
        });
        btnEditUser.setBounds(820, 11, 152, 23);
        
        getContentPane().add(btnEditUser); 
        
        JButton btnDeleteUser = new JButton("Apagar");
        btnDeleteUser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	deleteRow();
           
            }
        });
        btnDeleteUser.setBounds(650, 11, 152, 23);
        getContentPane().add(btnDeleteUser); 
    }
    
  //Apagar linha
  	public void deleteRow() {
  		JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(table);
  		parentFrame.toFront();
  		parentFrame.requestFocus();
  		// Obter a linha selecionada
  		int selectedRow = table.getSelectedRow();
  		// Verificar se uma linha foi selecionada
  		if (selectedRow != -1) {
  			// Exibir a caixa de confirmação 
  			int confirm = JOptionPane.showConfirmDialog(parentFrame, "A linha será apagada, pretende continuar?",
  					"Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

  			if (confirm == JOptionPane.YES_OPTION) {
  				// Remover a linha do utilizador da tabela
  				tableModel.removeRow(selectedRow);
  				// Atualizar o arquivo CSV após a exclusão
  				salvarDadosCSV();
  			}
  		} else {
  			JOptionPane.showMessageDialog(parentFrame, "Selecione uma linha para apagar.", "Erro",
  					JOptionPane.ERROR_MESSAGE);
  		}
  	}

  	// Método para gravar as alterações
  	private void salvarDadosCSV() {
  		// Obtém o modelo da tabela
  		int rowCount = table.getRowCount(); // Número de linhas
  		int colCount = table.getColumnCount(); // Número de colunas

  		try (FileWriter writer = new FileWriter(Constants.UTILIZADORES_CSV)) {
  			writer.write("ID;Departamento\n");
  			for (int row = 0; row < rowCount; row++) {
  				StringBuilder linha = new StringBuilder();
  				for (int col = 0; col < colCount; col++) {
  					linha.append(table.getValueAt(row, col));
  					if (col < colCount - 1) {
  						linha.append(";"); // Se não for a última coluna, adiciona o separador
  					}
  				}
  				linha.append("\n"); 
  				writer.write(linha.toString()); 
  			}
  			JOptionPane.showMessageDialog(this, "Dados alterados com sucesso!", "Sucesso",
  					JOptionPane.INFORMATION_MESSAGE);
  		} catch (Exception e) {
  			JOptionPane.showMessageDialog(this, "Erro ao salvar os dados no arquivo CSV.", "Erro",
  					JOptionPane.ERROR_MESSAGE);
  		}
  	}
   
    //editar valor da celusa
    private void editarCelulaTabela() {
    int row = table.getSelectedRow();  
    int col = table.getSelectedColumn();  // Obter a coluna selecionada
    
    if (row == -1 || col == -1) {
        JOptionPane.showMessageDialog(this, "Por favor, selecione uma célula para editar.");
        return;  // Garantir que uma célula tenha sido selecionada
    }        
   
    // Não permite editar a primeira coluna
    if (col == 0) {
        JOptionPane.showMessageDialog(this, "Não é permitido editar a primeira coluna.");
        return; 
    }
    
    String oldValue = (String) table.getValueAt(row, col);
    
    // Pedir ao utilizador o valor a ser editado
    String newValue = JOptionPane.showInputDialog(this, "Editar valor:", oldValue);
    
    if (newValue != null && !newValue.trim().isEmpty()) {
        tableModel.setValueAt(newValue, row, col);  // Atualizar o valor na tabela
        table.repaint();  // Forçar a tabela a se atualizar visualmente
        guardarDadosCSV();  // Salvar os dados atualizados no CSV
    }
}

    // GRAVAR A TABELA NO CSV
    private void guardarDadosCSV() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.UTILIZADORES_CSV))) {
            //escreve os cabeçalhos
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                writer.write(tableModel.getColumnName(i));
                if (i < tableModel.getColumnCount() - 1) {
                    writer.write(";");
                }
            }
            writer.newLine();

            // Escreve as linhas na tabela
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    writer.write((String) tableModel.getValueAt(i, j));
                    if (j < tableModel.getColumnCount() - 1) {
                        writer.write(";");
                    }
                }
                writer.newLine();
            }
            JOptionPane.showMessageDialog(this, "Dados atualizados com sucesso!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Configurar tabela
    private void configurarTabela() {
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(38, 50, 931, 650); 
        getContentPane().add(scrollPane);

        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        table.setDefaultEditor(Object.class, null); 
        scrollPane.setViewportView(table);
        
        
    }
    
    //Carregar dados do CSV de utilizadores
    private List<String[]> carregarDadosCSV(String caminhoFicheiro) {
        List<String[]> linhas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
            String linha;

            // Lê o cabeçalho completo (todas as colunas)
            String[] cabecalho = br.readLine().split(";");

            // Define as colunas na tabela
            tableModel.setColumnIdentifiers(cabecalho);

            // Ler as linhas restantes do CSV
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(";");

                // Adiciona os dados na lista sem os botões
                linhas.add(dados);
            }

            // Atualizar a tabela com os dados carregados
            tableModel.setRowCount(0);  // Limpa as linhas antigas antes de adicionar as novas
            for (String[] linhaDados : linhas) {
                tableModel.addRow(linhaDados);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return linhas;
    }

    
}