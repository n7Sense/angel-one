package nst.siddhi.angelone.model.md;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "SellBook")
public class SellBook {

    @JsonProperty("1")
    public _1 _1;
    @JsonProperty("2")
    public _2 _2;
    @JsonProperty("3")
    public _3 _3;
    @JsonProperty("4")
    public _4 _4;
    @JsonProperty("5")
    public _5 _5;
}
