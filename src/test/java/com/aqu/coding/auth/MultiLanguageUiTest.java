package com.aqu.coding.auth;

import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import com.aqu.coding.auth.ui.*;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;

/** Actual Swing workflow: compact layout, multi-language switching, drafts, judging and logout. */
public final class MultiLanguageUiTest {
    private static AuthFrame frame;
    private static AuthService auth;
    private static int checks;
    @SuppressWarnings("unchecked")
    private static <T extends Component> T component(Container from, Class<T> type, String name) {
        for (Component c : from.getComponents()) {
            if (type.isInstance(c) && name.equals(c.getName()) && c.isShowing()) return (T)c;
            if (c instanceof Container inner) {
                T found = component(inner,type,name);
                if (found != null) return found;
            }
        }
        return null;
    }
    private static JButton button(Container from, String text) {
        for(Component c:from.getComponents()) {
            if(c instanceof JButton b && b.isShowing() && b.getText().contains(text)) return b;
            if(c instanceof Container inner) {
                JButton found=button(inner,text); if(found!=null)return found;
            }
        }
        return null;
    }
    private static JTable visibleTable(Container from) {
        for(Component c:from.getComponents()) {
            if(c instanceof JTable table&&table.isShowing())return table;
            if(c instanceof Container inner){JTable found=visibleTable(inner);if(found!=null)return found;}
        }
        return null;
    }
    private static void step(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action); checks++;
    }
    private static void click(String contains) throws Exception {
        step(() -> {JButton found=button(frame,contains);if(found==null)throw new AssertionError("Button missing: "+contains); found.doClick();});
    }
    private static void assertJudge(String text) throws Exception {
        for (int i=0;i<140;i++) {
            final boolean[] found={false};
            SwingUtilities.invokeAndWait(()->{
                JTextArea output=component(frame,JTextArea.class,"judgeOutput");
                found[0]=output!=null&&output.getText().contains(text);
            });
            if(found[0]) {checks++;return;}
            Thread.sleep(100);
        }
        throw new AssertionError("Expected judge message: "+text);
    }
    private static void assertEditorContains(String value)throws Exception{
        step(()->{
            JTextArea editor=component(frame,JTextArea.class,"codeEditor");
            if(editor==null||!editor.getText().contains(value))throw new AssertionError("Editor lacks: "+value);
        });
    }
    public static void main(String[] args) throws Exception {
        Path temp=Files.createTempDirectory("aqu-new-ui-");
        try {
            auth=new AuthService(new FileAccountRepository(temp.resolve("accounts.bin")));
            auth.register(Role.USER,"202601567","Test Student","Password123".toCharArray(),
                "Password123".toCharArray(),new char[0],null);
            Session login=auth.signIn("202601567","Password123".toCharArray());
            LearningService service=new LearningService(auth,new FileLearningRepository(temp.resolve("learn.bin")),new JudgeRunner());
            SwingUtilities.invokeAndWait(()->{
                frame=new AuthFrame(auth,service,new DraftStore(temp.resolve("drafts")));
                frame.setSize(1350,900);frame.setVisible(true);
            });
            SwingUtilities.invokeAndWait(()->{});
            step(()->{
                try {
                    Method m=AuthFrame.class.getDeclaredMethod("showDashboard",Session.class);
                    m.setAccessible(true);m.invoke(frame,login);
                } catch(Exception ex){throw new RuntimeException(ex);}
            });
            click("Problems");
            step(()->{
                JTable t=visibleTable(frame);
                if(t==null||t.getRowCount()==0)throw new AssertionError("No problem catalog");
                t.setRowSelectionInterval(0,0);
            });
            click("Open selected problem");
            step(()->{
                JTextArea editor=component(frame,JTextArea.class,"codeEditor");
                if(editor==null||editor.getWidth()<550||editor.getHeight()<380)
                    throw new AssertionError("Editor still too small: "+(editor==null?"null":editor.getSize()));
            });
            assertEditorContains("public class Main");
            step(()->{
                JComboBox<?> langs=component(frame,JComboBox.class,"programmingLanguage");
                if(langs==null||langs.getItemCount()!=3)throw new AssertionError("Language selector missing");
                langs.setSelectedItem(ProgrammingLanguage.CPP);
            });
            assertEditorContains("#include");
            step(()->component(frame,JTextArea.class,"codeEditor").setText(
                "#include <iostream>\nint main(){long long x,y;std::cin>>x>>y;std::cout<<x+y<<'\\n';}\n"));
            click("Run Samples");assertJudge("2 / 2 cases passed");
            click("Submit");assertJudge("Submission saved to your history.");
            step(()->component(frame,JComboBox.class,"programmingLanguage").setSelectedItem(ProgrammingLanguage.PYTHON));
            assertEditorContains("def solve");
            step(()->component(frame,JTextArea.class,"codeEditor").setText("a,b=map(int,input().split())\nprint(a+b)\n"));
            click("Run Samples");assertJudge("2 / 2 cases passed");
            step(()->component(frame,JComboBox.class,"programmingLanguage").setSelectedItem(ProgrammingLanguage.CPP));
            assertEditorContains("std::cin>>x>>y");
            click("History");
            step(()->{
                JTable table=visibleTable(frame);
                if(table==null||table.getRowCount()!=1)throw new AssertionError("History must include C++ submission");
                boolean found=false;
                for(int i=0;i<table.getColumnCount();i++) if("Language".equals(table.getColumnName(i))) {
                    found=true;if(!"C++17".equals(table.getValueAt(0,i)))throw new AssertionError("Language not stored");
                }
                if(!found)throw new AssertionError("History language column missing");
            });
            click("Sign Out");
            step(()->{if(auth.hasSession())throw new AssertionError("Sign-out did not clear session");});
            SwingUtilities.invokeAndWait(frame::dispose);
            System.out.println("PASS: "+checks+" real UI checks for editor dimensions, language selection, C++ judging, Python judging, drafts, history and sign-out.");
            System.exit(0);
        } finally {
            try(var walk=Files.walk(temp)){walk.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}
        }
    }
}
