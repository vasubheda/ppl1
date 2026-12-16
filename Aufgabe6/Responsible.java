import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Responsible(Responsible.VISHWAS)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Responsible {
    String JAY = "Dhananjay";
    String SIMON = "Simon";
    String VISHWAS = "Vishwas";

    String value();
}
