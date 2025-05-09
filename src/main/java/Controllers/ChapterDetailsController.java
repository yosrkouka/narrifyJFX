package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import models.Chapter;

public class ChapterDetailsController {

    @FXML private Text content;
    @FXML private Label tag;


    public void setChapter(Chapter chapter) {
        tag.setText(chapter.getTag());
        content.setText(chapter.getContent());
    }
}
