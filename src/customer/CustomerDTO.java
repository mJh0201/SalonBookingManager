package customer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter@ToString
public class CustomerDTO {
	
	private Integer customer_id;
	private String customer_name;
	private String customer_phone;
	private  String customer_address;
	private String customer_grade;
	private Integer customer_total_spent;
	private Integer customer_mileage;

}


