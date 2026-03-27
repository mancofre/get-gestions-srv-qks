package cl.forum.mant.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetResponse<T> {


    @JsonPropertyOrder({"success", "return", "body"})
    @JsonProperty("success")
    private boolean success;
    @JsonProperty("return")
    private DetailResponse detailResponse;
    @JsonProperty("body")
    private T body;

}