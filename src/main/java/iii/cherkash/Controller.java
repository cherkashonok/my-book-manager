package iii.cherkash;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.TextArea;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.embed.swing.SwingFXUtils;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;


import java.io.File;
import java.io.IOException;

public class Controller {
    work_area area;
    PDDocument pdf;
    PDFRenderer render;
    PDFTextStripper stripper;
    int i_page, num_pages;
    boolean read_btn; // true <=> "read" mode, false <=> "sel" mode

    @FXML
    Label l_page;
    @FXML
    TextArea text_area;
    @FXML
    ImageView image_area;
    @FXML
    Button btn_change_mode;
    @FXML
    StackPane stack_pane;

    @FXML
    private void initialize() {
        pdf = null;
        render = null;
        stripper = new PDFTextStripper();
        stripper.setSortByPosition(true);
        num_pages = -1;
        i_page = 0;

        read_btn = false;
        area = new text_area();

        image_area.fitWidthProperty().bind(stack_pane.widthProperty());
        image_area.fitHeightProperty().bind(stack_pane.heightProperty());
    }

    @FXML
    public void handle_open_file(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Выберите PDF-файл");
        fc.setInitialDirectory(new File(".").getAbsoluteFile());

        File file = fc.showOpenDialog(Main.primary_stage);
        if (file == null) {
            System.out.println("Пользователь не выбрал файл");
        } else {
            try {
                if (pdf != null)
                    pdf.close();
                if (render != null)
                    render = null;

                Main.primary_stage.setTitle(file.getName());

                pdf = Loader.loadPDF(file.getAbsoluteFile());
                num_pages = pdf.getNumberOfPages();
                i_page = 1;
                l_page.setText(String.valueOf(i_page) + "/" +  num_pages);
                area.set_page();
            } catch (IOException e) {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void handle_close_file(ActionEvent event) {
        try {
            if (pdf != null) {
                Main.primary_stage.setTitle("Extended STDU Viewer");

                pdf.close();
                pdf = null;
                render = null;
                text_area.setText("");
                l_page.setText("-");
                num_pages = -1;
                image_area.setImage(null);
            }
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
            l_page.setText(String.valueOf(++i_page) + "/" +  num_pages);
            area.set_page();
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
            l_page.setText(String.valueOf(--i_page) + "/" +  num_pages);
            area.set_page();
        } catch (IOException e) {
            ++i_page;
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handle_change_mode(ActionEvent event) {
        read_btn = !read_btn;

        if (read_btn) {
            btn_change_mode.setText("read");
            area = new image_area();
        } else {
            btn_change_mode.setText("sel.");
            area = new text_area();
        }

        // если файл не открыт, то код ниже не имеет смысла
        if (pdf == null) {
            return;
        }

        try {
            area.set_page();
        } catch (IOException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    class text_area implements work_area {
        text_area() {
            image_area.setVisible(false);
            text_area.setVisible(true);
        }

        public void set_page() throws IOException {
            stripper.setStartPage(i_page);
            stripper.setEndPage(i_page);
            text_area.setText(stripper.getText(pdf));
        }
    }

    class image_area implements work_area {
        image_area() {
            image_area.setVisible(true);
            text_area.setVisible(false);
        }

        public void set_page() throws IOException {
            if (render == null)
                render = new PDFRenderer(pdf);

            java.awt.image.BufferedImage buff_image = render.renderImage(i_page-1);
            javafx.scene.image.Image img = SwingFXUtils.toFXImage(buff_image, null);
            image_area.setImage(img);
        }
    }
}

interface work_area {
    void set_page() throws IOException;
}