package reservation;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter@ToString
public class ReservationDTO {
	
	private Integer reservation_id;
	private Date reservation_date;
	private String reserveTime;   // VARCHAR2(5)이므로 String
	private String reserveStatus;
	private Integer designerId;
	private Integer customerId;
	private Integer serviceId;

}
