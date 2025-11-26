package controller;

import java.util.Scanner;

public class FrontController implements ControllerInterface {
	
	// 프로그램 전체 종료
	// 나중에 사용자 페이지에서 바로 프로그램 종료시키고자 할 때 사용
	public static boolean systemExit = false; 

	@Override
	public void execute(Scanner sc) {
		boolean isStop = false;
		ControllerInterface controller = null;
		while(!isStop) {
			System.out.println("-----------------------------------------------------------");
			System.out.println("                미미 미용실 * 어서오세요~");
			System.out.println("-----------------------------------------------------------");
			System.out.println("1. 예약 메뉴");
			System.out.println("2. 관리자(디자이너)");
			System.out.println("999. 종료");
			System.out.print("작업을 선택하세요 : ");
			
			String job = sc.nextLine();
			
			switch(job) {
			case "1"->{controller = new CustomerController();}
			case "2"->{controller = new AdminController();}
			//기존의 controller를 기억하고 있으니까 null해주기
			case "999"->{System.out.println("프로그램 종료합니다."); isStop = true; controller = null;}
			default->{System.out.println("잘못된 입력입니다."); controller = null;} 
			}
			//위에서 선택해 만든 객체를 여기서 실행
			if(controller != null) {
				controller.execute(sc);
			}
		}
	}

}
