package controller;

import java.util.Scanner;

public class ReservationController implements ControllerInterface {
	static Scanner sc = new Scanner(System.in);
	
	@Override
	public void execute(Scanner sc) {
		this.sc = sc;
		boolean isStop = false;
		
		while(!isStop) {
			System.out.println();
			System.out.println("-----------------------------------------------------------");
			System.out.println("                       예약 메뉴");
			System.out.println("-----------------------------------------------------------");
			System.out.println("1. 머리 예약하기");
			System.out.println("2. 예약 변경하기");
			System.out.println("3. 예약 취소하기");
			System.out.println("999. 뒤로가기"); // CustomerController로 돌아가기		 	
			System.out.print("작업을 선택하세요 : ");
			
			String job = sc.nextLine();
			
			switch(job) {
			//예약 절차
			case "1"->{System.out.println("**예약 절차 시작**");}
			case "2"->{System.out.println("**변경 절차 시작**");}
			case "3"->{System.out.println("**취소 절차 시작**");}
			case "999"->{System.out.println("이전 메뉴로 돌아갑니다."); isStop = true;} 
			default->{System.out.println("잘못된 입력입니다.");} 
			}
		}
	}
	
	/*
	 * <Controller 역할>
	 * 1. 사용자의 요청을 받는다. (콘솔 입력, 웹이면 HTTP 요청)
	 * 2. 요청을 해석하고 어떤 작업을 할지 결정한다.
	 * 3. 필요한 데이터를 Service에 전달하고 호출한다.
	 * 4. Service 결과를 View에게 넘겨서 출력하게 한다.
	 */
	
	/* <해야할 것>
	 * 1. 고객 정보 입력 -> DB에서 본인 확인
	 * 2. 디자이너 목록 출력 -> 고객이 선택
	 * 3. 서비스 목록 출력 -> 고객이 선택
	 * 4. 예약 날짜 입력
	 * 5. 예약 가능한 시간 목록 조회
	 * 6. 고객이 예약할 시간 선택
	 * 7. insert
	 * 8. 예약 완료됐다는 문구 출력
	 */

}
