package com.aqu.coding.auth;

import com.aqu.coding.auth.ui.*;
import com.aqu.coding.auth.model.Role;
import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import javax.swing.*;

/** Real Swing navigation/forms smoke test, not a screenshot-only test. */
public final class EndToEndUiTest {
    private static AuthFrame frame;
    private static AuthService auth;
    private static int steps;
    private static JButton visibleButton(Container root,String text){
        for(Component c:root.getComponents()){
            if(c instanceof JButton b && b.isShowing() && b.getText()!=null&&b.getText().contains(text))return b;
            if(c instanceof Container nested){JButton found=visibleButton(nested,text);if(found!=null)return found;}
        }
        return null;
    }
    private static UiKit.Field visibleField(Container root,String label){
        for(Component c:root.getComponents()){
            if(c instanceof UiKit.Field f && f.isShowing()){
                for(Component inner:f.getComponents())if(inner instanceof JLabel l && l.getText().equals(label))return f;
            }
            if(c instanceof Container nested){UiKit.Field found=visibleField(nested,label);if(found!=null)return found;}
        }
        return null;
    }
    private static boolean hasLabel(Container root, String label){
        for(Component c:root.getComponents()){
            if(c instanceof JLabel l && l.isShowing() && label.equals(l.getText())) return true;
            if(c instanceof Container nested && hasLabel(nested,label)) return true;
        }
        return false;
    }
    private static JTable visibleTable(Container root){
        for(Component c:root.getComponents()){
            if(c instanceof JTable t&&t.isShowing())return t;
            if(c instanceof Container nested){JTable found=visibleTable(nested);if(found!=null)return found;}
        }return null;
    }
    private static JTextArea visibleArea(Container root,java.util.function.Predicate<JTextArea> test){
        for(Component c:root.getComponents()){
            if(c instanceof JTextArea a&&a.isShowing()&&test.test(a))return a;
            if(c instanceof Container nested){JTextArea found=visibleArea(nested,test);if(found!=null)return found;}
        }return null;
    }
    private static void click(String button)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            JButton target=visibleButton(frame.getContentPane(),button);
            if(target==null||!target.isEnabled())throw new AssertionError("Expected clickable button: "+button);
            target.doClick();steps++;
        });
    }
    private static void fill(String label,String value)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            UiKit.Field field=visibleField(frame.getContentPane(),label);
            if(field==null)throw new AssertionError("Missing field: "+label);
            field.input().setText(value);steps++;
        });
    }
    private static void waitFor(BooleanSupplier condition)throws Exception{
        for(int i=0;i<100;i++){
            boolean[] found=new boolean[1];
            SwingUtilities.invokeAndWait(()->found[0]=condition.getAsBoolean());
            if(found[0])return;
            Thread.sleep(90);
        }
        throw new AssertionError("Timed out waiting for navigation");
    }
    private static boolean showing(String button){return visibleButton(frame.getContentPane(),button)!=null;}
    private static void registrationFields(String id,String name,String pass,String code)throws Exception{
        fill("UNIVERSITY ID",id);fill("FULL NAME",name);
        fill("PASSWORD",pass);fill("CONFIRM PASSWORD",pass);
        if(code!=null)fill("ROLE PASSCODE",code);
    }
    private static void signIn(String id,String pass)throws Exception{
        if(!showing("Sign In"))click("Sign In");
        fill("UNIVERSITY ID",id);fill("PASSWORD",pass);click("Sign In");
        waitFor(()->showing("Sign Out"));
        if(!auth.hasSession())throw new AssertionError("No active signed-in session");
    }
    public static void main(String[]args)throws Exception{
        if(GraphicsEnvironment.isHeadless())throw new AssertionError("UI test needs a display");
        Path file=Files.createTempFile("aqu-ui-flow-",".bin");Files.delete(file);
        auth=new AuthService(new FileAccountRepository(file));
        Path learning=file.resolveSibling("learning-test-"+System.nanoTime()+".bin");
        SwingUtilities.invokeAndWait(()->{
            LearningService svc=new LearningService(auth,new FileLearningRepository(learning),new JudgeRunner());
            frame=new AuthFrame(auth,svc,new DraftStore(learning.resolveSibling("learning-test-drafts-"+System.nanoTime())));
            frame.setSize(1250,850);frame.setVisible(true);
        });
        waitFor(()->showing("Create Account"));
        // User account, no passcode.
        click("Create Account");click("Continue as User");
        SwingUtilities.invokeAndWait(()->{
            if(visibleField(frame,"OPTIONAL PASSCODE")!=null || visibleField(frame,"ROLE PASSCODE")!=null)
                throw new AssertionError("Student registration exposes a passcode field");
            steps++;
        });
        registrationFields("202601101","User Test","Password123",null);
        click("Create my account");waitFor(()->showing("Sign In"));
        if(auth.hasSession())throw new AssertionError("Registration must not automatically authenticate user");
        signIn("202601101","Password123");
        if(showing("Admin")||showing("Studio"))throw new AssertionError("User has role navigation");
        if(!showing("Problems")||!showing("Ranks")||!showing("History"))
            throw new AssertionError("Missing learning navigation");
        click("Problems");
        if(!showing("Open selected problem"))throw new AssertionError("Catalog is not available");
        SwingUtilities.invokeAndWait(()->{
            JTable t=visibleTable(frame);if(t==null||t.getRowCount()<36)throw new AssertionError("Problem catalog missing 36 challenges");
            t.setRowSelectionInterval(0,0);steps++;
        });
        click("Open selected problem");
        SwingUtilities.invokeAndWait(()->{
            if(visibleArea(frame,a->!a.isEditable() && a.getText().contains("-10^9 <= A, B <= 10^9"))==null)
                throw new AssertionError("Problem constraints not visible");
            steps++;
            JTextArea editor=visibleArea(frame,a->a.isEditable()&&a.getText().contains("public class Main"));
            if(editor==null)throw new AssertionError("Java code editor unavailable");
            editor.setText("import java.util.*; public class Main { public static void main(String[] args) { Scanner s=new Scanner(System.in); System.out.println(s.nextLong()+s.nextLong()); } }");
            steps++;
        });
        click("Run Samples");
        waitFor(()->visibleArea(frame,a->a.getText().contains("2 / 2 cases passed"))!=null);
        click("Submit");
        waitFor(()->visibleArea(frame,a->a.getText().contains("Submission saved to your history"))!=null);
        click("History");
        SwingUtilities.invokeAndWait(()->{
            JTable t=visibleTable(frame);if(t==null||t.getRowCount()!=1)throw new AssertionError("Saved submission not visible");
            steps++;
        });
        click("Ranks");
        SwingUtilities.invokeAndWait(()->{
            JTable t=visibleTable(frame);
            if(t==null || !t.getColumnName(1).equals("Student Name") || !t.getValueAt(0,1).equals("User Test"))
                throw new AssertionError("Leaderboard does not show student name");
            steps++;
        });
        click("Sign Out");waitFor(()->showing("Create Account"));
        if(auth.hasSession())throw new AssertionError("Signout did not destroy session");
        // Coach account must reject incorrect passcodes and accept correct ones.
        click("Create Account");click("Continue as Coach");
        registrationFields("202601102","Coach Test","Password123","111111");
        click("Create my account");
        waitFor(()->visibleButton(frame.getContentPane(),"Create my account").isEnabled());
        if(showing("Sign In"))throw new AssertionError("Wrong passcode advanced to sign in");
        fill("ROLE PASSCODE","676767");click("Create my account");
        waitFor(()->showing("Sign In"));
        signIn("202601102","Password123");
        if(!showing("Studio")||showing("Admin"))throw new AssertionError("Incorrect coach controls");
        click("Studio");
        if(!showing("+ New problem"))throw new AssertionError("Coach cannot create challenges");
        click("+ New problem");
        SwingUtilities.invokeAndWait(()->{
            if(!hasLabel(frame,"INPUT CONSTRAINTS  (REQUIRED)"))throw new AssertionError("Author constraints field missing");
            steps++;
        });
        click("Cancel");
        click("Sign Out");
        // Administrator account and protected admin directory.
        waitFor(()->showing("Create Account"));click("Create Account");click("Continue as Admin");
        registrationFields("202601103","Admin Test","Password123","0000");
        click("Create my account");waitFor(()->showing("Sign In"));
        signIn("202601103","Password123");
        if(!showing("Admin"))throw new AssertionError("Administrator directory unavailable");
        click("Admin");click("Sign Out");
        if(auth.hasSession())throw new AssertionError("Admin signout failure");
        try{auth.administrationDirectory();throw new AssertionError("Directory accessible after signout");}
        catch(AuthException expected){steps++;}
        SwingUtilities.invokeAndWait(()->frame.dispose());
        Files.deleteIfExists(file);Files.deleteIfExists(learning);
        System.out.println("PASS: "+steps+" real UI interactions (user, coach wrong/correct code, admin, login, navigation, signout)." );
        System.exit(0);
    }
}
