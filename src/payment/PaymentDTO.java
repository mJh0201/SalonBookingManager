package payment;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter@ToString
public class PaymentDTO {
	
	private Integer payment_id;
	private Integer payment_price;
	private String payment_status;
	private Date payment_date;
	private Integer mileage_earned;
	
	private Integer designer_id;
	private Integer customer_id;
	private Integer service_id;
	private Integer reserve_id;
	
}
