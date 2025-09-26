import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class NewAtivos  extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel Janela;
	private JTextField txtAtivo, txtserial, txtIp, txtMacAddress, txtRam, txtCpu;
	private Map<String, String> marcaModeloMap = new HashMap<>(); //Hashmap que irá associar a marca ao modelo selecionado
	private Map<String, String> nomeDepMap = new HashMap<>(); //Hashmap que irá associar o departamento ao utilizador selecionado
	private Map<String, String> nomeUsernameMap = new HashMap<>(); //Hashmap que irá associar o nome ao utilizador selecionado
	private JComboBox<String> cbModelo, cbUser, cbEstado, cbMarca ;
	private Ativos parentFrame; 

	public static void main(String[] args) {

	}

	public NewAtivos(Ativos parent) {
		this.parentFrame = parent; 
	    setTitle("Adicionar Ativo");
	    setAlwaysOnTop(true);
	    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	    setBounds(100, 100, 379, 390);
	    Janela = new JPanel();
	    Janela.setBorder(new EmptyBorder(5, 5, 5, 5));

	    setContentPane(Janela);
	    Janela.setLayout(null);
	    setLocationRelativeTo(null);
	    
	    // Labels
	    JLabel lblNomeAtivo = new JLabel("Nome do Ativo");
	    lblNomeAtivo.setBounds(10, 29, 120, 14); 
	    Janela.add(lblNomeAtivo);
	    
	    JLabel lblNumSerie = new JLabel("Nº de Série");
	    lblNumSerie.setBounds(10, 57, 120, 14); 
	    Janela.add(lblNumSerie);
	    
	    JLabel lblModelo = new JLabel("Modelo");
	    lblModelo.setBounds(10, 86, 120, 14); 
	    Janela.add(lblModelo);
	    
	    JLabel lblEstado = new JLabel("Estado");
	    lblEstado.setBounds(10, 115, 120, 14); 
	    Janela.add(lblEstado);
	    
	    JLabel lblIPAddress = new JLabel("Endereço de IP");
	    lblIPAddress.setBounds(10, 143, 120, 14); 
	    Janela.add(lblIPAddress);
	    
	    JLabel lblMACAdress = new JLabel("MAC Address");
	    lblMACAdress.setBounds(10, 171, 120, 14); 
	    Janela.add(lblMACAdress);
	    
	    JLabel lblRam = new JLabel("Memória RAM");
	    lblRam.setBounds(10, 199, 120, 14); 
	    Janela.add(lblRam);
	    
	    JLabel lblCpu = new JLabel("CPU");
	    lblCpu.setBounds(10, 227, 120, 14); 
	    Janela.add(lblCpu);
	    
	    JLabel lblUser = new JLabel("Utilizador");
	    lblUser.setBounds(10, 256, 120, 14); 
	    Janela.add(lblUser);
	    
	    // Text fields and combo boxes
	    txtAtivo = new JTextField();
	    txtAtivo.setBounds(136, 26, 198, 20);
	    Janela.add(txtAtivo);
	    txtAtivo.setColumns(10);
	    
	    txtserial = new JTextField();
	    txtserial.setColumns(10);
	    txtserial.setBounds(136, 54, 198, 20);
	    Janela.add(txtserial);
	    
	    JLabel lblMarca = new JLabel("Marca");
	    lblMarca.setBounds(10, 285, 120, 14); 
	    Janela.add(lblMarca);
	    cbMarca = new JComboBox<>();
	    cbMarca.setBounds(136, 282, 198, 22);
	    Janela.add(cbMarca);
		comboBoxMarca();
		cbMarca.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		        int selectedIndex = cbMarca.getSelectedIndex(); // Index selecionada na combobox
		        String selectedValue = cbMarca.getSelectedItem().toString(); //Valor selecionado na comboboc

		        if (selectedIndex != 0) { //Validar que o index selecionado é diferente de 1
		        	System.out.println("item selecionado");
		        	comboBoxModelo(selectedValue);
		            cbModelo.setEnabled(true);  // Hablitar modelo
		        } else {
		        	cbModelo.setSelectedIndex(-1); 
		            cbModelo.setEnabled(false); //desabilitar modelo se a combobox marcar for selecionada o index 0 (sleecione)
		        }
		    }
		});				
		
	    cbModelo = new JComboBox<>();
	    cbModelo.setBounds(136, 82, 198, 22);
	    cbModelo.setEnabled(false);
	    Janela.add(cbModelo);
	    
	    cbEstado = new JComboBox<>(new String[] { "Selecione", "Em Uso", "Reserva", "Emprestado" });
	    cbEstado.setBounds(136, 111, 198, 22);
	    Janela.add(cbEstado);
	    
	    txtIp = new JTextField();
	    txtIp.setColumns(10);
	    txtIp.setBounds(136, 140, 198, 20);
	    Janela.add(txtIp);
	    
	    txtMacAddress = new JTextField();
	    txtMacAddress.setColumns(10);
	    txtMacAddress.setBounds(136, 168, 198, 20);
	    Janela.add(txtMacAddress);
	    
	    txtRam = new JTextField();
	    txtRam.setColumns(10);
	    txtRam.setBounds(136, 196, 198, 20);
	    Janela.add(txtRam);
	    
	    txtCpu = new JTextField();
	    txtCpu.setColumns(10);
	    txtCpu.setBounds(136, 224, 198, 20);
	    Janela.add(txtCpu);
	    
	    cbUser = new JComboBox<>();
	    cbUser.setBounds(136, 252, 198, 22);
	    Janela.add(cbUser);
	    comboBoxUtilizador();
	    
	    // Buttons
	    JButton btnConfirmarAtivo = new JButton("Confirmar");
	    btnConfirmarAtivo.addActionListener(new ActionListener() {
	        public void actionPerformed(ActionEvent e) {
	            addAtivoCsv(); // Função que adiciona o ativo ao ficheiro csv
	        }
	    });
	    btnConfirmarAtivo.setBounds(117, 313, 107, 23);   
	    Janela.add(btnConfirmarAtivo);
	    
	    JButton btnCancelAtivo = new JButton("Cancelar");
	    btnCancelAtivo.addActionListener(new ActionListener() {
	        public void actionPerformed(ActionEvent e) {
	            dispose();
	        }
	    });
	    btnCancelAtivo.setBounds(244, 313, 107, 23);   
	    Janela.add(btnCancelAtivo);
	    
	    IdAtivo();
	}

	//Carregar comboBox com as marcas existentes no CSV
	private void comboBoxMarca() {
			try (BufferedReader reader = new BufferedReader(new FileReader(Constants.MARCA_CSV))) {

				String linha;
				reader.readLine();
			    cbMarca.addItem("Selecione");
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
	
	//Função que adiciona os modelos a combobox em funcao da marca selecionada
	private void comboBoxModelo(String MarcaSelecionada) {
		try (BufferedReader reader = new BufferedReader(new FileReader(Constants.MODELO_CSV))){ //Vai buscar os modelos ao ficheiro indicado
			cbModelo.removeAllItems();
			String linha;
			reader.readLine();
			cbModelo.addItem("Selecione");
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
	
	//Função que adiciona os utilizadores à combobox
	private void comboBoxUtilizador() {
		try (BufferedReader reader = new BufferedReader(new FileReader(Constants.UTILIZADORES_CSV))){//Vai buscar os utilizadores ao ficheiro indicado
			
			String linha;
			reader.readLine();
			cbUser.addItem("Selecione");
			while ((linha = reader.readLine()) != null) {
				String[] divide = linha.split(";");
				
				if (divide.length > 1) {
                    String nome = divide[1];  // A segunda coluna contém o nome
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
	
	//Função que adiciona os ativos e respetiva informação ao ficheiro
	private void addAtivoCsv() {

		//Ddeclaração das variáveis referentes ao ativo
		String nomeAtivo = txtAtivo.getText();
		Object nome = cbUser.getSelectedItem();
		String utilizador = nomeUsernameMap.getOrDefault(nome, "");
		String departamento = nomeDepMap.getOrDefault(nome, "");
		Object estado = cbEstado.getSelectedItem();
		String serial = txtserial.getText();
		Object modelo = cbModelo.getSelectedItem();
		String marca = marcaModeloMap.getOrDefault(modelo, "");
		String ip = txtIp.getText();
		String macAddress = txtMacAddress.getText();
		String ram = txtRam.getText();
		String cpu = txtCpu.getText();
		
		int id = ++ Constants.ULTIMO_ID; //Incrementa o valor do id existente no ficheiro
		String linha = id + ";" + nomeAtivo + ";" + nome + ";" + utilizador + ";" + departamento + ";" + estado + ";" + serial + ";" + marca + ";" + modelo + ";" + ip + ";" + macAddress + ";" + ram + ";" + cpu + "\n";
		
		//Verifica se os respetivos campos estão vazios, se for o caso apresenta mensagem
		if (nomeAtivo.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Nome do Ativo' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (serial.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Nº de Série' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (ip.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Endereço de IP' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (macAddress.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Mac Address' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (ram.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Memória RAM' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (cpu.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'CPU' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if ( cbMarca.getSelectedIndex() == 0) {
			JOptionPane.showMessageDialog(this, "O campo 'Marca' deve ser selecionado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (cbModelo.getSelectedIndex() == 0) {
			JOptionPane.showMessageDialog(this, "O campo 'Modelo' deve ser selecionado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (cbEstado.getSelectedIndex() == 0) {
			JOptionPane.showMessageDialog(this, "O campo 'Estado' deve ser selecionado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (cbUser.getSelectedIndex() == 0) {
			JOptionPane.showMessageDialog(this, "O campo 'Utilizador' deve ser selecionado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		
		//Tentará gravar o ficheiro, caso contrário mostra mensagem com erro
		try (FileWriter ficheiro = new FileWriter(Constants.ATIVOS_CSV, true)) {
			File csv = new File(Constants.ATIVOS_CSV);
			
			if(!csv.exists() || csv.length() == 0) {//Verifica se o ficheiro csv existe e prosegue com a criação dos seguintes campos
				ficheiro.write("ID;Nome do Ativo;Nome;Nome de Utilizador;Departamento;Estado;Nº de Série;Marca;Modelo;Endereço de IP;Mac Address;Memória RAM; CPU;\n");
			}
			
			ficheiro.write(linha);
			JOptionPane.showMessageDialog(this, "Ativo " + nomeAtivo + " guardado com sucesso");
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao guardar os dados.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
		
		//Limpeza de campos
		txtAtivo.setText("");
		txtserial.setText("");
		txtIp.setText("");
		txtMacAddress.setText("");
		txtRam.setText("");
		txtCpu.setText("");
		cbMarca.setSelectedIndex(0);
		cbModelo.setSelectedIndex(-1);
		cbModelo.setEnabled(false);
		cbEstado.setSelectedIndex(0);
		cbUser.setSelectedIndex(0);
		
		parentFrame.atualizarTabela(); 
	}
		  
	//Metodo para altulizar tabela apos insercao
	private void IdAtivo() {
		File ficheiro = new File(Constants.ATIVOS_CSV);
		if (!ficheiro.exists()) return;	//Começa do 0 se o ficheiro for novo
		
		//Irá verificar os IDs existentes no ficheiro, e caso não consiga irá mostrar mensagem de erro
		try (BufferedReader reader = new BufferedReader(new FileReader(ficheiro))){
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
			e.printStackTrace();
			}
	}
	
}
