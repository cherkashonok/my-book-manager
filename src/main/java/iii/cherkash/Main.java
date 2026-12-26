package iii.cherkash;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.sql.*;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.Loader;
import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Main extends Application {
    static final String DB_URL = "jdbc:postgresql://127.0.0.1:5432/java_test";
    static final String USER = "postgres";
    static final String PASS = "postgres";
    static final boolean TEST = true;
    static Stage primary_stage;

    public static void main(String[] args) throws RuntimeException {
        if (TEST) {
//            read_pdf();
//            read_pdf_image();
//            read_pdf_text();
//            connect_bd();
        }

        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        primary_stage = stage;
        Scene scene = FXMLLoader.load(getClass().getResource("/UI.fxml"));

        stage.setTitle("Extended STDU Viewer");
        stage.setScene(scene);

        stage.show();
    }

    public static void connect_bd() throws RuntimeException {
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("JDBC driver for postgresql found");

            Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("Connected to database successfully");

            Statement s = c.createStatement();
            ResultSet rs = s.executeQuery("select * from books");
            System.out.println("Books:");
            while (rs.next()) {
                int book_id = rs.getInt("book_id");
                String book_name = rs.getString("book_name");
                String isbn = rs.getString("isbn");
                String author = rs.getString("author");

                System.out.println("book_id: " + book_id);
                System.out.println("book_name: " + book_name);
                System.out.println("isbn: " + isbn);
                System.out.println("author: " + author);
                System.out.println();
            }

            rs.close();
            s.close();
            c.close();
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC driver for postgresql not found");
            System.out.println(e.getMessage());
            e.printStackTrace();
            throw new RuntimeException();
        } catch (SQLException e) {
            System.out.println("Connection failed");
            System.out.println(e.getMessage());
            e.printStackTrace();
            throw new RuntimeException();
        }
    }

    // универсальный алгоритм чтения pdf файлов
    public static void read_pdf() {

    }

    // читаем файл изображениями
    public static void read_pdf_image()  {
        File f = new File("./src/main/resources/test.pdf");
        try (PDDocument pdf = Loader.loadPDF(f.getAbsoluteFile())) {
            PDFRenderer renderer = new PDFRenderer(pdf);

            for (int i=0; i<pdf.getNumberOfPages(); i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, 300, ImageType.GRAY);
                ImageIO.write(image, "png", new File("./src/main/resources/png-"+i+".png"));
            }
        } catch(IOException e) {
            System.out.println("Error while reading PDF");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    // читаем файл текстом
    public static void read_pdf_text() {
        File f = new File("./src/main/resources/test.pdf");
        try (PDDocument pdf = Loader.loadPDF(f.getAbsoluteFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            stripper.setStartPage(1); // включительно
            stripper.setEndPage(pdf.getNumberOfPages()); // включительно

            String text = stripper.getText(pdf);
            System.out.println(text);
        } catch(IOException e) {
            System.out.println("Error while reading PDF");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}