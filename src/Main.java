

/*
 * Main을 따로 둔 이유 : 진입점 분리
 * 프로젝트에 메인은 단 한개여야 한다.
 * 나중에 DB초기화, 로그 초기화, 테스트 데이터 세팅, 글로벌 설정
 * 이런 작업을 할 때 여기서 한다.
 * main = 실행 트리거
 * main이 호출하는 첫 controller가 frontcontroller
 */

import java.util.Scanner;

import controller.FrontController;

public class Main {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		
//		sc.nextLine(); // 버퍼 초기화
		FrontController front = new FrontController();
		//front controller 실행
		front.execute(sc);
		
		sc.close();
	}
}
