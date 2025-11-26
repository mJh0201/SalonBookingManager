package view;

import java.util.List;

import customer.CustomerDTO;

public class CustomerView {
	
	// 입력을 받을 사용자에게 어떤 값을 입력하라
	// 하고 요청하는 메세지를 보여주는 용도
	public static void insertRequest(String message) {
		System.out.println(message);
	}
	
	// 단순 알림성 메세지 출력
	// 사용자가 현재 상태를 이해할 수 있도록 도움
	public static void alertPrint(String message) {
		System.out.println("[알림] : " + message);
	}
	
	// 한 건의 고객 정보만 출력할 때
	public static void print(CustomerDTO cus) {
		System.out.println(cus);
	}
	
	public static void printCustomerInfo(CustomerDTO cus) {
		System.out.println("-----------------------------------------------------------");
	    System.out.println("                   CUSTOMER INFORMATION             ");
		System.out.println("-----------------------------------------------------------");
	    System.out.printf(" 고객번호      : %d\n", cus.getCustomer_id());
	    System.out.printf(" 이름          : %s\n", cus.getCustomer_name());
	    System.out.printf(" 전화번호      : %s\n", cus.getCustomer_phone());
	    System.out.printf(" 주소          : %s\n", cus.getCustomer_address());
	    System.out.printf(" 등급          : %s\n", cus.getCustomer_grade());
	    System.out.printf(" 총 이용 금액  : %,d 원\n", cus.getCustomer_total_spent());
	    System.out.printf(" 마일리지      : %,d 점\n", cus.getCustomer_mileage());
		System.out.println("-----------------------------------------------------------");
	}
	
	// 여러 건의 고객 정보를 출력할 떄
	// 필요 있나? 예약 내역 담아뒀다 보여줄때?
	public static void print(List<CustomerDTO> cusList) {
		System.out.println("---- 고객 정보 ----");
		for(CustomerDTO cus : cusList) {
			System.out.println(cus);
		}
	}
	
	// 메뉴UI담당
	public static void menu() {
		System.out.println("-----------------------------------------------------------");
		System.out.println("                      CUSTOMER MENU");
		System.out.println("-----------------------------------------------------------");
		System.out.println("0. 고객정보변경");
		System.out.println("1. 예약하기");
		System.out.println("2. 예약조회");
		System.out.println("3. 금액지불");
		System.out.println("4. 예약취소");
		System.out.println("999. 뒤로가기");
		System.out.print("작업을 선택하세요 : ");
	}
	
	public static void detail_menu(String explain) {
		int width = 59; // 화면 폭(‘-’ 라인의 길이와 맞추면 됨)
		System.out.println("-----------------------------------------------------------");
		System.out.printf("%" + ((width + explain.length()) / 2) + "s%n", explain);
		System.out.println("-----------------------------------------------------------");
	}
	
}
