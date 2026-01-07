package simplejavatexteditor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.text.DefaultEditorKit;

public class UI extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    
    // [REFACTORING 2] Extract Class:
    // Instanciamos la nueva clase para manejar archivos aquí.
    private final FileManager fileManager = new FileManager();
    
    private final String[] dragDropExtensionFilter = {".txt", ".dat", ".log", ".xml", ".mf", ".html"};
    private final JTextArea textArea;
    private final JMenuBar menuBar;
    private final JComboBox<String> fontType;
    private final JComboBox<Integer> fontSize;
    private final JMenu menuFile, menuEdit, menuFind, menuAbout;
    private final JMenuItem newFile, openFile, saveFile, close, cut, copy, paste, clearFile, selectAll, quickFind, aboutMe, aboutSoftware, wordWrap;
    private final JToolBar mainToolbar;
    
    JButton newButton, openButton, saveButton, clearButton, quickButton, aboutMeButton, aboutButton, closeButton, boldButton, italicButton;
    private final Action selectAllAction;

    // Iconos
    private final ImageIcon boldIcon = new ImageIcon(UI.class.getResource("icons/bold.png"));
    private final ImageIcon italicIcon = new ImageIcon(UI.class.getResource("icons/italic.png"));
    private final ImageIcon newIcon = new ImageIcon(UI.class.getResource("icons/new.png"));
    private final ImageIcon openIcon = new ImageIcon(UI.class.getResource("icons/open.png"));
    private final ImageIcon saveIcon = new ImageIcon(UI.class.getResource("icons/save.png"));
    private final ImageIcon closeIcon = new ImageIcon(UI.class.getResource("icons/close.png"));
    private final ImageIcon clearIcon = new ImageIcon(UI.class.getResource("icons/clear.png"));
    private final ImageIcon cutIcon = new ImageIcon(UI.class.getResource("icons/cut.png"));
    private final ImageIcon copyIcon = new ImageIcon(UI.class.getResource("icons/copy.png"));
    private final ImageIcon pasteIcon = new ImageIcon(UI.class.getResource("icons/paste.png"));
    private final ImageIcon selectAllIcon = new ImageIcon(UI.class.getResource("icons/selectall.png"));
    private final ImageIcon wordwrapIcon = new ImageIcon(UI.class.getResource("icons/wordwrap.png"));
    private final ImageIcon searchIcon = new ImageIcon(UI.class.getResource("icons/search.png"));
    private final ImageIcon aboutMeIcon = new ImageIcon(UI.class.getResource("icons/about_me.png"));
    private final ImageIcon aboutIcon = new ImageIcon(UI.class.getResource("icons/about.png"));

    private SupportedKeywords kw = new SupportedKeywords();
    private HighlightText languageHighlighter = new HighlightText(Color.GRAY);
    AutoComplete autocomplete;
    private boolean hasListener = false;
    private boolean edit = false;

    public UI() {
        try {
            ImageIcon image = new ImageIcon(UI.class.getResource("icons/ste.png"));
            super.setIconImage(image.getImage());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setSize(800, 500);
        setTitle("Untitled | " + SimpleJavaTextEditor.NAME);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        textArea = new JTextArea("", 0, 0);
        textArea.setFont(new Font("Century Gothic", Font.PLAIN, 12));
        textArea.setTabSize(2);
        textArea.setLineWrap(true);
        
        // Listener de Drag & Drop (Refactorizado al final)
        new DropTarget(textArea, dropTargetListener);

        textArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                setTitle("Untitled | " + SimpleJavaTextEditor.NAME + "     [ Length: " + textArea.getText().length()
                        + "    Lines: " + (textArea.getText() + "|").split("\n").length
                        + "    Words: " + textArea.getText().trim().split("\\s+").length + " ]");
            }
            @Override
            public void keyPressed(KeyEvent ke) {
                edit = true;
                languageHighlighter.highLight(textArea, kw.getCppKeywords());
                languageHighlighter.highLight(textArea, kw.getJavaKeywords());
            }
        });

        JScrollPane scrollPane = new JScrollPane(textArea);
        textArea.setWrapStyleWord(true);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        getContentPane().setLayout(new BorderLayout());
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane);
        getContentPane().add(panel);

        // Inicialización de Menús
        menuFile = new JMenu("File");
        menuEdit = new JMenu("Edit");
        menuFind = new JMenu("Search");
        menuAbout = new JMenu("About");

        newFile = new JMenuItem("New", newIcon);
        openFile = new JMenuItem("Open", openIcon);
        saveFile = new JMenuItem("Save", saveIcon);
        close = new JMenuItem("Quit", closeIcon);
        clearFile = new JMenuItem("Clear", clearIcon);
        quickFind = new JMenuItem("Quick", searchIcon);
        aboutMe = new JMenuItem("About Me", aboutMeIcon);
        aboutSoftware = new JMenuItem("About Software", aboutIcon);

        menuBar = new JMenuBar();
        menuBar.add(menuFile);
        menuBar.add(menuEdit);
        menuBar.add(menuFind);
        menuBar.add(menuAbout);
        this.setJMenuBar(menuBar);

        selectAllAction = new SelectAllAction("Select All", clearIcon, "Select all text", KeyEvent.VK_A, textArea);

        // Configuración de items del menú
        newFile.addActionListener(this);
        newFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_MASK));
        menuFile.add(newFile);

        openFile.addActionListener(this);
        openFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_MASK));
        menuFile.add(openFile);

        saveFile.addActionListener(this);
        saveFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_MASK));
        menuFile.add(saveFile);

        close.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_MASK));
        close.addActionListener(this);
        menuFile.add(close);

        selectAll = new JMenuItem(selectAllAction);
        selectAll.setText("Select All");
        selectAll.setIcon(selectAllIcon);
        selectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_MASK));
        menuEdit.add(selectAll);

        clearFile.addActionListener(this);
        clearFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_MASK));
        menuEdit.add(clearFile);
        
        cut = new JMenuItem(new DefaultEditorKit.CutAction());
        cut.setText("Cut");
        cut.setIcon(cutIcon);
        cut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_MASK));
        menuEdit.add(cut);

        wordWrap = new JMenuItem("Word Wrap", wordwrapIcon);
        wordWrap.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_MASK));
        menuEdit.add(wordWrap);
        wordWrap.addActionListener(ev -> textArea.setLineWrap(!textArea.getLineWrap()));

        copy = new JMenuItem(new DefaultEditorKit.CopyAction());
        copy.setText("Copy");
        copy.setIcon(copyIcon);
        copy.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_MASK));
        menuEdit.add(copy);

        paste = new JMenuItem(new DefaultEditorKit.PasteAction());
        paste.setText("Paste");
        paste.setIcon(pasteIcon);
        paste.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_MASK));
        menuEdit.add(paste);

        quickFind.addActionListener(this);
        quickFind.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_MASK));
        menuFind.add(quickFind);

        aboutMe.addActionListener(this);
        aboutMe.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        menuAbout.add(aboutMe);

        aboutSoftware.addActionListener(this);
        aboutSoftware.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0));
        menuAbout.add(aboutSoftware);

        // Toolbar
        mainToolbar = new JToolBar();
        this.add(mainToolbar, BorderLayout.NORTH);
        
        newButton = new JButton(newIcon); newButton.addActionListener(this); mainToolbar.add(newButton);
        openButton = new JButton(openIcon); openButton.addActionListener(this); mainToolbar.add(openButton);
        saveButton = new JButton(saveIcon); saveButton.addActionListener(this); mainToolbar.add(saveButton);
        clearButton = new JButton(clearIcon); clearButton.addActionListener(this); mainToolbar.add(clearButton);
        quickButton = new JButton(searchIcon); quickButton.addActionListener(this); mainToolbar.add(quickButton);
        aboutMeButton = new JButton(aboutMeIcon); aboutMeButton.addActionListener(this); mainToolbar.add(aboutMeButton);
        aboutButton = new JButton(aboutIcon); aboutButton.addActionListener(this); mainToolbar.add(aboutButton);
        closeButton = new JButton(closeIcon); closeButton.addActionListener(this); mainToolbar.add(closeButton);
        boldButton = new JButton(boldIcon); boldButton.addActionListener(this); mainToolbar.add(boldButton);
        italicButton = new JButton(italicIcon); italicButton.addActionListener(this); mainToolbar.add(italicButton);

        // Configuración de fuentes
        fontType = new JComboBox<>(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        fontType.setMaximumSize(new Dimension(170, 30));
        mainToolbar.add(fontType);
        
        fontType.addActionListener(ev -> {
            String p = fontType.getSelectedItem().toString();
            int s = textArea.getFont().getSize();
            textArea.setFont(new Font(p, Font.PLAIN, s));
        });

        fontSize = new JComboBox<>();
        for (int i = 5; i <= 100; i++) fontSize.addItem(i);
        fontSize.setMaximumSize(new Dimension(70, 30));
        mainToolbar.add(fontSize);

        fontSize.addActionListener(ev -> {
            int sizeOfFont = Integer.parseInt(fontSize.getSelectedItem().toString());
            String fontFamily = textArea.getFont().getFamily();
            textArea.setFont(new Font(fontFamily, Font.PLAIN, sizeOfFont));
        });
    }

    @Override
    protected void processWindowEvent(WindowEvent e) {
        if (e.getID() == WindowEvent.WINDOW_CLOSING) {
            performExitCheck();
        }
    }

    // Método auxiliar para salida
    private void performExitCheck() {
        if (edit) {
            Object[] options = {"Save and exit", "No Save and exit", "Return"};
            int userSelection = JOptionPane.showOptionDialog(this, "Do you want to save the file ?", "Question",
                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
            
            if (userSelection == 0) {
                saveFile();
                this.dispose();
            } else if (userSelection == 1) {
                this.dispose();
            }
        } else {
            System.exit(0);
        }
    }

    // [REFACTORING 1] Extract Method: actionPerformed simplificado
    // Ya no contiene lógica gigante, sino que llama a métodos específicos.
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == close || source == closeButton) {
            performExitCheck();
        
        // AQUÍ SE LLAMA AL MÉTODO EXTRAÍDO DEL PUNTO 1
        } else if (source == newFile || source == newButton) {
            performNewFileAction();
        
        } else if (source == openFile || source == openButton) {
            openFile();
        
        } else if (source == saveFile || source == saveButton) {
            saveFile();
        
        // AQUÍ SE LLAMA AL MÉTODO EXTRAÍDO DEL PUNTO 3
        } else if (source == clearFile || source == clearButton) {
            clearEditorContent();
        
        } else if (source == quickFind || source == quickButton) {
            new Find(textArea);
        } else if (source == aboutMe || source == aboutMeButton) {
            new About(this).me();
        } else if (source == aboutSoftware || source == aboutButton) {
            new About(this).software();
        } else if (source == boldButton) {
            if (textArea.getFont().getStyle() == Font.BOLD) textArea.setFont(textArea.getFont().deriveFont(Font.PLAIN));
            else textArea.setFont(textArea.getFont().deriveFont(Font.BOLD));
        } else if (source == italicButton) {
            if (textArea.getFont().getStyle() == Font.ITALIC) textArea.setFont(textArea.getFont().deriveFont(Font.PLAIN));
            else textArea.setFont(textArea.getFont().deriveFont(Font.ITALIC));
        }
    }

    // [REFACTORING 1] Implementación del Método Extraído
    // Toda la lógica de "Nuevo Archivo" se movió aquí.
    private void performNewFileAction() {
        if (edit) {
            Object[] options = {"Save", "No Save", "Return"};
            // Nota: 'userSelection' reemplaza a la variable 'n' de tu ejemplo para mayor claridad
            int userSelection = JOptionPane.showOptionDialog(this, "Do you want to save the file first?", "Question",
                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[2]);
            if (userSelection == 0) {
                saveFile();
                edit = false;
            } else if (userSelection == 1) {
                edit = false;
                FEdit.clear(textArea);
            }
        } else {
            FEdit.clear(textArea);
        }
    }

    // [REFACTORING 3] Rename Method / Extract
    // Lógica de limpieza encapsulada con un nombre descriptivo.
    public void clearEditorContent() {
        Object[] options = {"Yes", "No"};
        int userSelection = JOptionPane.showOptionDialog(this, "Are you sure to clear the text Area ?", "Question",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        if (userSelection == 0) {
            FEdit.clear(textArea);
        }
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        if (!textArea.getText().equals("")) {
            saveFile();
        }
        int option = chooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            try {
                File selected = chooser.getSelectedFile();
                setTitle(selected.getName() + " | " + SimpleJavaTextEditor.NAME);
                
                // [REFACTORING 2] Uso de FileManager
                String content = fileManager.openFile(selected);
                
                FEdit.clear(textArea);
                textArea.setText(content);
                enableAutoComplete(selected);
            } catch (Exception ex) {
                System.err.println(ex.getMessage());
            }
        }
    }

    // [REFACTORING 2] Modificación de saveFile para usar FileManager
    private void saveFile() {
        JFileChooser fileChoose = new JFileChooser();
        int option = fileChoose.showSaveDialog(this);

        if (option == JFileChooser.APPROVE_OPTION) {
            File selected = fileChoose.getSelectedFile();
            setTitle(selected.getName() + " | " + SimpleJavaTextEditor.NAME);
            
            // [REFACTORING 2] Delegación a FileManager
            // Ya no hay FileWriter aquí, se movió a la otra clase.
            fileManager.saveFile(selected, textArea.getText());
            
            enableAutoComplete(selected);
            edit = false;
        }
    }

    public void enableAutoComplete(File file) {
        if (hasListener) {
            textArea.getDocument().removeDocumentListener(autocomplete);
            hasListener = false;
        }
        // (Lógica de autocompletado omitida para brevedad, mantener igual)
        ArrayList<String> arrayList;
        String[] list = kw.getSupportedLanguages();
        for (int i = 0; i < list.length; i++) {
            if (file.getName().endsWith(list[i])) {
                if(i==0) {
                    String[] jk = kw.getJavaKeywords();
                    arrayList = kw.setKeywords(jk);
                    autocomplete = new AutoComplete(this, arrayList);
                    textArea.getDocument().addDocumentListener(autocomplete);
                    hasListener = true;
                } else if (i==1) {
                    String[] ck = kw.getCppKeywords();
                    arrayList = kw.setKeywords(ck);
                    autocomplete = new AutoComplete(this, arrayList);
                    textArea.getDocument().addDocumentListener(autocomplete);
                    hasListener = true;
                }
            }
        }
    }

    class SelectAllAction extends AbstractAction {
        private static final long serialVersionUID = 1L;
        public SelectAllAction(String text, ImageIcon icon, String desc, Integer mnemonic, final JTextArea textArea) {
            super(text, icon);
            putValue(SHORT_DESCRIPTION, desc);
            putValue(MNEMONIC_KEY, mnemonic);
        }
        public void actionPerformed(ActionEvent e) {
            textArea.selectAll();
        }
    }

    DropTargetListener dropTargetListener = new DropTargetListener() {
        @Override
        public void drop(DropTargetDropEvent e) {
            if (edit) {
                 int n = JOptionPane.showConfirmDialog(UI.this, "Save file first?", "Question", JOptionPane.YES_NO_CANCEL_OPTION);
                 if (n == JOptionPane.YES_OPTION) {
                     UI.this.saveFile();
                     edit = false;
                 } else if (n == JOptionPane.NO_OPTION) {
                     edit = false;
                     FEdit.clear(textArea);
                 } else {
                     e.rejectDrop();
                     return;
                 }
            }
            try {
                Transferable tr = e.getTransferable();
                DataFlavor[] flavors = tr.getTransferDataFlavors();
                for (DataFlavor flavor : flavors) {
                    if (flavor.isFlavorJavaFileListType()) {
                        e.acceptDrop(e.getDropAction());
                        String fileName = tr.getTransferData(flavor).toString().replace("[", "").replace("]", "");
                        
                        boolean extensionAllowed = false;
                        for (String s : dragDropExtensionFilter) {
                            if (fileName.endsWith(s)) {
                                extensionAllowed = true;
                                break;
                            }
                        }
                        if (!extensionAllowed) {
                            JOptionPane.showMessageDialog(UI.this, "File type not allowed", "Error", JOptionPane.ERROR_MESSAGE);
                        } else {
                            // [REFACTORING 2] Uso de FileManager en Drag & Drop
                            String content = fileManager.readContent(fileName);
                            textArea.setText(content);
                        }
                        e.dropComplete(true);
                        return;
                    }
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
            e.rejectDrop();
        }
        public void dragEnter(DropTargetDragEvent e) {}
        public void dragExit(DropTargetEvent e) {}
        public void dragOver(DropTargetDragEvent e) {}
        public void dropActionChanged(DropTargetDragEvent e) {}
    };
}