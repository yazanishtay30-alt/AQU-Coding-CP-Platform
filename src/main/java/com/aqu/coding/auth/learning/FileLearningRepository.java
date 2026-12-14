package com.aqu.coding.auth.learning;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Instant;
import java.util.*;

/** Versioned atomic data store. A corrupted file is rejected rather than overwritten. */
public final class FileLearningRepository implements LearningRepository {
    private static final int MAGIC = 0x4151554c; // AQUL
    private static final int VERSION = 2;
    private static final int MAX_PROBLEMS = 2500, MAX_SUBMISSIONS = 100_000;
    private final Path path;
    private final LinkedHashMap<String,CodingProblem> problems = new LinkedHashMap<>();
    private final ArrayList<Submission> submissions = new ArrayList<>();

    public FileLearningRepository(Path path) {
        this.path = Objects.requireNonNull(path).toAbsolutePath();
        if (Files.exists(path)) {
            read();
            // Upgrade original built-ins in memory; preserve custom/edited problems, publication state,
            // submissions and the existing on-disk format. The next normal save persists the update.
            for (CodingProblem seed : SeedCatalog.initialProblems()) {
                CodingProblem saved = problems.get(seed.id());
                if (saved != null && saved.authorId().equals("system") && saved.constraints().isBlank()
                        && saved.description().equals(seed.statement()) && saved.tests().equals(seed.tests())) {
                    problems.put(saved.id(), saved.withConstraints(seed.constraints()));
                }
            }
        }
        else {
            for (CodingProblem problem : SeedCatalog.initialProblems()) problems.put(problem.id(),problem);
            save();
        }
    }
    @Override public synchronized List<CodingProblem> problems() { return List.copyOf(problems.values()); }
    @Override public synchronized Optional<CodingProblem> problem(String id) { return Optional.ofNullable(problems.get(id)); }
    @Override public synchronized List<Submission> submissions() { return List.copyOf(submissions); }

