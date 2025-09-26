import java.awt.EventQueue;
import java.awt.Dialog.ModalExclusionType;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Departamentos extends JFrame {
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtDepNome;															
	private JTable table;
	private DefaultTableModel tableModel;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Departamentos frame = new Departamentos();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public Departamentos() {
		configurarJanela();
		configurarTabela();
		carregarDadosCSV(Constants.DEPARTAMENTOS_CSV);
		MenuSistema.adicionarMenu(this);
	}

	//Configuracao janela e botões
	private void configurarJanela() {
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		setTitle("Listagem de Utilizadores");
		setModalExclusionType(ModalExclusionType.APPLICATION_EXCLUDE);
		setAlwaysOnTop(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(0, 0, 1024, 768);
		setLocationRelativeTo(null);
		contentPane.setLayout(null);

		JLabel lblDepartamento = new JLabel("Departamento");
		lblDepartamento.setBounds(10, 10, 91, 14);
		contentPane.add(lblDepartamento);

		txtDepNome = new JTextField();
		txtDepNome.setBounds(111, 10, 169, 20);
		contentPane.add(txtDepNome);
		txtDepNome.setColumns(10);

		// Configurar botões
		JButton btnAddDep = new JButton("Adicionar Departamento");
		btnAddDep.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				addDepCsv();
			}
		});
		btnAddDep.setBounds(300, 10, 200, 20);
		contentPane.add(btnAddDep);

		JButton btnEditUser = new JButton("Editar");
		btnEditUser.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				editarCelulaTabela();
			}
		});
		btnEditUser.setBounds(820, 650, 153, 23);
		contentPane.add(btnEditUser);

		JButton btnDeleteUser = new JButton("Apagar");
		btnDeleteUser.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				deleteRow();
			}
		});
		btnDeleteUser.setBounds(20, 650, 153, 23);
		contentPane.add(btnDeleteUser);

		getContentPane().add(btnDeleteUser);
	}
	
	//Editar celula da tabela
	private void editarCelulaTabela() {
	        int row = table.getSelectedRow();  // Obter a linha selecionada
	        int col = table.getSelectedColumn();  // Obter a coluna selecionada
	        
	        // Verifica se uma célula foi selecionada
	        if (row == -1 || col == -1) {
	            JOptionPane.showMessageDialog(this, "Por favor, selecione uma célula para editar.");
	            return;
	        }
	        
	        // Verifica se a coluna selecionada é a coluna Departamento
	        if (col != 1) { 
	            JOptionPane.showMessageDialog(this, "Você só pode editar a coluna 'Marca'.");
	            return;
	        }
	        
	        // Obter o valor atual da célula selecionada
	        String oldValue = (String) table.getValueAt(row, col);
	        
	        // Solicitar ao utilizador o novo valor
	        String newValue = JOptionPane.showInputDialog(this, "Editar valor:", oldValue);
	        
	        // Se o novo valor não for nulo e não for vazio
	        if (newValue != null && !newValue.trim().isEmpty()) {
	            tableModel.setValueAt(newValue, row, col);  // Atualizar o valor na tabela

	            // Garantir que a tabela seja atualizada visualmente
	            table.repaint();             
	            guardarDadosCSV();  // Guardar os dados atualizados no CSV
	        }
	    }

	//Configurar tabela
	private void configurarTabela() {
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(38, 50, 931, 500);
		getContentPane().add(scrollPane);
		tableModel = new DefaultTableModel();
		table = new JTable(tableModel);
		carregarDadosCSV(Constants.DEPARTAMENTOS_CSV); 
		table.getColumnModel().getColumn(0).setCellEditor(null);
		// Permitir edição da coluna 1
		table.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(new JTextField()));
		scrollPane.setViewportView(table);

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
				// Remover a linha do modelo da tabela
				tableModel.removeRow(selectedRow);
				// Atualizar o arquivo CSV após a exclusão
				 guardarDadosCSV();
			}
		} else {
			JOptionPane.showMessageDialog(parentFrame, "Selecione uma linha para apagar.", "Erro",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// Método para gravar as alterações
	private void  guardarDadosCSV() {
		// Obtém o modelo da tabela
		int rowCount = table.getRowCount(); // Número de linhas
		int colCount = table.getColumnCount(); // Número de colunas

		try (FileWriter writer = new FileWriter(Constants.DEPARTAMENTOS_CSV)) {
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

	// Adicionar novo departamento ao ficheiro CSV
	private void addDepCsv() {
		//calcula o ID do departarmento
		idDep();
		String departamento = txtDepNome.getText();
		int id = ++ Constants.ULTIMO_ID;
		String linha = id + ";" + departamento + "\n";

		// Verifica se o campo Departamento está vazio
		if (departamento.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try (FileWriter ficheiro = new FileWriter(Constants.DEPARTAMENTOS_CSV, true)) {
			File csv = new File(Constants.DEPARTAMENTOS_CSV);
			//Verifica se o ficheiro existe
			if (!csv.exists() || csv.length() == 0) {
				ficheiro.write("ID;Departamento\n");
			}
			ficheiro.write(linha);
			JOptionPane.showMessageDialog(this, "Departamento " + departamento + " guardado com sucesso"); 																																																																															
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao guardar os dados.", "Erro", JOptionPane.ERROR_MESSAGE); 																																																																																				
		}

		// Limpeza de campos
		txtDepNome.setText("");
		carregarDadosCSV(Constants.DEPARTAMENTOS_CSV);
	}

	// Função que efetua o incremento de ID
	private void idDep() {
		File ficheiro = new File(Constants.DEPARTAMENTOS_CSV);
		if (!ficheiro.exists())
			return; // Verifica se o ficheiro existe, caso não exista, começa a contagem do 0

		try (BufferedReader reader = new BufferedReader(new FileReader(ficheiro))) {
			String linha;
			String ultimaLinha = null;

			while ((linha = reader.readLine()) != null) {
				ultimaLinha = linha;
			}

			if (ultimaLinha != null) {
				String[] divide = ultimaLinha.split(";");
				Constants.ULTIMO_ID = Integer.parseInt(divide[0]);
			}

		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao verificar o último ID. O ficheiro pode estar corrompido.",
					"Erro", JOptionPane.ERROR_MESSAGE);
		}

	}

	//Carrega os dados do CSV para a tabela
	private List<String[]> carregarDadosCSV(String caminhoFicheiro) {
		List<String[]> linhas = new ArrayList<>();

		try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
			String linha;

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
			tableModel.setRowCount(0); // Limpa as linhas antigas antes de adicionar as novas
			for (String[] linhaDados : linhas) {
				tableModel.addRow(linhaDados);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return linhas;
	}
}
