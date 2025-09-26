import javax.swing.*;

public class MenuSistema {
    public static void adicionarMenu(JFrame frame) {
        JMenuBar menuBar = new JMenuBar();

        // Criar os menus principais
        JMenu menuInicio = new JMenu("Início");
        JMenu menuAtivos = new JMenu("Ativos");
        JMenu menuListagens = new JMenu("Listagens");
        JMenu menuLogs = new JMenu("Logs");  // Menu de Logs

        // Criar os itens do menu e adicionar ações
        JMenuItem itemInventario = new JMenuItem("Inventário");
        itemInventario.addActionListener(_ -> abrirJanela(frame, new Inventario()));

        JMenuItem itemAtivos = new JMenuItem("Gerir Ativos");
        itemAtivos.addActionListener(_ -> abrirJanela(frame, new Ativos()));

        JMenuItem itemMarcaModelo = new JMenuItem("Marca/Modelo");
        itemMarcaModelo.addActionListener(_ -> {
            abrirJanela(frame, new MarcaModelo());
        });

        JMenuItem itemUtilizadores = new JMenuItem("Utilizadores");
        itemUtilizadores.addActionListener(_ -> abrirJanela(frame, new Utilizadores()));

        JMenuItem itemDepartamentos = new JMenuItem("Departamentos");
        itemDepartamentos.addActionListener(_ -> abrirJanela(frame, new Departamentos()));

        // Item de Logs
        JMenuItem itemLogs = new JMenuItem("Logs");
        itemLogs.addActionListener(_ -> abrirJanelaEmSimultaneo(frame, new Logs()));

        // Adicionar os itens ao menu Listagens
        menuListagens.add(itemMarcaModelo);
        menuListagens.add(itemUtilizadores);
        menuListagens.add(itemDepartamentos);

        // Adicionar os itens ao menu Início
        menuInicio.add(itemInventario);

        // Adicionar o item de Logs ao menu Logs
        menuLogs.add(itemLogs);

        // Adicionar os itens ao menu Ativos
        menuAtivos.add(itemAtivos);

        // Adicionar os menus à barra de menus
        menuBar.add(menuInicio);
        menuBar.add(menuAtivos);
        menuBar.add(menuListagens);
        menuBar.add(menuLogs);  

        // Definir a barra de menu no JFrame
        frame.setJMenuBar(menuBar);
    }

    // Método para abrir uma nova janela e fechar a janela atual
    private static void abrirJanela(JFrame currentFrame, JFrame novaJanela) {
        if (currentFrame != null) {
            currentFrame.dispose();  // Fecha a janela atual
        }

        // Centraliza e torna a nova janela visível
        novaJanela.setLocationRelativeTo(null);  // Centraliza a janela na tela
        novaJanela.setVisible(true);  // Torna a nova janela visível
        novaJanela.toFront();  // Coloca a nova janela em primeiro plano
    }
    
    //Metodo para abrir uma nova javela em simultaneo utilizado nos logs
    private static void abrirJanelaEmSimultaneo(JFrame currentFrame, JFrame novaJanela) {
       currentFrame.toBack();
        // Centraliza e torna a nova janela visível
        novaJanela.setLocationRelativeTo(null);  // Centraliza a janela na tela
        novaJanela.setVisible(true);  // Torna a nova janela visível
        novaJanela.toFront();  // Coloca a nova janela em primeiro plano
    }
}
