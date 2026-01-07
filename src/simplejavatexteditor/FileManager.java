package simplejavatexteditor;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * [REFACTORING 2] Extract Class:
 * Esta clase asume la responsabilidad de leer y escribir archivos
 * liberando a la UI de estas tareas (Principio SRP).
 */
public class FileManager {

    // Método para leer contenido (usado en Drag & Drop)
    public String readContent(String fileName) {
        String content = "";
        try (FileInputStream fis = new FileInputStream(new File(fileName))) {
            byte[] ba = new byte[fis.available()];
            fis.read(ba);
            content = new String(ba);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return content;
    }

    // Método para abrir archivos de texto normales
    public String openFile(File file) {
        String content = "";
        try (Scanner scan = new Scanner(new FileReader(file))) {
            StringBuilder sb = new StringBuilder();
            while (scan.hasNext()) {
                sb.append(scan.nextLine()).append("\n");
            }
            content = sb.toString();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return content;
    }

    // Método para guardar archivos
    public void saveFile(File file, String content) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write(content);
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }
}