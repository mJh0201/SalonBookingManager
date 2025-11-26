package service;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter@ToString
public class ServiceDTO {
	
	private Integer service_id;
	private String service_type;
	private Integer service_time; //30분, 90분
	private Integer service_price;
	
}
