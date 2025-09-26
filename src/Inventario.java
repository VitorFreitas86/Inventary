import java.awt.*;
import java.awt.Dialog.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class Inventario extends JFrame {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel tableModel;
	private JLabel lblTotalAtivos, lblEmUso, lblEmprestados, lblReserva, lblMarcaPopular;
	private JComboBox<String> comboEstado, comboMarca, comboDepartamento;
	private JTextField txtCodigoFiltro;
	private List<String[]> linhas;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Inventario frame = new Inventario();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public Inventario() {
		configurarJanela();
		configurarPainelInfo();
		configurarPainelFiltros();
		configurarTabela();
		carregarDadosCSV(Constants.ATIVOS_CSV);
		atualizarDadosInformativos();		
		MenuSistema.adicionarMenu(this);
	}

	//Configurar janela
	private void configurarJanela() {
		setModalExclusionType(ModalExclusionType.APPLICATION_EXCLUDE);
		setAlwaysOnTop(true);
		setTitle("Inventário Grupo 14");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1024, 760);
		getContentPane().setLayout(null);
		setLocationRelativeTo(null);
	}

	//Configurar painel de informação o topo
	private void configurarPainelInfo() {
		JPanel panelInfo = new JPanel();
		panelInfo.setBounds(38, 20, 931, 80);
		panelInfo.setLayout(null);
		getContentPane().add(panelInfo);

		lblTotalAtivos = criarCardLabel();
		lblTotalAtivos.setBounds(10, 10, 180, 60);
		panelInfo.add(lblTotalAtivos);

		lblEmUso = criarCardLabel();
		lblEmUso.setBounds(200, 10, 180, 60);
		panelInfo.add(lblEmUso);

		lblEmprestados = criarCardLabel();
		lblEmprestados.setBounds(390, 10, 180, 60);
		panelInfo.add(lblEmprestados);

		lblReserva = criarCardLabel();
		lblReserva.setBounds(580, 10, 180, 60);
		panelInfo.add(lblReserva);

		lblMarcaPopular = criarCardLabel();
		lblMarcaPopular.setBounds(770, 10, 150, 60);
		panelInfo.add(lblMarcaPopular);
	}
    
	//Configurar painel de filtros
	private void configurarPainelFiltros() {
		JPanel panelFiltros = new JPanel();
		panelFiltros.setBounds(38, 100, 931, 50);
		panelFiltros.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 10));
		getContentPane().add(panelFiltros);

		JLabel lblEstadoFiltro = new JLabel("Estado:");
		comboEstado = new JComboBox<>(new String[] { "Todos", "Em Uso", "Emprestado", "Reserva" });
		comboEstado.addActionListener(_ -> filtrarTabela(comboEstado.getSelectedItem().toString()));

		JLabel lblMarcaFiltro = new JLabel("Marca:");
		List<String> marcas = carregarMarcaCSV("Marca.csv");
		comboMarca = new JComboBox<>(marcas.toArray(new String[0]));
		comboMarca.addActionListener(_ -> filtrarTabela(comboMarca.getSelectedItem().toString()));

		JLabel lblCodigoFiltro = new JLabel("Código:");
		txtCodigoFiltro = new JTextField();
		txtCodigoFiltro.setPreferredSize(new Dimension(200, 30));
		txtCodigoFiltro.addKeyListener(new KeyAdapter() {
			public void keyReleased(KeyEvent e) {
				filtrarTabela(txtCodigoFiltro.getText());
			}
		});

		JLabel lblDepartamentoFiltro = new JLabel("Departamento:");
		List<String> departamentos = carregarDepartamentosCSV("Departamento.csv");
		comboDepartamento = new JComboBox<>(departamentos.toArray(new String[0]));
		comboDepartamento.addActionListener(_ -> filtrarTabela(comboDepartamento.getSelectedItem().toString()));

		panelFiltros.add(lblEstadoFiltro);
		panelFiltros.add(comboEstado);
		panelFiltros.add(lblMarcaFiltro);
		panelFiltros.add(comboMarca);
		panelFiltros.add(lblDepartamentoFiltro);
		panelFiltros.add(comboDepartamento);
		panelFiltros.add(lblCodigoFiltro);
		panelFiltros.add(txtCodigoFiltro);

	}

	//Carregar Marcas
	private List<String> carregarMarcaCSV(String caminhoFicheiro) {
		List<String> marcas = new ArrayList<>();

		try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
			String linha;
			// Ler o arquivo linha por linha
			while ((linha = br.readLine()) != null) {
				String[] dados = linha.split(";");

				marcas.add(dados[1]);
			}
			marcas.remove(0);
			// Adicionar Todos como a primeira opção
			marcas.add(0, "Todos");

		} catch (Exception e) {
			e.printStackTrace();
		}
		return marcas;
	}

	//Carregar Departamentos
	private List<String> carregarDepartamentosCSV(String caminhoFicheiro) {
		List<String> departamentos = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
			String linha;
			// Ler o arquivo linha por linha
			while ((linha = br.readLine()) != null) {
				String[] dados = linha.split(";");
				departamentos.add(dados[1]);
			}
			departamentos.remove(0);
			// Adicionar Todos como a primeira opção
			departamentos.add(0, "Todos");

		} catch (Exception e) {
			e.printStackTrace();
		}

		return departamentos;
	}

	//Configurar tabela
	private void configurarTabela() {
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(38, 175, 931, 460);
		getContentPane().add(scrollPane);

		tableModel = new DefaultTableModel();
		table = new JTable(tableModel);
		table.setDefaultEditor(Object.class, null);
		scrollPane.setViewportView(table);
	}

	//Criação dos cardLabel no topo
	private JLabel criarCardLabel() {
		JLabel label = new JLabel();
		label.setFont(new Font("Arial", Font.BOLD, 14));
		label.setOpaque(true);
		label.setBackground(new Color(255, 255, 255));
		label.setForeground(Color.BLACK);
		label.setHorizontalAlignment(JLabel.CENTER);
		label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

		return label;
	}

	//Atualizacao dos dados no topo do frame
	private void atualizarDadosInformativos() {
		int totalAtivos = tableModel.getRowCount();
		int emUso = 0, emprestados = 0, reserva = 0;

		Map<String, Integer> contagemMarcas = new HashMap<>();

		for (int i = 0; i < totalAtivos; i++) {
			String estado = (String) tableModel.getValueAt(i, 5); // Coluna "Estado"
			String marca = (String) tableModel.getValueAt(i, 7); // Coluna "Marca"

			switch (estado) {
			case "Em Uso":
				emUso++;
				break;
			case "Emprestado":
				emprestados++;
				break;
			case "Reserva":
				reserva++;
				break;
			}

			contagemMarcas.put(marca, contagemMarcas.getOrDefault(marca, 0) + 1);
		}

		String marcaMaisUsada = contagemMarcas.entrySet().stream().max(Map.Entry.comparingByValue())
				.map(Map.Entry::getKey).orElse("Desconhecida");

		lblTotalAtivos.setText("Total de Ativos: " + totalAtivos);
		lblEmUso.setText("Em Uso: " + emUso);
		lblEmprestados.setText("Emprestados: " + emprestados);
		lblReserva.setText("Reserva: " + reserva);
		lblMarcaPopular.setText("<html>Marca Popular: <br>" + marcaMaisUsada + "</html>");
	}

	//Carregar dados do CSV para a tabela
	private List<String[]> carregarDadosCSV(String caminhoFicheiro) {
		linhas = new ArrayList<>();

		try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
			String linha;
			// Lê o cabeçalho e utiliza as primeiras 8 colunas
			String[] cabecalho = br.readLine().split(";");
			// Garantir que o cabeçalho tenha pelo menos 8 colunas
			String[] novoCabecalho = new String[Math.min(cabecalho.length, 8) + 1];
			System.arraycopy(cabecalho, 0, novoCabecalho, 0, Math.min(cabecalho.length, 8));
			novoCabecalho[8] = "Ação"; // Nova coluna para os botões
			tableModel.setColumnIdentifiers(novoCabecalho);
			// Ler as linhas restantes do CSV
			while ((linha = br.readLine()) != null) {
				String[] dados = linha.split(";");
				// Apenas utiliza as primeiras 8 colunas
				String[] dadosComBotao = new String[Math.min(dados.length, 8) + 1];
				System.arraycopy(dados, 0, dadosComBotao, 0, Math.min(dados.length, 8));
				dadosComBotao[8] = "Ver"; // Adiciona o botão "Ver" na última coluna
				// Adicionar a linha à lista de dados
				linhas.add(dadosComBotao);
			}
			// Ordenar por ID
			linhas.sort((a, b) -> Integer.compare(Integer.parseInt(b[0]), Integer.parseInt(a[0])));
			// Atualizar a tabela com os dados carregados
			for (String[] linhaDados : linhas) {
				tableModel.addRow(linhaDados);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		adicionarBotaoVerDetalhes();
		return linhas;
	}

	//Filtrar a tabela
	private void filtrarTabela(String filtro) {
		String filtroEstado = comboEstado.getSelectedItem().toString(); 
		String filtroMarca = comboMarca.getSelectedItem().toString(); 
		String filtroDepartamento = comboDepartamento.getSelectedItem().toString();
		String filtroCodigo = txtCodigoFiltro.getText().trim(); 
		tableModel.setRowCount(0);
		carregarDadosCSV(Constants.ATIVOS_CSV);

		// Verificar se os filtros estão em Todos e Código está vazio
		if (filtroEstado.equals("Todos") && filtroDepartamento.equals("Todos") && filtroMarca.equals("Todos")
				&& filtroCodigo.isEmpty()) {
			atualizarDadosInformativos();
			return; // Retorna sem aplicar o filtro
		}

		// Caso contrário, aplica o filtro
		List<String[]> dadosFiltrados = new ArrayList<>();

		for (int i = 0; i < tableModel.getRowCount(); i++) {
			boolean incluiLinha = true;
			// Obtenção das colunas para filtro
			String estado = (String) tableModel.getValueAt(i, 5); 
			String marca = (String) tableModel.getValueAt(i, 7); 
			String codigo = (String) tableModel.getValueAt(i, 0); 
			String departamento = (String) tableModel.getValueAt(i, 4); 

			if (!filtroEstado.equals("Todos") && !estado.equals(filtroEstado)) {
				incluiLinha = false;
			}

			if (!filtroMarca.equals("Todos") && !marca.equals(filtroMarca)) {
				incluiLinha = false;
			}

			if (!filtroCodigo.isEmpty() && !codigo.contains(filtroCodigo)) {
				incluiLinha = false;
			}

			if (!filtroDepartamento.equals("Todos") && !departamento.equals(filtroDepartamento)) {
				incluiLinha = false;
			}

			// Se a linha passar nos filtros, inclui na lista de resultados
			if (incluiLinha) {
				String[] linha = new String[tableModel.getColumnCount()];
				for (int j = 0; j < tableModel.getColumnCount(); j++) {
					linha[j] = (String) tableModel.getValueAt(i, j);
				}
				dadosFiltrados.add(linha);
			}
		}

		// Limpa a tabela antes de adicionar as linhas filtradas
		tableModel.setRowCount(0);
		// Adiciona as linhas filtradas
		for (String[] linha : dadosFiltrados) {
			tableModel.addRow(linha);
		}
		// Atualiza os dados informativos após o filtro
		atualizarDadosInformativos();
	}

	//Adicionar botao de ver detalhes na tabela
	private void adicionarBotaoVerDetalhes() {
		// Definir um botão dentro da célula
		table.getColumn("Ação").setCellRenderer(new ButtonRenderer());
		table.getColumn("Ação").setCellEditor(new ButtonEditor(new JCheckBox()));
	}

	//Mostrar detalhes em popup
	private void mostrarDetalhesAtivo(int linha) {
		StringBuilder detalhes = new StringBuilder();
		// ID do ativo da linha selecionada na tabela
		String idAtivoSelecionado = tableModel.getValueAt(linha, 0).toString();
		// Lê o arquivo CSV e extrai os dados da linha correspondente ao ID
		try (BufferedReader br = new BufferedReader(new FileReader(Constants.ATIVOS_CSV))) {
			String linhaCSV;
			String[] cabecalhoCSV = br.readLine().split(";");
			// Percorre todas as linhas do CSV
			while ((linhaCSV = br.readLine()) != null) {
				String[] dadosAtivo = linhaCSV.split(";");
				// Compara o ID do CSV com o ID selecionado na tabela
				if (dadosAtivo[0].equals(idAtivoSelecionado)) {
					for (int i = 0; i < dadosAtivo.length; i++) {
						detalhes.append(cabecalhoCSV[i]).append(": ").append(dadosAtivo[i]).append("\n");
					}
					break;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		// Exibe as informações em uma caixa de diálogo
		JOptionPane.showMessageDialog(this, detalhes.toString(), "Detalhes do Ativo", JOptionPane.INFORMATION_MESSAGE);
	}

	// Classe para renderizar botões dentro da Table
	class ButtonRenderer extends JButton implements TableCellRenderer {
		private static final long serialVersionUID = 1L;

		public ButtonRenderer() {
			setText("Ver");
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {
			return this;
		}
	}

	// Classe para capturar eventos de clique no botão
	class ButtonEditor extends DefaultCellEditor {
		private static final long serialVersionUID = 1L;
		private JButton button;
		private int linhaSelecionada;
		private boolean isClicked;

		public ButtonEditor(JCheckBox checkBox) {
			super(checkBox);
			button = new JButton("Ver");
			button.addActionListener((_) -> fireEditingStopped());
		}

		@Override
		public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
				int column) {
			linhaSelecionada = row;
			isClicked = true;
			return button;
		}

		@Override
		public Object getCellEditorValue() {
			if (isClicked) {
				mostrarDetalhesAtivo(linhaSelecionada);
			}
			isClicked = false;
			return "Ver";
		}
	}
}