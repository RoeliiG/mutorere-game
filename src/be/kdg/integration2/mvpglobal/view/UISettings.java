package be.kdg.integration2.mvpglobal.view;

import javafx.stage.Screen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class UISettings {

    private final int resX;
    private final int resY;
    private final int insetsMargin;
    public static final char FILE_SEPARATOR = System.getProperties().getProperty("file.separator").charAt(0);
    private final String ApplicationName;
    private final String homeDir;
    private final String defaultCss = "themes02.css";
    private final Path  blackPiece =Paths.get("resources"+FILE_SEPARATOR+"images"+FILE_SEPARATOR+"BlackPiece.png");
    private final Path whitePiece = Paths.get("resources"+FILE_SEPARATOR+"images"+FILE_SEPARATOR+"WhitePiece.png");
    private Path styleSheetPath = Paths.get("resources"+FILE_SEPARATOR+"stylesheets"+FILE_SEPARATOR+"mainTheme.css");
    private final Path AboutImagePath = Paths.get("resources"+FILE_SEPARATOR+"images"+FILE_SEPARATOR+"StartScreenImage.png");
    private final Path applicationIconPath = Paths.get("resources"+FILE_SEPARATOR+"images"+FILE_SEPARATOR+"ApplicationIcon.png");
    private final Path startScreenImagePath = Paths.get("resources"+FILE_SEPARATOR+"images"+FILE_SEPARATOR+"StartScreenImage.png");
    private final Path infoTextPath = Paths.get("resources"+FILE_SEPARATOR+"other"+FILE_SEPARATOR+"Rules.txt");

    //Sounds
    private final Path backgroundMusicPath = Paths.get("resources"+FILE_SEPARATOR+"sounds"+FILE_SEPARATOR+"backgroundSound.mp3");
    private final Path pieceClickSoundPath = Paths.get("resources"+FILE_SEPARATOR+"sounds"+FILE_SEPARATOR+"pieceClick.mp3");
    private final Path winningGameOverPath = Paths.get("resources"+FILE_SEPARATOR+"sounds"+FILE_SEPARATOR+"winningGameOver.wav");
    private final Path losingGameOverPath = Paths.get("resources"+FILE_SEPARATOR+"sounds"+FILE_SEPARATOR+"losingGameOver.wav");
    private final Path alertPath = Paths.get("resources"+FILE_SEPARATOR+"sounds"+FILE_SEPARATOR+"alert.mp3");


    public UISettings() {
        this.resX= (int) Screen.getPrimary().getVisualBounds().getWidth();
        this.resY = (int) Screen.getPrimary().getVisualBounds().getHeight();
        this.insetsMargin = this.getLowestRes()/100;
        this.homeDir = System.getProperties().getProperty("user.dir");
        this.ApplicationName = "MVP";
    }

    public int getResX () {return this.resX;}

    public int getResY () {return this.resY;}

    public int getInsetsMargin () {return this.insetsMargin;}

    public int getLowestRes () {return (resX>resY?resX:resY);}

    public boolean styleSheetAvailable (){return Files.exists(styleSheetPath);}


    public boolean soundAvailable() {
        return Files.exists(getPieceClickSoundPath()) &&
                Files.exists(getBackgroundMusicPath()) &&
                Files.exists(getLosingGameOverPath()) &&
                Files.exists(getAlertPath()) &&
                Files.exists(getWinningGameOverPath());
    }


    public Path getStyleSheetPath () {return this.styleSheetPath;}

        public void setStyleSheetPath (Path styleSheetPath) {this.styleSheetPath = styleSheetPath;}

    public String getHomeDir () {return this.homeDir;}

    public Path getApplicationIconPath () {return this.applicationIconPath;}

    public Path getStartScreenImagePath () {return this.startScreenImagePath;}

    public Path getAboutImagePath () {return this.AboutImagePath;}

    public Path getInfoTextPath () {return this.infoTextPath;}

    public String getApplicationName () {return this.ApplicationName;}

    public Path getBlackPiece() {
        return blackPiece;
    }

    public Path getWhitePiece() {
        return whitePiece;
    }

    public Path getBackgroundMusicPath() {
        return backgroundMusicPath;
    }

    public Path getAlertPath() {
        return alertPath;
    }

    public Path getPieceClickSoundPath() {
        return pieceClickSoundPath;
    }

    public Path getWinningGameOverPath() {
        return winningGameOverPath;
    }

    public Path getLosingGameOverPath() {
        return losingGameOverPath;
    }


}
