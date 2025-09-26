import java.awt.*;
import java.awt.Dialog.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class Ativos extends JFrame {
	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel tableModel;
	private JComboBox<String> comboEstado, comboMarca, comboDepartamento, cbModelo, cbUser, cbEstado, cbMarca, cbDepartamento ;
	private List<String[]> linhas;
	private Map<String, String> marcaModeloMap = new HashMap<>(); // Hashmap que irá associar a marca ao modelo selecionado
	private Map<String, String> nomeDepMap = new HashMap<>(); // Hashmap que irá associar o departamento ao utilizador selecionado
	private Map<String, String> nomeUsernameMap = new HashMap<>(); // Hashmap que irá associar o nome ao utilizador selecionado
	private JTextField txtAtivo, txtserial, txtIp, txtMacAddress, txtRam, txtCpu, txtId, txtCodigoFiltro;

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

	public Ativos() {
		configurarJanela();
		configurarPainelFiltros();
		configurarTabela();
		carregarDadosCSV(Constants.ATIVOS_CSV);
		MenuSistema.adicionarMenu(this);
	}

	//Configurar janel
	private void configurarJanela() {
		setModalExclusionType(ModalExclusionType.APPLICATION_EXCLUDE);
		setAlwaysOnTop(true);
		setTitle("Inventário Grupo 14");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(0, 0, 1920, 1070);
		getContentPane().setLayout(null);
		
		// Criar o botão "Criar Ativo"
		JButton btnAbrirNovoAtivo = new JButton("Criar Ativo");
		btnAbrirNovoAtivo.setBounds(1650, 20, 200, 30);
		btnAbrirNovoAtivo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				novoAtivo();
			}
		});
		getContentPane().add(btnAbrirNovoAtivo);
	}

	//Configurar painel filtros
	private void configurarPainelFiltros() {
		JPanel panelFiltros = new JPanel();
		panelFiltros.setBounds(38, 10, 931, 50);
		panelFiltros.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 10));
		getContentPane().add(panelFiltros);

		JLabel lblEstadoFiltro = new JLabel("Estado:");
		comboEstado = new JComboBox<>(new String[] { "Todos", "Em Uso", "Emprestado", "Reserva" });
		comboEstado.addActionListener(_ -> filtrarTabela(comboEstado.getSelectedItem().toString()));

		JLabel lblMarcaFiltro = new JLabel("Marca:");
		List<String> marcas = carregarMarcaCSV(Constants.MARCA_CSV);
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
		List<String> departamentos = carregarDepartamentosCSV(Constants.DEPARTAMENTOS_CSV);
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

	//Carregar Msrcas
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
			marcas.add(0, "Todos");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return marcas;
	}

	// Função que adiciona os utilizadores à combobox
	private void comboBoxUtilizador() {
		try (BufferedReader reader = new BufferedReader(new FileReader(Constants.UTILIZADORES_CSV))) {// Vai buscar os utilizadores ao ficheiro indicado
			String linha;
			reader.readLine();
			while ((linha = reader.readLine()) != null) {
				String[] divide = linha.split(";");
				if (divide.length > 1) {
					String nome = divide[1]; // A segunda coluna contém o nome
					String utilizador = divide[2]; // A terceira coluna contém o nome de utilizador
					String departamento = divide[3]; // A quarta coluna contém o departamento
					// Adicionar o nome ao JComboBox
					cbUser.addItem(nome);
					nomeDepMap.put(nome, departamento);
					nomeUsernameMap.put(nome, utilizador);
				}
			}
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar informação.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	//Carregar departamentos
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
			departamentos.add(0, "Todos");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return departamentos;
	}

	//Configurar tabela
	private void configurarTabela() {
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(38, 65, 1824, 500);
		getContentPane().add(scrollPane);

		tableModel = new DefaultTableModel();
		table = new JTable(tableModel);
		table.setDefaultEditor(Object.class, null);
		scrollPane.setViewportView(table);
	}

	//Abrir painel para adicionar novo ativo
	private void novoAtivo() {
		new NewAtivos(Ativos.this).setVisible(true);		
	}

	//Carregar dados do CSV na tabela
	private List<String[]> carregarDadosCSV(String caminhoFicheiro) {
		linhas = new ArrayList<>();

		try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
			String linha;
			String[] cabecalho = br.readLine().split(";");
			String[] novoCabecalho = new String[cabecalho.length + 2];
			System.arraycopy(cabecalho, 0, novoCabecalho, 0, cabecalho.length);
			novoCabecalho[cabecalho.length] = "Editar"; // Nova coluna para o botão "Editar"
			novoCabecalho[cabecalho.length + 1] = "Apagar"; // Nova coluna para o botão "Apagar"
			tableModel.setColumnIdentifiers(novoCabecalho);

			// Ler as linhas restantes do CSV
			while ((linha = br.readLine()) != null) {
				String[] dados = linha.split(";");

				// Adicionar os botões "Editar" e "Apagar"
				String[] dadosComBotoes = new String[dados.length + 2];
				System.arraycopy(dados, 0, dadosComBotoes, 0, dados.length);
				dadosComBotoes[dados.length] = "Editar"; 
				dadosComBotoes[dados.length + 1] = "Apagar"; 

				linhas.add(dadosComBotoes);
			}

			// Atualizar a tabela com os dados carregados
			tableModel.setRowCount(0); // Limpa as linhas antigas antes de adicionar as novas
			for (String[] linhaDados : linhas) {
				tableModel.addRow(linhaDados);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		adicionarBotoesEditarApagar();
		return linhas;
	}

	//Adicionar botoes editar e apagar na tabelaq
	private void adicionarBotoesEditarApagar() {
		table.getColumn("Editar").setCellRenderer(new ButtonRenderer("Editar"));
		table.getColumn("Editar").setCellEditor(new ButtonEditor(new JCheckBox(), "Editar"));

		table.getColumn("Apagar").setCellRenderer(new ButtonRenderer("Apagar"));
		table.getColumn("Apagar").setCellEditor(new ButtonEditor(new JCheckBox(), "Apagar"));
	}

	//Filtrar tabela
	private void filtrarTabela(String filtro) {
	    // Obter os valores dos filtros
	    String filtroEstado = comboEstado.getSelectedItem().toString();  
	    String filtroMarca = comboMarca.getSelectedItem().toString();   
	    String filtroDepartamento = comboDepartamento.getSelectedItem().toString(); 
	    String filtroCodigo = txtCodigoFiltro.getText().trim();  
	 	tableModel.setRowCount(0); 
	    carregarDadosCSV(Constants.ATIVOS_CSV);
	    // Verificar se os filtros estão em Todos e Código está vazio
	    if (filtroEstado.equals("Todos") && filtroDepartamento.equals("Todos") && filtroMarca.equals("Todos") && filtroCodigo.isEmpty()) {
	        return;  // Retorna sem aplicar o filtro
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
	}
	
	// Classe para renderizar botões dentro da JTable
	class ButtonRenderer extends JButton implements TableCellRenderer {
		private static final long serialVersionUID = 1L;

		public ButtonRenderer(String action) {
			setText(action);
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {
			return this;
		}
	}

	class ButtonEditor extends DefaultCellEditor {

		private static final long serialVersionUID = 1L;
		private JButton button;
		private int linhaSelecionada = -1; // iinicializar como nao selecionada
		private boolean isClicked;
		private String action;

		public ButtonEditor(JCheckBox checkBox, String action) {
			super(checkBox);
			this.action = action;
			button = new JButton(action);
			button.addActionListener(_ -> {
				if (linhaSelecionada >= 0) { // Garantir que a linha está selecionada
					fireEditingStopped(); 
				} else {
					JOptionPane.showMessageDialog(Ativos.this, "Nenhuma linha selecionada.", "Erro",
							JOptionPane.ERROR_MESSAGE);
				}
			});
		}

		@Override
		public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
				int column) {
			linhaSelecionada = row; //Atualizar linha selecionada
			isClicked = true;
			return button;
		}

		@Override
		public Object getCellEditorValue() {
			if (isClicked && linhaSelecionada >= 0) { //  Garantir que a linha está selecionada
				if (action.equals("Editar")) {
					editarAtivo(linhaSelecionada); // invocar metodo de edição
				} else if (action.equals("Apagar")) {
					apagarAtivo(linhaSelecionada); // invocar metodo de apagar
				}
			}
			isClicked = false;
			return action;
		}
	}

	// Métodos para mostar o painel edicao e carregar as informacoes do ativo
	private void editarAtivo(int linha) {
		configurarPainelEdicao();
		mostrarInformacoesAtivo(linha);
	}

	//Configurar painel de edição 
	private void configurarPainelEdicao() {
		// Criar o painel de edição
		JPanel painelEdicao = new JPanel();
		painelEdicao.setBounds(50, 570, 500, 400);
		painelEdicao.setLayout(null);
		getContentPane().add(painelEdicao);

		JLabel lblIdAtivo = new JLabel("ID do Ativo");
		lblIdAtivo.setBounds(10, 5, 100, 14);
		painelEdicao.add(lblIdAtivo);
		txtId = new JTextField();
		txtId.setBounds(136, 5, 198, 20);
		txtId.setEnabled(false);
		painelEdicao.add(txtId);

		// Labels e campos de entrada
		JLabel lblNomeAtivo = new JLabel("Nome do Ativo");
		lblNomeAtivo.setBounds(10, 29, 100, 14);
		painelEdicao.add(lblNomeAtivo);
		txtAtivo = new JTextField();
		txtAtivo.setBounds(136, 26, 198, 20);
		painelEdicao.add(txtAtivo);

		JLabel lblUser = new JLabel("Utilizador");
		lblUser.setBounds(10, 57, 100, 14);
		painelEdicao.add(lblUser);
		cbUser = new JComboBox<>();
		cbUser.setBounds(136, 54, 198, 22);
		painelEdicao.add(cbUser);
		comboBoxUtilizador();

		JLabel lblDepartamento = new JLabel("Departamento");
		lblDepartamento.setBounds(10, 86, 100, 14);
		painelEdicao.add(lblDepartamento);
		List<String> departamentos = carregarDepartamentosCSV(Constants.DEPARTAMENTOS_CSV);
		cbDepartamento = new JComboBox<>(departamentos.toArray(new String[0]));
		cbDepartamento.setBounds(136, 82, 198, 22);
		cbDepartamento.removeItemAt(0);
		
		painelEdicao.add(cbDepartamento);
		// comboBoxDepartamento(); // Chama função para preencher os departamentos

		JLabel lblEstado = new JLabel("Estado");
		lblEstado.setBounds(10, 115, 100, 14);
		painelEdicao.add(lblEstado);
		cbEstado = new JComboBox<>(new String[] { "Em Uso", "Reserva", "Empréstimo" });
		cbEstado.setBounds(136, 111, 198, 22);
		painelEdicao.add(cbEstado);

		JLabel lblNumSerie = new JLabel("Nº de Série");
		lblNumSerie.setBounds(10, 143, 100, 14);
		painelEdicao.add(lblNumSerie);
		txtserial = new JTextField();
		txtserial.setBounds(136, 140, 198, 20);
		painelEdicao.add(txtserial);

		JLabel lblMarca = new JLabel("Marca");
		lblMarca.setBounds(10, 171, 100, 14);
		painelEdicao.add(lblMarca);
		cbMarca = new JComboBox<>();
		cbMarca.setBounds(136, 168, 198, 22);
		painelEdicao.add(cbMarca);
		comboBoxMarca();
		

		JLabel lblModelo = new JLabel("Modelo");
		lblModelo.setBounds(10, 199, 100, 14);
		painelEdicao.add(lblModelo);
		cbModelo = new JComboBox<>();
		cbModelo.setBounds(136, 196, 198, 22);
		painelEdicao.add(cbModelo);
		//comboBoxModelo();
		
		cbMarca.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		       // int selectedIndex = cbMarca.getSelectedIndex(); // Index selecionada na combobox
		        String selectedValue = cbMarca.getSelectedItem().toString(); //Valor selecionado na comboboc
		        	comboBoxModelo(selectedValue);		     
		    }
		});

		JLabel lblIPAddress = new JLabel("Endereço de IP");
		lblIPAddress.setBounds(10, 227, 100, 14);
		painelEdicao.add(lblIPAddress);
		txtIp = new JTextField();
		txtIp.setBounds(136, 224, 198, 20);
		painelEdicao.add(txtIp);

		JLabel lblMACAdress = new JLabel("MAC Address");
		lblMACAdress.setBounds(10, 256, 100, 14);
		painelEdicao.add(lblMACAdress);
		txtMacAddress = new JTextField();
		txtMacAddress.setBounds(136, 252, 198, 20);
		painelEdicao.add(txtMacAddress);

		JLabel lblRam = new JLabel("Memória RAM");
		lblRam.setBounds(10, 284, 100, 14);
		painelEdicao.add(lblRam);
		txtRam = new JTextField();
		txtRam.setBounds(136, 280, 198, 20);
		painelEdicao.add(txtRam);

		JLabel lblCpu = new JLabel("CPU");
		lblCpu.setBounds(10, 312, 100, 14);
		painelEdicao.add(lblCpu);
		txtCpu = new JTextField();
		txtCpu.setBounds(136, 309, 198, 20);
		painelEdicao.add(txtCpu);

		// Botão Confirmar
		JButton btnConfirmarAtivo = new JButton("Confirmar");
		btnConfirmarAtivo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				editarAtivoSelecionado();
			}
		});
		btnConfirmarAtivo.setBounds(136, 335, 100, 30);
		painelEdicao.add(btnConfirmarAtivo);

		// Botão Cancelar
		JButton btnCancelAtivo = new JButton("Cancelar");
		btnCancelAtivo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				//
				painelEdicao.setVisible(false);
			}
		});
		btnCancelAtivo.setBounds(244, 335, 100, 30);
		painelEdicao.add(btnCancelAtivo);

		painelEdicao.setVisible(true);
		painelEdicao.revalidate();
		painelEdicao.repaint();
	}
	
	//Função que adiciona os modelos a combobox em funcao da marca selecionada
	private void comboBoxModelo(String MarcaSelecionada) {
			try (BufferedReader reader = new BufferedReader(new FileReader(Constants.MODELO_CSV))){ //Vai buscar os modelos ao ficheiro indicado
				cbModelo.removeAllItems();
				String linha;
				reader.readLine();
				
				while ((linha = reader.readLine()) != null) {
					String[] divide = linha.split(";");
					
					if (divide.length > 1) {
	                    String modelo = divide[2];  // A terceira coluna contém o modelo
	                	String marca = divide[1]; // A segunda coluna contém a marca
	                    if(marca.equals(MarcaSelecionada))
	                    {
						// Adicionar o nome ao JComboBox
	                    cbModelo.addItem(modelo);
	                    marcaModeloMap.put(modelo, marca);
	                    }
	                }
				}
				
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this, "Erro ao carregar informação.", "Erro", JOptionPane.ERROR_MESSAGE);
			}
		}

	//Carregar comboBox com as marcas existentes no CSV
	private void comboBoxMarca() {
		try (BufferedReader reader = new BufferedReader(new FileReader(Constants.MARCA_CSV))) {

			String linha;
			reader.readLine();

			while ((linha = reader.readLine()) != null) {
				String[] divide = linha.split(";");

				if (divide.length > 1) {
					String marca = divide[1]; // A segunda coluna contém o nome

					// Adicionar o nome ao JComboBox
					cbMarca.addItem(marca);
				}
			}

		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar informação.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	//Editar ativo selecionado
	private void editarAtivoSelecionado() {
		// Obter os novos valores das caixas de texto e comboBoxes
		String nomeAtivo = txtAtivo.getText();
		String numeroSerie = txtserial.getText();
		String modelo = (String) cbModelo.getSelectedItem();
		String estado = (String) cbEstado.getSelectedItem();
		String ip = txtIp.getText();
		String mac = txtMacAddress.getText();
		String ram = txtRam.getText();
		String cpu = txtCpu.getText();
		String user = (String) cbUser.getSelectedItem();
		String marca =  (String) cbMarca.getSelectedItem();
		String departamento =  (String) cbDepartamento.getSelectedItem();

		JOptionPane.showMessageDialog(this,
				"Ativo atualizado:\n" + "Nome: " + nomeAtivo + "\nNúmero de Série: " + numeroSerie + "\nModelo: "
						+ modelo + "\nEstado: " + estado + "\nEndereço de IP: " + ip + "\nMAC Address: " + mac
						+ "\nMemória RAM: " + ram + "\nCPU: " + cpu + "\nUtilizador: " + user + "\nDepartamento: " + departamento);

		// Atualizar a tabela com os dados editados
		atualizarAtivoNoCSV(txtId.getText(),nomeAtivo,numeroSerie, modelo, estado, ip, mac, ram, cpu, user, marca, departamento  );
		carregarDadosCSV(Constants.ATIVOS_CSV);
		filtrarTabela("");		
	}
	
	private void atualizarAtivoNoCSV(String idSelecionado, String nomeAtivo, String numeroSerie, String modelo, String estado, String ip, String mac, String ram, String cpu, String user, String marca,String departamento) {
	        List<String[]> linhas = new ArrayList<>();
	        List<String[]> linhasFinal = new ArrayList<>();
	      
	        try {
	            // Abrir o arquivo CSV para leitura
	            BufferedReader bufferedReader = new BufferedReader(new FileReader(Constants.ATIVOS_CSV));
	            String linha;
	            
	            // Ler o cabeçalho
	            String cabecalho = bufferedReader.readLine();
	            if (cabecalho != null) {
	                linhas.add(cabecalho.split(";")); 
	                linhasFinal.add(cabecalho.split(";"));  
	            }
	        
	            // Ler as linhas de dados e armazenar na lista
	            while ((linha = bufferedReader.readLine()) != null) {
	                linha = linha.trim();  
	                System.out.println(idSelecionado);
	                if (linha.isEmpty()) {
	                    continue;
	                }
	                String[] dados = linha.split(";");
	                // Verificar se o ID da linha corresponde ao ID selecionado
	                if (dados[0].trim().equals(idSelecionado)) {
	                   // Atualizar o ativo no CSV
	                   dados[1] = nomeAtivo;  // Atualiza o ativo com o novo valor
	                   dados[6] = numeroSerie; 
	                   dados[3] = modelo;
	                   dados[5] = estado;
	                   dados[9] = ip;
	                   dados[10] = mac;
	                   dados[7] = marca;
	                   dados[11] = ram;
	                   dados[12] = cpu;
	                   dados[8] = modelo;
	                   dados[2] = user; 
	                   dados[3] = user; 
	                   dados[4] = departamento; 
	            
	                }
	                linhas.add(dados);  // Adicionar a linha (atualizada ou não)               
	            }            

	            bufferedReader.close();  // Fechar o arquivo após leitura

	            // Reescrever o arquivo CSV com as linhas atualizadas
	            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(Constants.ATIVOS_CSV));
	            
	            // Escrever as linhas de volta no arquivo
	            for (String[] dadosLinha : linhas) {
	                StringBuilder linhaEscrita = new StringBuilder();
	                for (int col = 0; col < dadosLinha.length; col++) {
	                    linhaEscrita.append(dadosLinha[col]);
	                    if (col < dadosLinha.length - 1) {
	                        linhaEscrita.append(";");
	                    }
	                }
	                bufferedWriter.write(linhaEscrita.toString());
	                bufferedWriter.newLine();  // Nova linha após cada linha de dados
	            }

	            bufferedWriter.close();  // Fechar o arquivo após escrever os dados
	          //  JOptionPane.showMessageDialog(ModelosPanel.this, "Modelo atualizado com sucesso no CSV.");

	        } catch (IOException e) {
	            //JOptionPane.showMessageDialog(ModelosPanel.this, "Erro ao atualizar o arquivo CSV.", "Erro", JOptionPane.ERROR_MESSAGE);
	            e.printStackTrace();
	        }
	    }

	//Mostra as informações do ativo em  painel
	private void mostrarInformacoesAtivo(int linha) {
		// Obter as informações do ativo da linha selecionada na tabela com a nova ordem
		String id= (String) tableModel.getValueAt(linha, 0); 
		String nomeAtivo = (String) tableModel.getValueAt(linha, 1); 
		String nomeUtilizador = (String) tableModel.getValueAt(linha, 3);
		String departamento = (String) tableModel.getValueAt(linha, 4);
		String marca = (String) tableModel.getValueAt(linha, 7); 
		String estado = (String) tableModel.getValueAt(linha, 5);
		String numeroSerie = (String) tableModel.getValueAt(linha, 6); 
		String modelo = (String) tableModel.getValueAt(linha, 8); 
		String ip = (String) tableModel.getValueAt(linha, 9); 
		String mac = (String) tableModel.getValueAt(linha, 10);
		String ram = (String) tableModel.getValueAt(linha, 11); 
		String cpu = (String) tableModel.getValueAt(linha, 12); 

		// Exibir essas informações nas caixas de texto / JComboBox
		txtAtivo.setText(nomeAtivo);
		cbUser.setSelectedItem(nomeUtilizador);
		cbEstado.setSelectedItem(estado);
		txtserial.setText(numeroSerie);
		cbMarca.setSelectedItem(marca);
		cbDepartamento.setSelectedItem(departamento);
		cbModelo.setSelectedItem(modelo);
		txtIp.setText(ip);
		txtMacAddress.setText(mac);
		txtRam.setText(ram);
		txtCpu.setText(cpu);
		txtId.setText(id);
	}

	//Apagar ativo
	private void apagarAtivo(int linha) {
		if (linha >= 0 && linha < tableModel.getRowCount()) { // Garantir que o row index é válido
			int confirmacao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja apagar este ativo?",
					"Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (confirmacao == JOptionPane.YES_OPTION) {
				String idAtivo = (String) tableModel.getValueAt(linha, 0); //
				boolean sucesso = removerAtivoDoCSV(idAtivo); // Remover ativo do CSV

				if (sucesso) {
					JOptionPane.showMessageDialog(this, "Ativo apagado com êxito.", "Apagado",
							JOptionPane.WARNING_MESSAGE);

				} else {
					JOptionPane.showMessageDialog(this, "Erro ao apagar o ativo.", "Erro", JOptionPane.ERROR_MESSAGE);
				}
			}
		} else {
			JOptionPane.showMessageDialog(this, "Nenhuma linha selecionada ou linha inválida.", "Erro",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// Método para remover o ativo do CSV
	private boolean removerAtivoDoCSV(String idAtivo) {

		File arquivo = new File(Constants.ATIVOS_CSV);
		File tempArquivo = new File("Ativos_temp.csv");

		try (BufferedReader reader = new BufferedReader(new FileReader(arquivo));
				BufferedWriter writer = new BufferedWriter(new FileWriter(tempArquivo))) {

			String linha;
			boolean ativoEncontrado = false;
			boolean primeiro = true; // Variável para identificar a primeira linha (cabeçalho)

			while ((linha = reader.readLine()) != null) {
				if (primeiro) {
					// Escreve o cabeçalho no arquivo temporário
					writer.write(linha);
					writer.newLine();
					primeiro = false; // Marca que a primeira linha foi processada
					continue;
				}

				String[] campos = linha.split(";");
				String id = campos[0]; // Supondo que a primeira coluna seja o ID

				if (!id.equals(idAtivo)) {
					writer.write(linha);
					writer.newLine();
				} else {
					ativoEncontrado = true; // Ativo a ser apagado foi encontrado
				}
			}

			// Substituir o arquivo original pelo arquivo temporário
			if (ativoEncontrado) {
				// Fechar o BufferedReader e o BufferedWriter
				reader.close();
				writer.close();

				// Apagar o arquivo original
				boolean arquivoApagado = arquivo.delete();
				if (arquivoApagado) {
					// Renomear o arquivo temporário
					boolean renomeado = tempArquivo.renameTo(arquivo);
					if (renomeado) {
						// Atualizar a tabela
						atualizarTabela();
						return true;
					} else {
						System.out.println("Erro ao renomear o arquivo temporário.");
						tempArquivo.delete(); // Limpar o arquivo temporário
						return false;
					}
				} else {
					System.out.println("Erro ao deletar o arquivo original.");
					tempArquivo.delete(); // Limpar o arquivo temporário
					return false;
				}
			} else {
				tempArquivo.delete(); // Limpar o arquivo temporário
				return false; // Ativo não encontrado
			}

		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}

	//Atualizar a tabela
	public void atualizarTabela() {
		configurarTabela();
		carregarDadosCSV(Constants.ATIVOS_CSV);		
	}
}