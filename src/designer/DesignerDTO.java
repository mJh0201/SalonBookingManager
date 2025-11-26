package designer;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter@ToString
public class DesignerDTO {
	
	private Integer designer_id;
	private String designer_name;
	private  String designer_rank;
	private Integer extra_charge;
	private String designer_pw;
	
}
