package facebook;

import facebook.gui.MainApplication;
import facebook.utils.dir_setup;

public class facebook {
    public static void main(String[] args) {
        dir_setup.setupDirectory();
        
        // Launch GUI application
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
            MainApplication app = new MainApplication();
            app.setVisible(true);
        });
    }
}