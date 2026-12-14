package com.aqu.coding.auth;

import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import com.aqu.coding.auth.media.ImageTools;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;
import javax.imageio.ImageIO;

/** Self-contained smoke/integration tests; run with JDK (no external test framework). */
public final class AuthServiceTest {
    private static int completed;
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);completed++;}
    private static void rejects(Runnable runnable,String message){
        try{runnable.run();throw new AssertionError("Expected failure: "+message);}
        catch(AuthException|StorageException expected){completed++;}
    }
    public static void main(String[] args)throws Exception{
        Path temp=Files.createTempDirectory("aqu-auth-test-");
        try{
            Path data=temp.resolve("accounts.bin");
            AuthService app=new AuthService(new FileAccountRepository(data));
            check(!app.hasSession(),"no session at startup");
            // 1: Standard account without any passcode.
            UserAccount student=app.register(Role.USER,"202600001","Student Example","Example123".toCharArray(),
                    "Example123".toCharArray(),new char[0],null);
            check(student.role()==Role.USER,"correct student role");
            check(student.profileImage()==null,"optional photo is null");
            // 2: Coach correct passcode.
            UserAccount coach=app.register(Role.COACH,"202600002","Coach Example","Example123".toCharArray(),
                    "Example123".toCharArray(),"676767".toCharArray(),null);
            check(coach.role()==Role.COACH,"coach role");
            // 3: Coach wrong code.
            rejects(()->app.register(Role.COACH,"202600003","Wrong Code","Example123".toCharArray(),
                    "Example123".toCharArray(),"232323".toCharArray(),null),"reject coach passcode");
            rejects(()->app.register(Role.COACH,"202600003","Wrong Code","Example123".toCharArray(),
                    "Example123".toCharArray(),new char[0],null),"reject missing coach passcode on submit");
            // 4: Administrator correct code.
            UserAccount admin=app.register(Role.ADMINISTRATOR,"202600004","Admin Example","Example123".toCharArray(),
                    "Example123".toCharArray(),"0000".toCharArray(),null);
            check(admin.role()==Role.ADMINISTRATOR,"administrator role");
            rejects(()->app.register(Role.ADMINISTRATOR,"202600010","Wrong Admin","Example123".toCharArray(),
                    "Example123".toCharArray(),"676767".toCharArray(),null),"coach code cannot create admin");
            // 5: Wrong University ID.
            rejects(()->app.signIn("202699999","Example123".toCharArray()),"unknown ID");
            // 6: Wrong password.
            rejects(()->app.signIn("202600001","Wrong999".toCharArray()),"bad password");
            // 7: Sign in and check session.
            Session s=app.signIn("202600001","Example123".toCharArray());
            check(app.hasSession(),"session created");check(app.isActive(s),"session exact token");
            check(app.requireUser().role()==Role.USER,"student authenticated");
            rejects(()->app.requireRole(Role.COACH),"student cannot open coach");
            rejects(()->app.requireRole(Role.ADMINISTRATOR),"student cannot open admin");
            rejects(app::administrationDirectory,"student cannot see admin directory");
            // 8: Sign out.
            app.signOut();check(!app.hasSession(),"session cleared");
            // 9: All protected functionality is blocked after sign-out.
            rejects(app::requireUser,"require user after logout");
            rejects(()->app.requireRole(Role.ADMINISTRATOR),"require role after logout");
            rejects(app::administrationDirectory,"admin directory after logout");
            rejects(()->app.changePassword("Example123".toCharArray(),"NewPassword123".toCharArray(),"NewPassword123".toCharArray()),"password update after logout");
            rejects(()->app.changeProfilePicture(new byte[]{1,2,3}),"photo after logout");
            check(!app.isActive(s),"old session invalidated");
            // 10: Upload, update, and persistent image.
            BufferedImage sample=new BufferedImage(700,500,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=sample.createGraphics();g.setColor(Color.MAGENTA);g.fillRect(0,0,700,500);g.dispose();
            byte[] profile=ImageTools.normalized(sample);
            check(profile.length>0&&profile.length<1_000_000,"photo normalized");
            Path upload=temp.resolve("sample.png");
            ImageIO.write(sample,"png",upload.toFile());
            byte[] imported=ImageTools.fromFile(upload);
            check(ImageTools.decode(imported).getWidth()<=512,"upload resized before persistence");
            app.signIn("202600002","Example123".toCharArray());
            app.requireRole(Role.COACH);
            app.changeProfilePicture(profile);
            check(app.requireUser().profileImage().length==profile.length,"photo updated");
            rejects(()->app.changeProfilePicture(new byte[]{1,2,3}),"invalid image bytes rejected");
            app.changeProfilePicture(null);check(app.requireUser().profileImage()==null,"photo removed");
            app.changeProfilePicture(profile);
            rejects(()->app.changePassword("Wrong999".toCharArray(),"Another123".toCharArray(),"Another123".toCharArray()),"old password required");
            app.changePassword("Example123".toCharArray(),"Updated123".toCharArray(),"Updated123".toCharArray());
            app.signOut();rejects(()->app.signIn("202600002","Example123".toCharArray()),"old password invalidated");
            app.signIn("202600002","Updated123".toCharArray());check(app.requireUser().role()==Role.COACH,"new password works");
            app.signOut();
            // Admin privileged directory.
            app.signIn("202600004","Example123".toCharArray());
            check(app.administrationDirectory().size()==3,"admin sees 3 accounts");app.signOut();
            rejects(()->app.register(Role.USER,"202600001","Another Name","Example123".toCharArray(),
                    "Example123".toCharArray(),new char[0],null),"duplicate University ID rejected");
            rejects(()->app.register(Role.USER,"202600005","Invalid Name","short".toCharArray(),
                    "short".toCharArray(),new char[0],null),"weak password rejected");
            rejects(()->app.register(Role.USER,"202600005","Invalid Name","Example123".toCharArray(),
                    "Different123".toCharArray(),new char[0],null),"nonmatching passwords");
            rejects(()->app.register(Role.USER,"202600005","Invalid Name","Example123".toCharArray(),
                    "Example123".toCharArray(),"0000".toCharArray(),null),"user cannot pass an admin code");
            rejects(()->app.register(Role.USER,"x","Invalid Name","Example123".toCharArray(),
                    "Example123".toCharArray(),new char[0],null),"invalid ID format");
            rejects(()->app.register(Role.USER,"202600005","Single","Example123".toCharArray(),
                    "Example123".toCharArray(),new char[0],null),"invalid full name");
            // Persistence across independent service/repository instances.
            AuthService restored=new AuthService(new FileAccountRepository(data));
            check(!restored.hasSession(),"sessions are never persisted");
            restored.signIn("202600002","Updated123".toCharArray());
            check(Arrays.equals(restored.requireUser().profileImage(),profile),"photo persists after reload");
            restored.signOut();
            // Concurrent enrollment is serialized and cannot produce duplicate IDs.
            java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(2);
            java.util.List<java.util.concurrent.Future<?>> attempts=new java.util.ArrayList<>();
            for(int n=0;n<2;n++)attempts.add(pool.submit(()->{
                try { restored.register(Role.USER,"202688888","Parallel Student","Example123".toCharArray(),
                        "Example123".toCharArray(),new char[0],null); }
                catch(AuthException expected) { }
                catch(StorageException expected) { }
            }));
            for(var future:attempts)future.get();
            pool.shutdown();
            check(new FileAccountRepository(data).all().size()==4,"concurrent duplicate registration stores exactly one account");
            // Invalid stored files fail closed, don't silently replace data.
            Path corrupted=temp.resolve("corrupt.bin");Files.write(corrupted,new byte[]{42,4,9});
            rejects(()->new FileAccountRepository(corrupted),"fail closed on database corruption");
            System.out.println("PASS: "+completed+" authentication, authorization, image and persistence checks.");
        }finally{try(var walk=Files.walk(temp)){walk.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(IOException ignored){}});}}
    }
}
