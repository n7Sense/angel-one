package nst.siddhi.angelone.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@Document(collection = "Month")
public class Month {

    @Id
    private String id;
    public int day;
    public int month;
    public int year;
    public String dayOfWeek;

}
