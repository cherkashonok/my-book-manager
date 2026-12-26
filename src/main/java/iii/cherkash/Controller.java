package iii.cherkash;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.TextArea;
import javafx.scene.control.Label;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.FileChooser;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

public class Controller {
    File file;
    PDDocument pdf;
    PDFTextStripper stripper;
    int i_page, num_pages;

    {
        stripper = new PDFTextStripper();
        stripper.setSortByPosition(true);
        num_pages = -1;
        i_page = 0;
    }

    @FXML
    private Label l_page;
    @FXML
    private TextArea text_area;


    @FXML
    public void handle_open_file(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Выберите PDF-файл");
        fc.setInitialDirectory(new File(".").getAbsoluteFile());

        file = fc.showOpenDialog(Main.primary_stage);
        if (file == null) {
            System.out.println("Пользователь не выбрал файл");
        } else {
            try {
                if (pdf != null) {
                    pdf.close();
                }
                Main.primary_stage.setTitle(file.getName());

                pdf = Loader.loadPDF(file.getAbsoluteFile());
                num_pages = pdf.getNumberOfPages();
                i_page = 1;
                l_page.setText(String.valueOf(i_page));
                stripper.setStartPage(i_page);
                stripper.setEndPage(i_page);
                text_area.setText(stripper.getText(pdf));

            } catch (IOException e) {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void handle_close_file(ActionEvent event) {
        try {
            Main.primary_stage.setTitle("Extended STDU Viewer");

            pdf.close();
            pdf = null;
            text_area.setText("");
            l_page.setText("-");
            num_pages = -1;
        } catch (IOException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handle_next_page(ActionEvent event) {
        // нет активного файла или верхняя граница страниц
        if (num_pages == -1 || i_page == num_pages ) {
            return;
        }

        try {
            l_page.setText(String.valueOf(++i_page));
            stripper.setStartPage(i_page);
            stripper.setEndPage(i_page);
            text_area.setText(stripper.getText(pdf));
        } catch (IOException e) {
            --i_page;
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handle_prev_page(ActionEvent event) {
        // нет активного файла или нижняя граница страниц
        if (num_pages == -1 || i_page == 1 ) {
            return;
        }

        try {
            l_page.setText(String.valueOf(--i_page));
            stripper.setStartPage(i_page);
            stripper.setEndPage(i_page);
            text_area.setText(stripper.getText(pdf));
        } catch (IOException e) {
            ++i_page;
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
