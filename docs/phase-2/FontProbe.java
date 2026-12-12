import com.mcsquad.ui.Art;
import java.nio.file.*;
public class FontProbe{
 public static void main(String[] args)throws Exception{
 for(String f:args)try(var in=Files.newInputStream(Path.of(f))){
 var font=Art.load(in);
 if(font.canDisplayUpTo("¡Árbol, pingüino! ¿Qué tal?")!=-1) throw new AssertionError();
 System.out.println(Path.of(f).getFileName()+" "+font.getFontName()+" español OK");
 }
 }
}
