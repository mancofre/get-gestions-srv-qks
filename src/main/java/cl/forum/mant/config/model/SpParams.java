package cl.forum.tex.config.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpParams {


    private String name;

    private Object value;

    private String type;

    private boolean output;
}
