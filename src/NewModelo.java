import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class NewModelo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtModelo;
	private JComboBox<String> cbMarca;
	private MarcaModelo parentFrame; 
	private String marcaModelo;
	
	public static void main(String[] args) {

	}

	//Configurar janela, labels, textfields e botoes
	public NewModelo(MarcaModelo parent, String marca) {
		this.parentFrame = parent; 
		setAlwaysOnTop(true);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 342, 182);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblMarca = new JLabel("Marca");
		lblMarca.setBounds(10, 36, 46, 14);
		contentPane.add(lblMarca);
		
		JLabel lblModelo = new JLabel("Modelo");
		lblModelo.setBounds(10, 68, 46, 14);
		contentPane.add(lblModelo);
		
		marcaModelo=marca;
		cbMarca = new JComboBox<>();
		cbMarca.setEnabled(false);
		cbMarca.setBounds(66, 32, 196, 22);
		contentPane.add(cbMarca);
		comboBoxMarca();
		
		txtModelo = new JTextField();
		txtModelo.setBounds(66, 65, 196, 20);
		contentPane.add(txtModelo);
		txtModelo.setColumns(10);
		
		JButton btnConfModelo = new JButton("Confirmar");
		btnConfModelo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				addModeloCsv(); //Função que adiciona os modelos a ficheiro csv
			}
		});
		btnConfModelo.setBounds(48, 97, 110, 23);
		contentPane.add(btnConfModelo);
		
		JButton btnCancelModelo = new JButton("Cancelar");
		btnCancelModelo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		btnCancelModelo.setBounds(176, 97, 110, 23);
		contentPane.add(btnCancelModelo);
		
		idModelo(); //chama a função que adiciona um id à entrada
	}
	
	//Função que vai buscar os resultados de marcas para popular a respetiva combobox 
	private void comboBoxMarca() {
		try (BufferedReader reader = new BufferedReader(new FileReader(Constants.MARCA_CSV))){
			
			String linha;
			reader.readLine();
			
			while ((linha = reader.readLine()) != null) {
				String[] divide = linha.split(";");
				
				if (divide.length > 1) {
                    String marca = divide[1]; 
                    cbMarca.addItem(marca);
                }
			}
			cbMarca.setSelectedItem(marcaModelo);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar informação.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	//Função que adiciona os modelos a ficheiro csv
	private void addModeloCsv() {
		Object marca = cbMarca.getSelectedItem();
		String modelo = txtModelo.getText();
		int id = ++Constants.ULTIMO_ID;
		String linha = id + ";" + marca + ";" + modelo + "\n";
		
		//Verifica se o campo Departamento está vazio, se for o caso apresenta mensagem
		if (modelo.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Nome' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		//Tentará gravar o ficheiro, caso contrário mostra mensagem com erro
		try (FileWriter ficheiro = new FileWriter(Constants.MODELO_CSV, true)) {
			File csv = new File(Constants.MODELO_CSV);
			
			if(!csv.exists() || csv.length() == 0) {
				ficheiro.write("ID;Marca;Modelo\n");
			}
			
			ficheiro.write(linha);
			JOptionPane.showMessageDialog(this, "Modelo " + modelo + " guardado com sucesso");
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao guardar os dados.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
		
		//Limpeza de campos
		 txtModelo.setText("");
		 parentFrame.recarregarTabelaModelos(marca.toString()); 
		 dispose();
	}
	
	//Função que efetua o incremento de ID
	private void idModelo() {
		File ficheiro = new File(Constants.MODELO_CSV);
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
			JOptionPane.showMessageDialog(null, "Erro ao verificar o último ID. O ficheiro pode estar corrompido.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}