package oop.pokemon.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException; 
import java.nio.file.Files; 
import java.nio.file.Path; 
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//history within the JSON file, can see earlier saves if on same file path
public class JsonFileBattleHistoryRepository implements BattleHistoryRepository{
    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public JsonFileBattleHistoryRepository(Path file){
        this.file = Objects.requireNonNull(file).toAbsolutePath();
    }

    //read whole file every time, can see earlier saves
    @Override 
    public List<BattleRecord> findAll(){
        if(!Files.exists(file)){
            return List.of();
        }
        try(Reader reader = Files.newBufferedReader(file,  StandardCharsets.UTF_8)){
            BattleRecord[] records = gson.fromJson(reader, BattleRecord[].class);
            if(records == null){
                return List.of();
            }
            //[null] can show up in file
            return List.of(records);
        } catch (IOException | RuntimeException e){
            throw new IllegalStateException("Battle history file is unreadable or corrupt: " + file, e);
        }
    }

    //append a record, writes to temp file then real to avoid corruption of old files
    @Override 
    public void save(BattleRecord record){
        Objects.requireNonNull(record);
        List<BattleRecord> records = new ArrayList<>(findAll());
        records.add(record); 

        try{
            Path folder = file.getParent();
            Files.createDirectories(folder);
            //Create and write to a temp file
            Path temp = Files.createTempFile(folder, file.getFileName().toString(), ".tmp");
            try{
                try(Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)){
                    gson.toJson(records.toArray(BattleRecord[]::new), writer);
                }
                moveIntoPlace(temp);
            }finally{
                Files.deleteIfExists(temp);
            }
            moveIntoPlace(temp);
        }catch (IOException e){
            throw new IllegalStateException("Could not save battle history to " + file, e);
        }
    }

    private void moveIntoPlace(Path temp) throws IOException{
        //plain replace if atomic moves are supported
        try{
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e){
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    //file this repo reads and writes (error messages)
    public Path file(){
        return file;
    }
}
