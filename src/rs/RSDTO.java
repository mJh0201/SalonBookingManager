package rs;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter@Setter@ToString
public class RSDTO {
	
	private Integer rsId; // PK, 시퀀스로 자동 생성
	private Integer reserveId; // FK
	private Integer serviceId; // FK
	private Integer basePrice;
	private Integer extraPrice;
	private Integer finalPrice;

}
