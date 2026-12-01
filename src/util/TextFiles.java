package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class TextFiles {

    private TextFiles(){} ;

    public static void writeLines (Path target , List <String> lines) {

        Path tmp = target.resolveSibling (target.getFileName() + ".tmp");
        //这是什么new法
        try (BufferedWriter w = Files.newBufferedWriter(tmp,StandardCharsets.UTF_8)){
            for (String line : lines) {
                w.write(line);
                w.newLine();
            }
        }catch (IOException e) {
            throw new UncheckedIOException("写文件失败：" + target, e);
        }

        try {
            Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING);
        }catch (IOException e) {
            throw new UncheckedIOException("替换文件失败：" + target, e);
        }
    }

    public static List<String> readLines (Path path) {
        List <String> lines = new ArrayList<> ();

        try (BufferedReader r = Files.newBufferedReader(path,StandardCharsets.UTF_8)){
            String line ;
            while ((line = r.readLine())!= null) {
                lines.add(stripBom(line));
            }
        }catch (IOException e) {
            throw new UncheckedIOException("读文件失败：" + path, e);
        }
        return lines ;
    }

    public static String stripBom (String line ){
        return line.startsWith("\uFEFF") ? line.substring(1) : line;
    }
}
