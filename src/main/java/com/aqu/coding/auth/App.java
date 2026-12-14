package com.aqu.coding.auth;

import com.aqu.coding.auth.config.AuthConfig;
import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.service.AuthService;
import com.aqu.coding.auth.storage.FileAccountRepository;
import com.aqu.coding.auth.ui.AuthFrame;
import com.aqu.coding.auth.ui.Theme;
import javax.swing.*;
import java.awt.*;

public final class App {
    private App() { }
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("AQU Coding requires a desktop graphical environment.");System.exit(2);
        }
        Thread.setDefaultUncaughtExceptionHandler((thread, ex) -> {
            System.err.println("Unexpected application error in " + thread.getName());ex.printStackTrace(System.err);
        });
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                UIManager.put("OptionPane.background", Theme.BG);
                UIManager.put("Panel.background", Theme.BG);
                UIManager.put("OptionPane.messageForeground", Theme.INK);
                AuthService service = new AuthService(new FileAccountRepository(AuthConfig.DATABASE_PATH));
                LearningService learning = new LearningService(service,
                        new FileLearningRepository(AuthConfig.LEARNING_DATABASE_PATH), new JudgeRunner());
                AuthFrame frame = new AuthFrame(service,learning,new DraftStore(AuthConfig.DRAFT_DIRECTORY));
                frame.setVisible(true);
            } catch(Exception ex) {
                ex.printStackTrace(System.err);
                JOptionPane.showMessageDialog(null,"Unable to start AQU Coding:\n"+ex.getMessage(),
                        "Startup error",JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
