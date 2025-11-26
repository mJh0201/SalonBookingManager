package view;

import java.util.List;

import customer.CustomerDTO;
import designer.DesignerDTO;
import reservation.ReservationDTO;
import rs.RSDTO;

public class ReservationView {
	
	// 입력을 받을 사용자에게 어떤 값을 입력하라
	// 하고 요청하는 메세지를 보여주는 용도
	public static void insertRequest(String message) {
		System.out.println(message);
	}
	
	// 여러건의 서비스 예약을 보여주는 출력 print
	public static void printReservationDetail(
	        ReservationDTO resDTO,
	        CustomerDTO cusDTO,
	        DesignerDTO desDTO,
	        List<RSDTO> rs_list,
	        int finalAmount) {

	    System.out.println("===========================================================");
	    System.out.println("                     RESERVATION INFO");
	    System.out.println("===========================================================");

	    System.out.println("예약번호 : " + resDTO.getReservation_id());
	    System.out.println("예약일자 : " + resDTO.getReservation_date());
	    System.out.println("예약시간 : " + resDTO.getReserveTime());
	    System.out.println();

	    System.out.println("고객명 : " + cusDTO.getCustomer_name());
	    System.out.println("디자이너 : " + desDTO.getDesigner_name() + " (" + desDTO.getDesigner_rank() + ")");
	    System.out.println();

	    System.out.println("----------------------- 시술 내역 -------------------------");

	    int i = 1;
	    for (RSDTO data : rs_list) {
	        System.out.printf("[%d] 서비스ID %d   기본 %d원   추가 %d원   총 %d원\n",
	                i++, // 포맷팅 전에 i값이 증가하면 안됨.
	                data.getServiceId(),
	                data.getBasePrice(),
	                data.getExtraPrice(),
	                data.getFinalPrice());
	    }

		System.out.println("-----------------------------------------------------------");
	    System.out.println("총 금액 : " + finalAmount + "원");
	    System.out.println("===========================================================");
	}
	
	// 한 건의 예약을 보여주고 싶을 때
	public static void printReservation(ReservationDTO res) {
		System.out.println("-----------------------------------------------------------");
	    System.out.println("예약번호 : " + res.getReservation_id());
	    System.out.println("예약일자 : " + res.getReservation_date());
	    System.out.println("예약시간 : " + res.getReserveTime());
	    System.out.println("고객번호 : " + res.getCustomerId());
	    System.out.println("디자이너번호 : " + res.getDesignerId());
	    System.out.println("시술번호 : " + res.getServiceId());
	    System.out.println("예약상태 : " + res.getReserveStatus());
		System.out.println("-----------------------------------------------------------");
		
		// 여러 시술을 예약했다면
		/*
		RSDAO rsDAO = new RSDAO();
		List<RSDTO> rs_list = rsDAO.selectByReserveId(res.getReservation_id());
		
		System.out.println("시술 목록 : ");
		
		for(RSDTO rs : rs_list) {
			System.out.printf(" - 서비스ID %d | 기본 %d원 | 추가 %d원 | 총 %d원\n",
	        rs.getServiceId(), rs.getBasePrice(), rs.getExtraPrice(), rs.getFinalPrice());
		}
		
		// 총 비용 계산
		int final_price = rs_list.stream()
				.mapToInt(RSDTO :: getFinalPrice)
				.sum();
		System.out.println("총 시술 비용 : " + final_price + "원 입니다.");
		*/
		
	}
	
	// 여러 건의 예약 목록을 보여주고 싶을 때
	public static void printReservationList(List<ReservationDTO> resList) {
		if(resList == null || resList.isEmpty()) {
	        System.out.println("예약 내역이 없습니다.");
	        return;
	    }
		for(ReservationDTO data : resList) {
			printReservation(data);
		}
	}
	
	// 예약 가능한 시간표 출력
	public static void printTimeSlots(List<String> availableList) {
		int n = 0;
		System.out.println("\n[오전]");
		for(int i = 0; i<availableList.size(); i++) {
			String data = availableList.get(i);
			int hour = Integer.parseInt(data.substring(0, 2));
			if(hour < 12) {
				System.out.printf("(%02d) [ " + data + " ]  ", i);
				n++;
				if(n % 3 == 0) {
					System.out.println();
				}
			}
		}
		
		System.out.print("\n[오후]\n");
		for(int i = 0; i<availableList.size(); i++) {
			String data = availableList.get(i);
			int hour = Integer.parseInt(data.substring(0, 2));
			if(hour >= 12) {
				System.out.printf("(%02d) [ " + data + " ]  ", i);
				n++;
				if(n % 3 == 0) {
					System.out.println();
				}
			}
		}
		System.out.println();
	}
	
}
