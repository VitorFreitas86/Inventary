import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class MarcaModelo extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTable table;
    private DefaultTableModel tableModel;
    private ModelosPanel painelModelos;
    public String marca;
    
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                MarcaModelo frame = new MarcaModelo();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    public MarcaModelo() {     
    	configurarJanela();
        // Carregar dados do CSV de marcas
        carregarDadosCSV(Constants.MARCA_CSV);
        MenuSistema.adicionarMenu(this);
        setVisible(true);
        toFront();
    }
    
    //Configurar janela, paineis e botões
    public void configurarJanela() {
    	 setTitle("Marca e Modelos");
         setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
         setSize(1024, 768); 
         setLocationRelativeTo(null);
         
         // Criar o painel principal com GridLayout para exibir os dois painéis lado a lado
         contentPane = new JPanel(new GridLayout(1, 2, 10, 10)); // 1 linha, 2 colunas, espaçamento de 10px
         setContentPane(contentPane);
         
         // Criar o painel de marcas
         JPanel painelMarcas = new JPanel();
         painelMarcas.setBorder(BorderFactory.createTitledBorder("Marcas"));
         painelMarcas.setLayout(new BorderLayout());
         
         // Botão para adicionar marca
         JButton btnAddMarca = new JButton("Adicionar Marca");
         btnAddMarca.addActionListener(_ -> new NewMarca(MarcaModelo.this).setVisible(true));
         
         JButton btnEditMarca = new JButton("Editar");
         btnEditMarca.addActionListener(new ActionListener() {
             public void actionPerformed(ActionEvent e) {
            	 editarCelulaTabela();
            
             }
         });
         btnEditMarca.setBounds(165, 23, 153, 26);
         painelMarcas.add(btnEditMarca); 
         
         JButton btnDeleteMarca = new JButton("Apagar");
         btnDeleteMarca.addActionListener(new ActionListener() {
             public void actionPerformed(ActionEvent e) {
             	  	rowDelete();     
             }
         });
         btnDeleteMarca.setBounds(340, 23, 153, 26);
         painelMarcas.add(btnDeleteMarca); 
         
         // Painel superior para o botão
         JPanel painelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
         painelSuperior.add(btnAddMarca);
         
         // Criar a tabela de marcas
         configurarTabela();
         JScrollPane scrollPane = new JScrollPane(table);
         
         // Adicionar componentes ao painel de marcas
         painelMarcas.add(painelSuperior, BorderLayout.NORTH);
         painelMarcas.add(scrollPane, BorderLayout.CENTER);
         
         // Criar o painel de modelos 
         painelModelos = new ModelosPanel();
                         
         // Adicionar os dois painéis ao contentPane
         contentPane.add(painelMarcas);
         contentPane.add(painelModelos);
    }
    
    //Metodo para apagar linha
    private void rowDelete() {
    	// Obtém a linha selecionada
        int rowIndex = table.getSelectedRow();
        //Apanha o valor da celula com o nome da marca
        Object cellValue = table.getValueAt(rowIndex, 1);
        String marcaApagar = (cellValue != null) ? cellValue.toString() : "";

        // Verifica se uma linha foi selecionada
        if (rowIndex != -1) {
        	int resposta = JOptionPane.showConfirmDialog(null, "Tem a certeza que deseja apagar "+ marcaApagar + " e todos os modelos associados?", "Confirmação", JOptionPane.YES_NO_OPTION);

        	if (resposta == JOptionPane.YES_OPTION) {
        	    tableModel.removeRow(rowIndex);
        	    //ApagarMarca e reescrever CSV
        	    atualizarCSV();
        	    //Apagar modelos associados a marca e reescrever o CSV
        	    apagarModelosCSV(marcaApagar);
        	    // Atualiza a tabela
        	    carregarDadosCSV(Constants.MARCA_CSV);
        	    //Reiniciar frame modelos
        	    SwingUtilities.invokeLater(() -> {
        	        contentPane.remove(painelModelos);  
        	        painelModelos = new ModelosPanel(); 
        	        contentPane.add(painelModelos);
        	        contentPane.revalidate();
        	        contentPane.repaint();
        	    });
        	}
        } else {        
            JOptionPane.showMessageDialog(null, "Por favor, selecione uma linha para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }         
    }
    
    //Metodo para atualizar CSV apos apagar
    private void atualizarCSV() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.MARCA_CSV))) {
            // Escrever o cabeçalho
            StringBuilder header = new StringBuilder();
            for (int j = 0; j < tableModel.getColumnCount() - 1; j++) {  // Ignora a última coluna
                header.append(tableModel.getColumnName(j));  
                if (j < tableModel.getColumnCount() - 2) {  
                    header.append(";");
                }
            }
            writer.write(header.toString());
            writer.newLine();  

            // Escrever os dados das linhas
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                StringBuilder row = new StringBuilder();

                for (int j = 0; j < tableModel.getColumnCount() - 1; j++) {  
                    Object cellValue = tableModel.getValueAt(i, j);

                    // Verifica se o valor da célula é null e substitui por uma string vazia
                    if (cellValue == null) {
                        row.append(""); 
                    } else {
                        row.append(cellValue.toString()); 
                    }

                    // Se não for a última coluna, adiciona o separador ";"
                    if (j < tableModel.getColumnCount() - 2) {  
                        row.append(";");
                    }
                }
                writer.write(row.toString());
                writer.newLine();
            }
            JOptionPane.showMessageDialog(null, "Dados atualizados com sucesso!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Apagar Modelos
    private void apagarModelosCSV(String valorParaExcluir) {
        List<String[]> linhas = new ArrayList<>();  // Lista para armazenar os dados do CSV
        List<String[]> linhasFinal = new ArrayList<>();  // Lista para armazenar as linhas após exclusão
        int linhasRemovidas = 0;

        try {
            // Abrir o arquivo CSV para leitura
            BufferedReader bufferedReader = new BufferedReader(new FileReader(Constants.MODELO_CSV));
            String linha;

            // Ler o cabeçalho
            String cabecalho = bufferedReader.readLine();
            if (cabecalho != null) {
                linhas.add(cabecalho.split(";"));  // Armazenar o cabeçalho
                linhasFinal.add(cabecalho.split(";"));  // Adicionar o cabeçalho na lista final
            }

            // Ler as linhas de dados e armazenar na lista
            while ((linha = bufferedReader.readLine()) != null) {
                linha = linha.trim();

                if (linha.isEmpty()) {
                    continue;
                }

                String[] dados = linha.split(";");
                linhas.add(dados);  // Armazena as linhas de dados na lista
            }

            bufferedReader.close();  // Fecha o BufferedReader

            // Remover as linhas onde coluna 1 seja igual ao valorPAraExcluir
            for (int i = 1; i < linhas.size(); i++) {  
                String[] dadosCSV = linhas.get(i);
                String valorColunaB = dadosCSV[1].trim();  

                // Faz a comparacao entre o valor da celula da coluna e a string de entrada
                if (valorColunaB.equals(valorParaExcluir)) {
                    linhasRemovidas++;
                    continue;  // Pula a linha a ser excluída
                }

                // Caso contrário, adiciona a linha na lista final
                linhasFinal.add(dadosCSV);
            }           

            // Criar o FileWriter e BufferedWriter para reescrever o arquivo CSV
            FileWriter writer = new FileWriter(Constants.MODELO_CSV);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);

            // Escrever as linhas finais no arquivo
            for (String[] dadosLinha : linhasFinal) {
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

            bufferedWriter.close();  // Fecha o BufferedWriter
            if(linhasRemovidas!=0){
            	JOptionPane.showMessageDialog(null, "Modelo excluído e CSV atualizado com sucesso.");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar o arquivo CSV.", "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    //Adicionar botao ver detalhes
    private void adicionarBotaoVerDetalhes() {
        // Verifique a última coluna para ver se é a coluna "Ação"
        int colunaAcao = table.getColumnCount() - 1;
        if (colunaAcao >= 0 && table.getColumnName(colunaAcao).equals("Ação")) {
            table.getColumnModel().getColumn(colunaAcao)
                 .setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(colunaAcao)
                 .setCellEditor(new ButtonEditor(new JCheckBox()));
        }
    }

    //Configurar tabela
    private void configurarTabela() {
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        table.setDefaultEditor(Object.class, null); 
      
    }
    
    //Carregar dados CSV
    private void carregarDadosCSV(String caminhoFicheiro) {
        List<String[]> linhas = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
            String linha;
            // Lê o cabeçalho original
            String[] cabecalhoOriginal = br.readLine().split(";");
            
            // Verifica se a coluna "Ação" já existe, se não, adiciona
            boolean hasAcaoColumn = false;
            for (String col : cabecalhoOriginal) {
                if (col.equalsIgnoreCase("Ação")) {
                    hasAcaoColumn = true;
                    break;
                }
            }
            
            // Se a coluna "Ação" não existe, adiciona
            String[] cabecalho = new String[cabecalhoOriginal.length + (hasAcaoColumn ? 0 : 1)];
            System.arraycopy(cabecalhoOriginal, 0, cabecalho, 0, cabecalhoOriginal.length);
            if (!hasAcaoColumn) {
                cabecalho[cabecalho.length - 1] = "Ação";
            }
            
            tableModel.setColumnIdentifiers(cabecalho);

            // Lê as linhas do CSV e adiciona a coluna "Ação" para cada linha
            while ((linha = br.readLine()) != null) {
                String[] dadosOriginal = linha.split(";");
                String[] dados = new String[dadosOriginal.length + (hasAcaoColumn ? 0 : 1)];
                System.arraycopy(dadosOriginal, 0, dados, 0, dadosOriginal.length);
                if (!hasAcaoColumn) {
                    dados[dados.length - 1] = "Ver Modelos"; 
                }
                linhas.add(dados);
            }

            // Atualiza a tabela com os dados carregados
            tableModel.setRowCount(0);
            for (String[] linhaDados : linhas) {
                tableModel.addRow(linhaDados);
            }

            // Configurar o botão na coluna "Ação"
            adicionarBotaoVerDetalhes();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Metodo para altulizar painel modelos apos a inserção em NewModelo
    public void recarregarTabelaModelos(String marcaFiltro) {
      painelModelos.carregarModelosCSV(Constants.MODELO_CSV,marcaFiltro);
    }
    
    //Metodo para altulizar painel modelos apos a inserção em NewMarca
    public void recarregarTabela() {
        carregarDadosCSV(Constants.MARCA_CSV);
    }
    
    //Editar valor da celula
    private void editarCelulaTabela() {
        int row = table.getSelectedRow();  // Obter a linha selecionada
        int col = table.getSelectedColumn();  // Obter a coluna selecionada
        
        // Verifica se uma célula foi selecionada
        if (row == -1 || col == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecione uma célula para editar.");
            return;
        }
        
        // Verifica se a coluna selecionada é a coluna da marca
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
            guardarDadosCSV();  
        }
    }

    //Guardar dados no CSV apos edicao
    private void guardarDadosCSV() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.MARCA_CSV))) {
            // Escrever cabeçalhos da tabela
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                writer.write(tableModel.getColumnName(i));
                if (i < tableModel.getColumnCount() - 1) {
                    writer.write(";");
                }
            }
            writer.newLine();

            //escrever as linha da tabela
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    // Verifica se o valor é null e substitui por uma string vazia
                    String cellValue = (String) tableModel.getValueAt(i, j);
                    if (cellValue == null) {
                        cellValue = ""; // Substitui null por string vazia
                    }
                    writer.write(cellValue);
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
    
    // Classe para renderizar o botão dentro da JTable
    class ButtonRenderer extends JButton implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        
        public ButtonRenderer() {
            setText("Ver Modelos");
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            return this;
        }
    }
      
    class ButtonEditor extends DefaultCellEditor {
        private static final long serialVersionUID = 1L;
        private JButton button;
        private int linhaSelecionada;
        private boolean isClicked;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Ver Modelos");
            button.addActionListener((_) -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            linhaSelecionada = row;
            isClicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isClicked) {
                
                marca = tableModel.getValueAt(linhaSelecionada, 1).toString();
                System.out.println(marca);
                // Atualiza o painel de modelos com os modelos da marca selecionada
                painelModelos.carregarModelosCSV(Constants.MODELO_CSV,marca);
            }
            isClicked = false;
            return "Ver Modelos";
        }
    }
   
   //  classe MarcaModelo
    class ModelosPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTable tableModelos;
    private DefaultTableModel modeloTableModel;
    private JButton btnModelo;  
    private JButton btnEditar;  

    // Configura o painel com um título e um layout e adiciona tabela modelos e botoes
    public ModelosPanel() {    	
        setBorder(BorderFactory.createTitledBorder("Modelos"));
        setLayout(new BorderLayout());

        // Inicializa o modelo e a tabela
        modeloTableModel = new DefaultTableModel();
        tableModelos = new JTable(modeloTableModel);
        tableModelos.setDefaultEditor(Object.class, null); 
        JScrollPane scrollPane = new JScrollPane(tableModelos);
        add(scrollPane, BorderLayout.CENTER);

        JLabel lblDefault = new JLabel("Selecione uma marca para ver os modelos.");
        lblDefault.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblDefault, BorderLayout.NORTH);

        // Cria o botão para adicionar modelos
        btnModelo = new JButton("Adicionar Modelo");
        btnModelo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Cria e exibe a janela para adicionar um novo modelo
                new NewModelo(MarcaModelo.this, marca ).setVisible(true);
            }
        });

        // Desabilita o botão inicialmente
        btnModelo.setEnabled(false);

        // Cria o botão de editar modelos
        btnEditar = new JButton("Editar Modelos");
        btnEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	editarLinha();
            }
        });

        // Desabilita o botão de edição inicialmente
        btnEditar.setEnabled(false);

        // Adiciona os botões ao painel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnModelo);
        buttonPanel.add(btnEditar);
        add(buttonPanel, BorderLayout.SOUTH);
        
    }
    
    //Atualizar o modelo
    private void editarLinha() {
        // Obter as linhas selecionadas
        int[] linhasSelecionadas = tableModelos.getSelectedRows();

        // Verifica se há linhas selecionadas
        if (linhasSelecionadas.length == 0) {
            JOptionPane.showMessageDialog(ModelosPanel.this, "Nenhuma linha selecionada para editar.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Iterar sobre as linhas selecionadas e permitir edição
        for (int linha : linhasSelecionadas) {
            // Obter o ID da linha selecionada 
            String idSelecionado = (String) modeloTableModel.getValueAt(linha, 0); // ID da tabela

            // Obter os dados do modelo da linha selecionada
            String modeloAtual = (String) modeloTableModel.getValueAt(linha, 2); 

            // Pedir para o utilizador editar o valor do modelo
            String novoModelo = JOptionPane.showInputDialog(ModelosPanel.this, "Novo modelo para " + modeloAtual, modeloAtual);

            if (novoModelo != null && !novoModelo.isEmpty()) {
                // Atualizar o modelo na tabela
                modeloTableModel.setValueAt(novoModelo, linha, 2); // Atualizar o modelo na tabela

                // Atualizar o CSV também
                atualizarModeloNoCSV(idSelecionado, novoModelo);
            }
        }
    }

    //Atualizar modelos no csv
    private void atualizarModeloNoCSV(String idSelecionado, String novoModelo) {
        List<String[]> linhas = new ArrayList<>();
        List<String[]> linhasFinal = new ArrayList<>();
        
        try {
            // Abrir o arquivo CSV para leitura
            BufferedReader bufferedReader = new BufferedReader(new FileReader(Constants.MODELO_CSV));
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

                if (linha.isEmpty()) {
                    continue;
                }
                String[] dados = linha.split(";");
                // Verificar se o ID da linha corresponde ao ID selecionado
                if (dados[0].trim().equals(idSelecionado)) {
                   // Atualizar o modelo no CSV
                   dados[2] = novoModelo;  // Atualiza o modelo com o novo valor
                
                }
                linhas.add(dados);  // Adicionar a linha               
            }            

            bufferedReader.close();  // Fechar o arquivo após leitura

            // Reescrever o arquivo CSV com as linhas atualizadas
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(Constants.MODELO_CSV));
            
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
                bufferedWriter.newLine(); 
            }

            bufferedWriter.close();  // Fechar o arquivo após escrever os dados
            JOptionPane.showMessageDialog(ModelosPanel.this, "Modelo atualizado com sucesso no CSV.");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(ModelosPanel.this, "Erro ao atualizar o arquivo CSV.", "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
   
    //Carregar os modelos em funcao da marca
    public void carregarModelosCSV(String caminhoFicheiro, String marcaFiltro) {
        List<String[]> linhas = new ArrayList<>();
        System.out.println("Marca filtro: " + marcaFiltro);

        // Validar o filtro
        if (marcaFiltro == null || marcaFiltro.trim().isEmpty()) {
            System.out.println("Marca filtro inválido.");
            return; 
        }

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoFicheiro))) {
            String linha;
            String[] cabecalho = br.readLine().split(";");
            String[] cabecalhoModificado = new String[cabecalho.length + 1];
            System.arraycopy(cabecalho, 0, cabecalhoModificado, 0, cabecalho.length);
            cabecalhoModificado[cabecalho.length] = "Ação"; 
            modeloTableModel.setColumnIdentifiers(cabecalhoModificado);

            // Ler e processar cada linha do CSV
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();  
                if (linha.isEmpty()) {
                    continue;  
                }

                System.out.println("Linha lida do CSV: " + linha); 
                String[] dados = linha.split(";");

                if (dados.length > 1) {  // Verificar se a linha tem pelo menos 2 colunas
                    String marcaNoCSV = dados[1].trim(); 

                    // Verificar se a marca do CSV corresponde à marca filtrada
                    if (marcaNoCSV.equalsIgnoreCase(marcaFiltro.trim())) {
                        System.out.println("Modelo encontrado: " + dados[2] + " - Marca: " + marcaNoCSV); 
                        String[] dadosComAcao = new String[dados.length + 1];
                        System.arraycopy(dados, 0, dadosComAcao, 0, dados.length);
                        dadosComAcao[dados.length] = "Apagar"; 
                        linhas.add(dadosComAcao);  
                    }
                }
            }

            // Atualizar a tabela com os dados filtrados
            modeloTableModel.setRowCount(0);  
            for (String[] linhaDados : linhas) {
                modeloTableModel.addRow(linhaDados); 
            }

            tableModelos.getColumnModel().getColumn(cabecalho.length).setCellRenderer(new ButtonRenderer());
            tableModelos.getColumnModel().getColumn(cabecalho.length).setCellEditor(new ButtonEditor(new JCheckBox()));

            // Habilita os botões após o carregamento da tabela
            btnModelo.setEnabled(true);
            btnEditar.setEnabled(true);

            if (linhas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum modelo encontrado para a marca especificada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Classe para renderizar o botão de apagar dentro da JTable
    class ButtonRenderer extends JButton implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        public ButtonRenderer() {
            setText("Apagar");
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            return this;
        }
    }

    // Classe para capturar os cliques no botão de apagar
    class ButtonEditor extends DefaultCellEditor {
        private static final long serialVersionUID = 1L;
        private JButton button;
        private int linhaSelecionada;
        private boolean isClicked;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Apagar");
            button.addActionListener((_) -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            linhaSelecionada = row;
            isClicked = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isClicked) {
                // Apagar a linha ao clicar no botão
                int confirm = JOptionPane.showConfirmDialog(tableModelos, "Tem certeza que deseja excluir este modelo?", 
                                                            "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    // Remover a linha selecionada e selecionar table row           
                   tableModelos.setRowSelectionInterval(linhaSelecionada, linhaSelecionada);
                   apagarModelosCSV();
                   tableModelos.clearSelection();
                   modeloTableModel.removeRow(linhaSelecionada);
                }
            }
            isClicked = false;
            return "Apagar";
        }
    }

    // Método para atualizar o CSV depois da exclusão
    private void apagarModelosCSV() {
        List<String[]> linhas = new ArrayList<>();  // Lista para armazenar os dados do CSV
        List<String[]> linhasFinal = new ArrayList<>();  // Lista para armazenar as linhas sem as removidas
        int linhasRemovidas = 0;

        try {
            // Abrir o arquivo CSV para leitura
            BufferedReader bufferedReader = new BufferedReader(new FileReader(Constants.MODELO_CSV));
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
            
                if (linha.isEmpty()) {
                    continue;
                }
                String[] dados = linha.split(";");
                linhas.add(dados);              
            }

            bufferedReader.close();  

            // Obter o índice da linha selecionada na tabela
            int linhaSelecionada = tableModelos.getSelectedRow(); 

            if (linhaSelecionada == -1) {  // Verificar se nenhuma linha foi selecionada
                JOptionPane.showMessageDialog(this, "Selecione uma linha para excluir.");
                return;
            }

            // Obter o ID da linha selecionada na tabela
            String idTabelaSelecionada = (String) modeloTableModel.getValueAt(linhaSelecionada, 0);     

            // Remover as linhas que têm um ID correspondente na tabela
            for (int i = 1; i < linhas.size(); i++) {  
                String[] dadosCSV = linhas.get(i);  
                String idCSV = dadosCSV[0].trim(); 
               
                // Comparar o ID da linha selecionada com o ID da linha do CSV
                if (idCSV.equals(idTabelaSelecionada)) {
                    linhasRemovidas++;
                    continue; 
                }
                // Adicionar a linha não removida na lista final
                linhasFinal.add(dadosCSV);
            }

            // Se não houver nenhuma linha para remover, mostrar mensagem de alerta
            if (linhasRemovidas == 0) {
                JOptionPane.showMessageDialog(this, "Nenhuma linha foi marcada para remoção.");
                return;
            }            
            
            // Criar o FileWriter e BufferedWriter para reescrever o arquivo CSV
            FileWriter writer = new FileWriter(Constants.MODELO_CSV);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);    
            
            for (String[] dadosLinha : linhasFinal) {
                StringBuilder linhaEscrita = new StringBuilder();
                for (int col = 0; col < dadosLinha.length; col++) {
                    linhaEscrita.append(dadosLinha[col]);
                    if (col < dadosLinha.length - 1) {
                        linhaEscrita.append(";");
                    }
                }
                bufferedWriter.write(linhaEscrita.toString());
                bufferedWriter.newLine();  
            }

            bufferedWriter.close();  
            JOptionPane.showMessageDialog(this, "Modelo excluído e CSV atualizado com sucesso.");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar o arquivo CSV.", "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
  }
}