package com.aqu.coding.auth;

import com.aqu.coding.auth.ui.CameraDialog;
import com.aqu.coding.auth.media.CameraProvider;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.swing.*;

/** GUI-level camera modal test using a fake camera; requires a desktop or Xvfb. */
public final class CameraWorkflowTest {
    private static final class FakeCamera implements CameraProvider {
        final AtomicInteger opened=new AtomicInteger();
        final AtomicInteger closed=new AtomicInteger();
        @Override public java.util.List<Device> devices(){return java.util.List.of(new Device("Fake Camera","fake","fake"));}
        @Override public void start(Device d, Consumer<BufferedImage> receive){
            opened.incrementAndGet();
            BufferedImage frame=new BufferedImage(320,200,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=frame.createGraphics();g.setColor(Color.MAGENTA);g.fillRect(0,0,320,200);g.dispose();
            receive.accept(frame);
        }
        @Override public void stop(){closed.incrementAndGet();}
    }
    private static JButton find(Container root,String label){
        for(Component c:root.getComponents()){
            if(c instanceof JButton b&&b.getText().equals(label))return b;
            if(c instanceof Container nested){JButton match=find(nested,label);if(match!=null)return match;}
        }
        return null;
    }
    private static void click(CameraDialog dialog,String label)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            JButton b=find(dialog.getContentPane(),label);
            if(b==null||!b.isEnabled())throw new AssertionError("Button unavailable: "+label);
            b.doClick();
        });
    }
    private static void waitFor(java.util.function.BooleanSupplier condition)throws InterruptedException{
        for(int i=0;i<70;i++) {if(condition.getAsBoolean())return;Thread.sleep(50);}
        throw new AssertionError("UI operation timed out");
    }
    public static void main(String[] args)throws Exception{
        if(GraphicsEnvironment.isHeadless())throw new AssertionError("GUI test needs a display (use xvfb-run)");
        FakeCamera camera=new FakeCamera();
        CameraDialog[] active=new CameraDialog[1];
        SwingUtilities.invokeAndWait(()->active[0]=new CameraDialog(null,camera));
        CameraDialog dialog=active[0];
        SwingUtilities.invokeLater(()->dialog.setVisible(true));
        waitFor(()->camera.opened.get()>=1 && find(dialog.getContentPane(),"Capture photo").isEnabled());
        click(dialog,"Capture photo");
        if(!find(dialog.getContentPane(),"Use this photo").isEnabled())throw new AssertionError("Confirm not enabled");
        click(dialog,"Retake");
        waitFor(()->camera.opened.get()>=2 && find(dialog.getContentPane(),"Capture photo").isEnabled());
        click(dialog,"Capture photo");click(dialog,"Use this photo");
        waitFor(()->!dialog.isDisplayable());
        if(dialog.chosenPhoto()==null||dialog.chosenPhoto().length<50)throw new AssertionError("No captured photo");
        if(camera.closed.get()<2)throw new AssertionError("Camera resources were not released");
        System.out.println("PASS: camera live-preview, capture, retake, confirm, cleanup.");
        System.exit(0);
    }
}
