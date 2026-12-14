package com.aqu.coding.auth.learning;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Objects;

/** Per-university-ID Java drafts, stored in the current OS user's private application folder. */
public final class DraftStore {
    private final Path directory;
    public DraftStore(Path directory) { this.directory=Objects.requireNonNull(directory).toAbsolutePath(); }
    private Path file(String studentId,String problemId,ProgrammingLanguage language){
        if(studentId==null||!studentId.matches("[A-Za-z0-9][A-Za-z0-9-]{4,19}") || problemId==null || !problemId.matches("[A-Za-z0-9-]{1,50}"))
            throw new IllegalArgumentException("Invalid draft identifier.");
        return directory.resolve(studentId).resolve(problemId+language.extension());
    }
    public String load(String studentId,String problemId,String fallback) {
        return load(studentId, problemId, ProgrammingLanguage.JAVA, fallback);
    }
    public String load(String studentId,String problemId,ProgrammingLanguage language,String fallback) {
        Path file=file(studentId,problemId,java.util.Objects.requireNonNull(language));
        if(!Files.isRegularFile(file))return fallback;
        try{
            if(Files.size(file)>64_000)throw new IOException("Draft exceeds size limit.");
            return Files.readString(file,StandardCharsets.UTF_8);
        }catch(IOException ex){throw new IllegalStateException("Unable to read saved draft: "+ex.getMessage(),ex);}
    }
    public void save(String studentId,String problemId,String code) {
        save(studentId, problemId, ProgrammingLanguage.JAVA, code);
    }
    public void save(String studentId,String problemId,ProgrammingLanguage language,String code) {
        if(code==null||code.length()>20_000)throw new IllegalArgumentException("Draft must contain 20,000 characters or fewer.");
        Path file=file(studentId,problemId,java.util.Objects.requireNonNull(language));Path temp=null;
        try{
            Files.createDirectories(file.getParent());
            temp=Files.createTempFile(file.getParent(),"draft-",".tmp");
            Files.writeString(temp,code,StandardCharsets.UTF_8);
            try{Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ex){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}
        }catch(IOException ex){throw new IllegalStateException("Unable to save draft: "+ex.getMessage(),ex);}
        finally{if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
}