    @Override public synchronized void create(CodingProblem p) {
        if (problems.containsKey(p.id())) throw new IllegalArgumentException("Problem ID already exists.");
        if (problems.size() >= MAX_PROBLEMS) throw new IllegalStateException("Problem library is full.");
        problems.put(p.id(),p);
        try { save(); } catch (RuntimeException ex) { problems.remove(p.id()); throw ex; }
    }
    @Override public synchronized void update(CodingProblem p) {
        CodingProblem old=problems.get(p.id());
        if (old==null) throw new IllegalArgumentException("Problem not found.");
        if (!old.authorId().equals(p.authorId()) || !old.createdAt().equals(p.createdAt())) throw new SecurityException("Problem ownership cannot be modified.");
        problems.put(p.id(),p);
        try { save(); } catch (RuntimeException ex) { problems.put(p.id(),old); throw ex; }
    }
    @Override public synchronized void addSubmission(Submission s) {
        if (!problems.containsKey(s.problemId())) throw new IllegalArgumentException("Unknown problem.");
        if (submissions.size() >= MAX_SUBMISSIONS) throw new IllegalStateException("Submission history is full.");
        if (submissions.stream().anyMatch(v -> v.id().equals(s.id()))) throw new IllegalArgumentException("Duplicate submission.");
        submissions.add(s);
        try { save(); } catch (RuntimeException ex) { submissions.remove(submissions.size()-1); throw ex; }
    }
    private void read() {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            if (in.readInt()!=MAGIC) throw new IOException("Unsupported learning database format.");
            int version = in.readInt();
            if (version != 1 && version != VERSION) throw new IOException("Unsupported learning database version.");
            int count = in.readInt();
            if (count<0 || count>MAX_PROBLEMS) throw new IOException("Invalid problem count.");
            for(int i=0;i<count;i++){
                String id=in.readUTF(),title=in.readUTF(),topic=in.readUTF();
                Difficulty level=Difficulty.valueOf(in.readUTF());
                String description=in.readUTF(), starter=in.readUTF(), author=in.readUTF();
                boolean published=in.readBoolean(); Instant createdAt=Instant.ofEpochMilli(in.readLong());
                int n=in.readInt();if(n<2||n>15)throw new IOException("Invalid test count.");
                List<TestCase> tests=new ArrayList<>();
                for(int t=0;t<n;t++)tests.add(new TestCase(in.readUTF(),in.readUTF(),in.readBoolean()));
                CodingProblem p=new CodingProblem(id,title,topic,level,description,starter,tests,author,published,createdAt);
                if(problems.putIfAbsent(id,p)!=null) throw new IOException("Duplicate problem ID.");
            }
            int n=in.readInt();if(n<0||n>MAX_SUBMISSIONS)throw new IOException("Invalid submission count.");
            HashSet<String> ids=new HashSet<>();
            for(int i=0;i<n;i++){
                String id=in.readUTF(),student=in.readUTF(),pid=in.readUTF(),source=in.readUTF();
                Verdict verdict=Verdict.valueOf(in.readUTF());
                int passed=in.readInt(), total=in.readInt();long millis=in.readLong();
                String message=in.readUTF();Instant created=Instant.ofEpochMilli(in.readLong());
                if(!ids.add(id)||!problems.containsKey(pid))throw new IOException("Invalid submission reference.");
                ProgrammingLanguage language = version >= 2 ? ProgrammingLanguage.valueOf(in.readUTF()) : ProgrammingLanguage.JAVA;
                submissions.add(new Submission(id,student,pid,source,new JudgeResult(verdict,passed,total,millis,message),created,language));
            }
            if(in.read()!=-1)throw new IOException("Unexpected trailing bytes.");
        } catch(Exception ex){
            problems.clear();submissions.clear();
            throw new IllegalStateException("Learning database could not be read. The existing file was not overwritten: " + ex.getMessage(),ex);
        }
    }
    private void save() {
        Path directory=path.getParent();Path temp=null;
        try {
            Files.createDirectories(directory);restrict(directory,true);
            temp=Files.createTempFile(directory,"learning-",".tmp");restrict(temp,false);
            try (DataOutputStream out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(MAGIC);out.writeInt(VERSION);out.writeInt(problems.size());
                for(CodingProblem p:problems.values()){
                    out.writeUTF(p.id());out.writeUTF(p.title());out.writeUTF(p.topic());out.writeUTF(p.difficulty().name());
                    out.writeUTF(p.description());out.writeUTF(p.starterCode());out.writeUTF(p.authorId());
                    out.writeBoolean(p.published());out.writeLong(p.createdAt().toEpochMilli());
                    out.writeInt(p.tests().size());
                    for(TestCase c:p.tests()){out.writeUTF(c.input());out.writeUTF(c.expected());out.writeBoolean(c.sample());}
                }
                out.writeInt(submissions.size());
                for(Submission s:submissions){
                    out.writeUTF(s.id());out.writeUTF(s.studentId());out.writeUTF(s.problemId());out.writeUTF(s.sourceCode());
                    out.writeUTF(s.result().verdict().name());out.writeInt(s.result().passed());out.writeInt(s.result().total());
                    out.writeLong(s.result().runtimeMillis());out.writeUTF(s.result().message());out.writeLong(s.createdAt().toEpochMilli());
                    out.writeUTF(s.language().name());
                }
            }
            try {Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ex){Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);}
            restrict(path,false);
        }catch(IOException ex){throw new IllegalStateException("Failed to save learning data: "+ex.getMessage(),ex);}
        finally{if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
    private static void restrict(Path p,boolean folder){
        try{Files.setPosixFilePermissions(p,folder?
                EnumSet.of(PosixFilePermission.OWNER_READ,PosixFilePermission.OWNER_WRITE,PosixFilePermission.OWNER_EXECUTE):
                EnumSet.of(PosixFilePermission.OWNER_READ,PosixFilePermission.OWNER_WRITE));}
        catch(IOException|UnsupportedOperationException ignored){}
    }
}
