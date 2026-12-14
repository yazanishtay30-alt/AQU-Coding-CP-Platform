package com.aqu.coding.auth;

import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import com.aqu.coding.auth.ui.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.lang.reflect.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Captures real Swing UI for visual review, with fabricated test accounts. */
public class VisualSnapshotTest {
    private static AuthFrame frame;
    private static JButton button(Container root,String text){
        for(Component c:root.getComponents()){
            if(c instanceof JButton b&&b.isShowing()&&b.getText().contains(text))return b;
            if(c instanceof Container nested){JButton found=button(nested,text);if(found!=null)return found;}
        }return null;
    }
    private static JTable firstTable(Container root){
        for(Component c:root.getComponents()){
            if(c instanceof JTable t&&t.isShowing())return t;
            if(c instanceof Container nested){JTable found=firstTable(nested);if(found!=null)return found;}
        }return null;
    }
    private static void click(String label) throws Exception {
        SwingUtilities.invokeAndWait(()->{JButton b=button(frame,label);if(b==null)throw new AssertionError("Missing: "+label);b.doClick();});
    }
    private static void capture(String file)throws Exception {
        Thread.sleep(350);
        SwingUtilities.invokeAndWait(()->{});
        Rectangle r=frame.getBounds();BufferedImage im=new Robot().createScreenCapture(r);
        ImageIO.write(im,"png",Path.of(file).toFile());
    }
    public static void main(String[]args)throws Exception{
        Path tmp=Files.createTempDirectory("aqu-ui-screens-");
        try{
            AuthService auth=new AuthService(new FileAccountRepository(tmp.resolve("users.bin")));
            auth.register(Role.ADMINISTRATOR,"202610101","Demo Administrator","Example123".toCharArray(),
                    "Example123".toCharArray(),"0000".toCharArray(),null);
            Session session=auth.signIn("202610101","Example123".toCharArray());
            LearningService service=new LearningService(auth,new FileLearningRepository(tmp.resolve("learn.bin")),new JudgeRunner());
            SwingUtilities.invokeAndWait(()->{
                frame=new AuthFrame(auth,service,new DraftStore(tmp.resolve("drafts")));
                frame.setSize(1350,900);frame.setLocation(120,55);frame.setVisible(true);
            });
            // The AuthFrame constructor schedules its welcome screen with invokeLater; let that run first.
            SwingUtilities.invokeAndWait(()->{});
            SwingUtilities.invokeAndWait(()->{
                try{
                    Method dashboard=AuthFrame.class.getDeclaredMethod("showDashboard",Session.class);dashboard.setAccessible(true);
                    dashboard.invoke(frame,session);
                }catch(Exception ex){throw new RuntimeException(ex);}
            });
            Path screenshots=Path.of(args.length>0?args[0]:"screenshots");Files.createDirectories(screenshots);
            capture(screenshots.resolve("coding-dashboard.png").toString());
            click("Problems");capture(screenshots.resolve("problem-library.png").toString());
            SwingUtilities.invokeAndWait(()->{
                JTable t=firstTable(frame);if(t==null||t.getRowCount()==0)throw new AssertionError("Problem table is empty");
                t.setRowSelectionInterval(0,0);
            });
            click("Open selected problem");capture(screenshots.resolve("code-editor.png").toString());
            click("Studio");capture(screenshots.resolve("coach-studio.png").toString());
            click("+ New problem");capture(screenshots.resolve("problem-authoring.png").toString());
            click("Admin");capture(screenshots.resolve("account-directory.png").toString());
            SwingUtilities.invokeAndWait(frame::dispose);
            System.out.println("PASS: 6 live Swing screens captured.");
        }finally{
            try(var walk=Files.walk(tmp)){walk.sorted(java.util.Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}
        }
    }
}
